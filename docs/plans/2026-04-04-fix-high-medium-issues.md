# Fix High & Medium Impact Issues — Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Fix 8 identified issues covering N+1 queries, resource leaks, stale loops, hardcoded text, fragile optimistic updates, missing pagination, batching, and dead click handlers.

**Architecture:** All changes are within existing files — no new files needed. Fixes touch the data layer (MessageService, ChatRepository), screen models (ChatListScreenModel, ChatScreenModel), the app root (App.kt), the profile UI, and the Message model.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, Supabase-kt, Voyager, Koin, kotlinx-coroutines, kotlinx-datetime

---

### Task 1: Fix realtime channel leak in MessageService

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/remote/MessageService.kt:53-69`

**What:** `subscribeToMessages` creates a Supabase realtime channel and never cleans it up. Convert to `callbackFlow` with `awaitClose` so the channel is unsubscribed when the collecting coroutine is cancelled.

**Implementation:**

```kotlin
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

suspend fun subscribeToMessages(chatType: String, chatId: String): Flow<Message> {
    val channel = realtime.channel("messages:$chatType:$chatId")
    val flow = callbackFlow {
        val postgresFlow = channel.postgresChangeFlow<io.github.jan.supabase.realtime.PostgresAction.Insert>(
            schema = "public",
        ) {
            table = "messages"
        }

        val job = launch {
            postgresFlow.collect { change ->
                try {
                    val msg = realtimeJson.decodeFromJsonElement(Message.serializer(), change.record)
                    if (msg.chatId == chatId) trySend(msg)
                } catch (_: Exception) {}
            }
        }

        awaitClose {
            job.cancel()
            channel.unsubscribe()
            realtime.removeChannel(channel)
        }
    }
    channel.subscribe()
    return flow
}
```

---

### Task 2: Add batch markAsRead to MessageService and ChatRepository

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/remote/MessageService.kt` — add `markAsReadBatch`
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/repository/ChatRepository.kt` — add `markAsReadBatch`

**What:** Add a method that marks multiple messages as read in a single query using Supabase's `isIn` filter.

**MessageService addition:**

```kotlin
suspend fun markAsReadBatch(messageIds: List<String>) {
    if (messageIds.isEmpty()) return
    db.from("messages").update({
        set("read_at", kotlinx.datetime.Clock.System.now().toString())
    }) { filter { isIn("id", messageIds) } }
}
```

**ChatRepository addition:**

```kotlin
suspend fun markAsReadBatch(messageIds: List<String>) {
    messageService.markAsReadBatch(messageIds)
}
```

---

### Task 3: Add localId to Message for optimistic matching

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/model/Message.kt` — add `@Transient` localId field

**What:** Add a transient (non-serialized) `localId` field so optimistic messages can be matched by UUID instead of by content string.

```kotlin
@Serializable
data class Message(
    val id: String? = null,
    @SerialName("chat_type") val chatType: String,
    @SerialName("chat_id") val chatId: String,
    @SerialName("sender_id") val senderId: String,
    val content: String,
    @SerialName("read_at") val readAt: Instant? = null,
    @SerialName("created_at") val createdAt: Instant? = null,
    @kotlinx.serialization.Transient val localId: String? = null,
)
```

---

### Task 4: Fix ChatScreenModel — optimistic matching, batch markAsRead, pagination

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/chat/ChatScreenModel.kt`

**What:**
- Use `localId` (UUID) for optimistic message matching instead of content string
- Use `markAsReadBatch` instead of per-message loop
- Add `loadOlderMessages()` with offset tracking for pagination
- Track `hasMoreMessages` state

**Full replacement of ChatScreenModel:**

```kotlin
package com.gamblechat.ui.screens.chat

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.gamblechat.data.model.Message
import com.gamblechat.data.repository.AuthRepository
import com.gamblechat.data.repository.ChatRepository
import com.gamblechat.domain.usecase.SendMessageUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

data class ChatState(
    val messages: List<Message> = emptyList(),
    val currentUserId: String = "",
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isSending: Boolean = false,
    val hasMoreMessages: Boolean = true,
    val error: String? = null,
)

