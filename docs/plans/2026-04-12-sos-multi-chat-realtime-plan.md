# SOS Multi-Chat with Real-Time Chat List — Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** After sending an SOS, navigate to the existing ChatListScreen (instead of a single chat) so the sender can see all helper chats and respond to whoever replies first. Replace 30-second polling with Supabase realtime for instant updates.

**Architecture:** Add a `SwitchToChatsTab` navigation event handled at the `MainApp` level (where `TabNavigator` is accessible). Add a realtime subscription in `MessageService` for all user-visible messages, consumed by `ChatListScreenModel` to replace polling.

**Tech Stack:** Kotlin Multiplatform Compose, Voyager navigation, Supabase Realtime (postgres changes), Koin DI

---

### Task 1: Add SwitchToChatsTab navigation event

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/steun/navigation/NavigationEvents.kt`

**Step 1: Add the new event type and emitter**

Add `SwitchToChatsTab` to the sealed class and add an emit helper:

```kotlin
sealed class NavigationEvent {
    data class OpenSosChat(val chatId: String, val otherUsername: String) : NavigationEvent()
    data class OpenChat(val chatType: String, val chatId: String, val otherUsername: String) : NavigationEvent()
    data object OpenSosFinding : NavigationEvent()
    data object SwitchToChatsTab : NavigationEvent()
}
```

Add to `NavigationEvents` object:

```kotlin
fun emitSwitchToChatsTab() {
    _events.tryEmit(NavigationEvent.SwitchToChatsTab)
}
```

**Step 2: Verify it compiles**

Run: `./gradlew composeApp:compileKotlinDesktop`

---

### Task 2: Handle SwitchToChatsTab in MainApp

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/steun/ui/App.kt`

**Step 1: Add tab-switching LaunchedEffect inside TabNavigator**

In the `MainApp` composable, inside the `TabNavigator(HomeTab) { ... }` block, add a `LaunchedEffect` before the `Scaffold`. Capture the tab navigator and listen for `SwitchToChatsTab`:

```kotlin
@Composable
private fun MainApp() {
    TabNavigator(HomeTab) {
        val tabNavigator = LocalTabNavigator.current

        LaunchedEffect(Unit) {
            NavigationEvents.events.collect { event ->
                when (event) {
                    is NavigationEvent.SwitchToChatsTab -> {
                        NavigationEvents.clearPending()
                        tabNavigator.current = ChatsTab
                    }
                    else -> {} // Other events handled by HomeRootScreen
                }
            }
        }

        Scaffold(
            // ... existing code unchanged
```

Add import for `NavigationEvent`:
```kotlin
import com.steun.navigation.NavigationEvent
```

**Step 2: Verify it compiles**

Run: `./gradlew composeApp:compileKotlinDesktop`

---

### Task 3: Update SosFindingScreen to navigate to Chats tab

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/steun/ui/screens/sos/SosFindingScreen.kt`

**Step 1: Replace ChatScreen navigation with tab switch**

In the `LaunchedEffect(sosSent)` block (around line 82-101), replace the `navigator.replace(ChatScreen(...))` with popping the screen and emitting the tab switch event:

Change:
```kotlin
.onSuccess { response ->
    if (response.helperCount == 0 || response.chatIds.isEmpty()) {
        noHelpers = true
    } else {
        navigator.replace(
            ChatScreen(
                chatId = response.chatIds.first(),
                chatType = "sos",
                otherUsername = strings.chatPeerSupporter,
                isSosSender = true,
            ),
        )
    }
}
```

To:
```kotlin
.onSuccess { response ->
    if (response.helperCount == 0 || response.chatIds.isEmpty()) {
        noHelpers = true
    } else {
        navigator.pop()
        NavigationEvents.emitSwitchToChatsTab()
    }
}
```

Add import:
```kotlin
import com.steun.navigation.NavigationEvents
```

Remove unused import:
```kotlin
// Remove: import com.steun.ui.screens.chat.ChatScreen
```

**Step 2: Verify it compiles**

Run: `./gradlew composeApp:compileKotlinDesktop`

**Step 3: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/steun/navigation/NavigationEvents.kt \
      composeApp/src/commonMain/kotlin/com/steun/ui/App.kt \
      composeApp/src/commonMain/kotlin/com/steun/ui/screens/sos/SosFindingScreen.kt
git commit -m "feat: navigate to Chats tab after SOS instead of single chat"
```

---