class ChatScreenModel(
    private val chatRepository: ChatRepository,
    private val sendMessageUseCase: SendMessageUseCase,
    private val authRepository: AuthRepository,
) : ScreenModel {

    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state.asStateFlow()

    companion object {
        private const val PAGE_SIZE = 50
    }

    fun initialize(chatType: String, chatId: String) {
        val userId = authRepository.getCurrentUserId() ?: return
        _state.value = _state.value.copy(currentUserId = userId, isLoading = true)

        screenModelScope.launch {
            try {
                val messages = chatRepository.getMessages(chatType, chatId)
                _state.value = _state.value.copy(
                    messages = messages,
                    isLoading = false,
                    hasMoreMessages = messages.size >= PAGE_SIZE,
                )

                // Batch mark unread messages as read
                val unreadIds = messages
                    .filter { it.readAt == null && it.senderId != userId }
                    .mapNotNull { it.id }
                if (unreadIds.isNotEmpty()) {
                    chatRepository.markAsReadBatch(unreadIds)
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load messages",
                )
            }
        }

        // Subscribe to realtime messages
        screenModelScope.launch {
            try {
                chatRepository.subscribeToMessages(chatType, chatId).collect { newMessage ->
                    val current = _state.value.messages
                    if (current.none { it.id == newMessage.id }) {
                        _state.value = _state.value.copy(messages = current + newMessage)
                        if (newMessage.senderId != userId) {
                            newMessage.id?.let { chatRepository.markAsRead(it) }
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    fun loadOlderMessages(chatType: String, chatId: String) {
        if (_state.value.isLoadingMore || !_state.value.hasMoreMessages) return

        _state.value = _state.value.copy(isLoadingMore = true)

        screenModelScope.launch {
            try {
                val offset = _state.value.messages.size
                val older = chatRepository.getMessages(chatType, chatId, PAGE_SIZE, offset)
                _state.value = _state.value.copy(
                    messages = older + _state.value.messages,
                    isLoadingMore = false,
                    hasMoreMessages = older.size >= PAGE_SIZE,
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoadingMore = false,
                    error = e.message ?: "Failed to load older messages",
                )
            }
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    fun sendMessage(chatType: String, chatId: String, content: String) {
        _state.value = _state.value.copy(isSending = true)

        val localId = Uuid.random().toString()
        val optimistic = Message(
            chatType = chatType,
            chatId = chatId,
            senderId = _state.value.currentUserId,
            content = content,
            localId = localId,
        )
        _state.value = _state.value.copy(
            messages = _state.value.messages + optimistic,
        )

        screenModelScope.launch {
            sendMessageUseCase(chatType, chatId, content)
                .onSuccess { sent ->
                    val updated = _state.value.messages.toMutableList()
                    val idx = updated.indexOfLast { it.localId == localId }
                    if (idx >= 0) updated[idx] = sent
                    _state.value = _state.value.copy(messages = updated, isSending = false)
                }
                .onFailure { e ->
                    val updated = _state.value.messages.filterNot { it.localId == localId }
                    _state.value = _state.value.copy(
                        messages = updated,
                        isSending = false,
                        error = e.message ?: "Failed to send message",
                    )
                }
        }
    }
}
```

---

### Task 5: Add pagination parameters to ChatRepository.getMessages

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/remote/MessageService.kt:34-45` — add offset param
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/repository/ChatRepository.kt:39-41` — add limit/offset params

**MessageService change** — add `offset` parameter to `getMessages`:

```kotlin
suspend fun getMessages(chatType: String, chatId: String, limit: Int = 50, offset: Int = 0): List<Message> {
    return db.from("messages")
        .select {
            filter {
                eq("chat_type", chatType)
                eq("chat_id", chatId)
            }
            order("created_at", io.github.jan.supabase.postgrest.query.Order.ASCENDING)
            range(offset.toLong(), (offset + limit - 1).toLong())
        }
        .decodeList<Message>()
}
```

**ChatRepository change:**

```kotlin
suspend fun getMessages(chatType: String, chatId: String, limit: Int = 50, offset: Int = 0): List<Message> {
    return messageService.getMessages(chatType, chatId, limit, offset)
}
```

---

### Task 6: Add load-more trigger in ChatScreen UI

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/chat/ChatScreen.kt`

**What:** Detect when user scrolls to the top of the LazyColumn and trigger `loadOlderMessages`. Show a small loading indicator at the top when loading.

Key changes in the `LazyColumn`:

```kotlin
// Detect scroll to top for pagination
val shouldLoadMore = remember {
    derivedStateOf {
        val firstVisible = listState.firstVisibleItemIndex
        firstVisible <= 2 && !state.isLoadingMore && state.hasMoreMessages && !state.isLoading
    }
}

LaunchedEffect(shouldLoadMore.value) {
    if (shouldLoadMore.value) {
        screenModel.loadOlderMessages(chatType, chatId)
    }
}

// Inside LazyColumn, add loading indicator as first item:
if (state.isLoadingMore) {
    item {
        Box(modifier = Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp))
        }
    }
}
```

---

### Task 7: Parallelize ChatListScreenModel queries

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/chat/ChatListScreenModel.kt`

**What:** Instead of sequential N+1 loops, fetch SOS sessions, helper chats, and random chats in parallel. Then collect all needed user IDs, batch-fetch profiles in parallel, and only fetch last message per chat (not all messages).

Add to **MessageService** a new method for last message only:

```kotlin
suspend fun getLastMessage(chatType: String, chatId: String): Message? {
    return db.from("messages")
        .select {
            filter {
                eq("chat_type", chatType)
                eq("chat_id", chatId)
            }
            order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
            limit(1)
        }
        .decodeSingleOrNull<Message>()
}

suspend fun getUnreadCount(chatType: String, chatId: String, userId: String): Int {
    return db.from("messages")
        .select {
            filter {
                eq("chat_type", chatType)
                eq("chat_id", chatId)
                eq("sender_id", userId).not()
                exact("read_at", null)
            }
            head = true
            count(io.github.jan.supabase.postgrest.query.Count.EXACT)
        }
        .countOrNull()?.toInt() ?: 0
}
```

**Full ChatListScreenModel rewrite:**

Uses `async`/`awaitAll` to parallelize:
1. First wave: fetch SOS sessions + helper chats + random chats in parallel
2. Collect all SOS chat details in parallel per session
3. Collect all unique user IDs, fetch profiles in parallel
4. Fetch last message + unread count per chat in parallel
5. Assemble list items

---

### Task 8: Fix updateLastSeen infinite loop in App.kt

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/App.kt:48-68`

**What:** Replace the `LaunchedEffect(sessionStatus)` that contains the `while(true)` with a stable `LaunchedEffect(Unit)` that collects `sessionStatus` internally. This ensures only one heartbeat coroutine ever runs, and it reacts to auth changes without restarting.

```kotlin
LaunchedEffect(Unit) {
    authRepository.sessionStatus.collect { status ->
        when (status) {
            is SessionStatus.Authenticated -> {
                notificationManager.startPersistentNotification()
                val userId = authRepository.getCurrentUserId()
                if (userId != null) {
                    oneSignalManager.login(userId)
                    userRepository.updateLastSeen(userId)
                }
            }
            is SessionStatus.NotAuthenticated,
            is SessionStatus.RefreshFailure -> {
                notificationManager.stopPersistentNotification()
                oneSignalManager.logout()
            }
            else -> {}
        }
    }
}

// Separate heartbeat that only ticks when authenticated
LaunchedEffect(Unit) {
    while (true) {
        delay(5 * 60 * 1000L)
        val userId = authRepository.getCurrentUserId()
        if (userId != null && authRepository.isLoggedIn()) {
            try { userRepository.updateLastSeen(userId) } catch (_: Exception) {}
        }
    }
}
```

---

### Task 9: Fix hardcoded "Member since" in ProfileScreen

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreen.kt:105-109`

**What:** Replace the hardcoded "Member since March 2026" with a formatted date from `user.createdAt`.

```kotlin
val memberSince = user?.createdAt?.let { instant ->
    val localDate = instant.toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault())
    val month = localDate.month.name.lowercase().replaceFirstChar { it.uppercase() }
    "Member since $month ${localDate.year}"
} ?: ""

Text(
    text = memberSince,
    style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
)
```

---

### Task 10: Disable empty click handlers in ProfileScreen

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreen.kt:276-278`

**What:** Add "(Coming soon)" suffix and disable the buttons so users aren't clicking non-functional controls. Update ProfileMenuItem to support `enabled` parameter.

```kotlin
ProfileMenuItem(icon = Icons.Default.Edit, text = "Edit Profile (Coming soon)", onClick = {}, enabled = false)
ProfileMenuItem(icon = Icons.Default.Block, text = "Blocked Users (Coming soon)", onClick = {}, enabled = false)
ProfileMenuItem(icon = Icons.Default.Info, text = "About & Crisis Resources (Coming soon)", onClick = {}, enabled = false)
```

Update `ProfileMenuItem` composable:

```kotlin
@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
    ) {
        Icon(icon, contentDescription = null, tint = if (enabled) LocalContentColor.current else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.padding(8.dp))
        Text(text, modifier = Modifier.weight(1f), color = if (enabled) LocalContentColor.current else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
    }
}
```