### Task 4: Add realtime subscription for all user messages in MessageService

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/steun/data/remote/MessageService.kt`

**Step 1: Add `subscribeToAllMessages` method**

Add a new method that subscribes to ALL inserts on the `messages` table (RLS ensures user only sees their own chats). Follow the same pattern as the existing `subscribeToMessages` method but without chat-specific filters:

```kotlin
fun subscribeToAllMessages(): Flow<Message> {
    return callbackFlow {
        val channel = realtime.channel("messages:all")

        val insertFlow = channel.postgresChangeFlow<io.github.jan.supabase.realtime.PostgresAction.Insert>(
            schema = "public",
        ) {
            table = "messages"
        }

        val insertJob = launch {
            insertFlow.collect { change ->
                try {
                    val msg = realtimeJson.decodeFromJsonElement(Message.serializer(), change.record)
                    trySend(msg)
                } catch (e: Exception) {
                    println("REALTIME chatlist: failed to decode INSERT: ${e.message}")
                }
            }
        }

        channel.subscribe()

        awaitClose {
            insertJob.cancel()
            serviceScope.launch {
                try {
                    channel.unsubscribe()
                    realtime.removeChannel(channel)
                } catch (_: Exception) {}
            }
        }
    }
}
```

**Step 2: Verify it compiles**

Run: `./gradlew shared:compileKotlinDesktop`

---

### Task 5: Add realtime subscription to ChatListScreenModel

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/steun/ui/screens/chat/ChatListScreenModel.kt`

**Step 1: Add realtime subscription in init**

After the existing `loadChats()` call in `init`, start a realtime subscription that updates chat items when new messages arrive:

```kotlin
init {
    loadCurrentUser()
    loadChats()
    subscribeToMessages()
}

private fun subscribeToMessages() {
    screenModelScope.launch {
        // Wait for initial load to have chat data
        val userId = authRepository.awaitCurrentUserId() ?: return@launch

        messageService.subscribeToAllMessages().collect { message ->
            val currentChats = _state.value.chats
            val matchingChat = currentChats.find {
                it.chatId == message.chatId && it.chatType == message.chatType
            }

            if (matchingChat != null) {
                // Update the existing chat item with the new message
                val isFromOther = message.senderId != userId
                val updatedChat = matchingChat.copy(
                    lastMessage = message.content,
                    lastMessageAt = message.createdAt,
                    unreadCount = if (isFromOther) matchingChat.unreadCount + 1 else matchingChat.unreadCount,
                )
                val updatedChats = currentChats.map {
                    if (it.chatId == matchingChat.chatId && it.chatType == matchingChat.chatType) updatedChat else it
                }.sortedByDescending { it.lastMessageAt }

                _state.value = _state.value.copy(chats = updatedChats)
            } else {
                // New chat we don't know about yet (e.g. freshly created SOS chats) — reload
                loadChats()
            }
        }
    }
}
```

**Step 2: Verify it compiles**

Run: `./gradlew composeApp:compileKotlinDesktop`

---

### Task 6: Remove 30-second polling from ChatListScreen

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/steun/ui/screens/chat/ChatListScreen.kt`

**Step 1: Remove the polling LaunchedEffect**

Delete this block (lines 76-81):

```kotlin
// Periodic refresh while chat list is visible (new messages, unread counts)
LaunchedEffect(Unit) {
    while (true) {
        delay(30_000)
        screenModel.loadChats()
    }
}
```

Also remove the now-unused import:
```kotlin
// Remove: import kotlinx.coroutines.delay
```

**Step 2: Verify it compiles**

Run: `./gradlew composeApp:compileKotlinDesktop`

**Step 3: Commit**

```bash
git add shared/src/commonMain/kotlin/com/steun/data/remote/MessageService.kt \
      composeApp/src/commonMain/kotlin/com/steun/ui/screens/chat/ChatListScreenModel.kt \
      composeApp/src/commonMain/kotlin/com/steun/ui/screens/chat/ChatListScreen.kt
git commit -m "feat: replace 30s polling with Supabase realtime for chat list"
```

---

### Task 7: Manual testing

**Test 1 — SOS navigation flow:**
1. Open the app, go to Home tab
2. Trigger an SOS request
3. Wait for countdown or tap "Send now"
4. Verify: app navigates to the Chats tab (not a single chat screen)
5. Verify: SOS chats appear in the list with the initial message preview

**Test 2 — Realtime updates:**
1. Have a second test account (or use Supabase dashboard to insert a message)
2. Send a message from the helper account to one of the SOS chats
3. Verify: the chat list updates instantly — last message changes, chat moves to top, unread badge appears

**Test 3 — Multiple SOS chats:**
1. After SOS is sent, verify all created SOS chats (up to 5) appear in the list
2. Tap into one chat, send a message, go back
3. Tap into another chat, verify it's a separate conversation
4. Verify both chats work independently

**Test 4 — Existing functionality preserved:**
1. Verify random chats still appear and update in the list
2. Verify filter chips (All / Support / Chats) still work
3. Verify delete + undo still works
4. Verify push notifications still navigate to the correct chat screen
