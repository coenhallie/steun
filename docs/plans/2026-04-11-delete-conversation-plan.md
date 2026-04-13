# Delete Conversation Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Let users long-press a conversation to delete it from their list (personal hide) with an undo snackbar.

**Architecture:** New `hidden_chats` Supabase table + `HiddenChatService` for CRUD. `ChatListScreenModel` filters hidden chats out. `ChatListScreen` adds long-press `DropdownMenu` and `SnackbarHost`.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, Supabase Postgrest, Material3, Koin DI, Voyager navigation.

---

### Task 1: Create Supabase migration for `hidden_chats` table

**Files:**
- Create: `supabase/migrations/008_hidden_chats.sql`

**Step 1: Write the migration**

```sql
-- Hidden chats: per-user soft delete of conversations from their list
CREATE TABLE hidden_chats (
    id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id   UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    chat_type TEXT NOT NULL CHECK (chat_type IN ('sos', 'random')),
    chat_id   UUID NOT NULL,
    hidden_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (user_id, chat_type, chat_id)
);

ALTER TABLE hidden_chats ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users manage own hidden chats"
    ON hidden_chats FOR ALL TO authenticated
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);
```

**Step 2: Commit**

```bash
git add supabase/migrations/008_hidden_chats.sql
git commit -m "feat: add hidden_chats table for per-user conversation deletion"
```

---

### Task 2: Create `HiddenChatService`

**Files:**
- Create: `shared/src/commonMain/kotlin/com/steun/data/remote/HiddenChatService.kt`

**Step 1: Write the service**

```kotlin
package com.steun.data.remote

import io.github.jan.supabase.postgrest.postgrest

class HiddenChatService {
    private val db = SupabaseProvider.client.postgrest

    suspend fun hideChat(userId: String, chatType: String, chatId: String) {
        db.from("hidden_chats").upsert(buildJsonObject {
            put("user_id", userId)
            put("chat_type", chatType)
            put("chat_id", chatId)
        })
    }

    suspend fun unhideChat(userId: String, chatType: String, chatId: String) {
        db.from("hidden_chats").delete {
            filter {
                eq("user_id", userId)
                eq("chat_type", chatType)
                eq("chat_id", chatId)
            }
        }
    }

    suspend fun getHiddenChatIds(userId: String): Set<Pair<String, String>> {
        @Serializable
        data class HiddenChat(
            @SerialName("chat_type") val chatType: String,
            @SerialName("chat_id") val chatId: String,
        )

        return db.from("hidden_chats")
            .select {
                filter { eq("user_id", userId) }
            }
            .decodeList<HiddenChat>()
            .map { it.chatType to it.chatId }
            .toSet()
    }
}
```

Note: Check existing service files (e.g. `SosService.kt`) for the exact import style — they use `io.github.jan.supabase.postgrest.postgrest` and `kotlinx.serialization.json.buildJsonObject` / `kotlinx.serialization.json.put`. Match that style.

**Step 2: Register in Koin**

Modify: `shared/src/commonMain/kotlin/com/steun/di/SharedModule.kt`

Add import:
```kotlin
import com.steun.data.remote.HiddenChatService
```

Add in the module block, after the other services:
```kotlin
singleOf(::HiddenChatService)
```

**Step 3: Commit**

```bash
git add shared/src/commonMain/kotlin/com/steun/data/remote/HiddenChatService.kt
git add shared/src/commonMain/kotlin/com/steun/di/SharedModule.kt
git commit -m "feat: add HiddenChatService for hiding/unhiding conversations"
```

---

### Task 3: Add localization strings

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/steun/ui/localization/Localization.kt`

**Step 1: Add 3 new fields to `AppStrings` data class**

After line 73 (`val chatListChatPlaceholder: String,`), add:
```kotlin
    val chatListDeleteAction: String,
    val chatListDeletedSnackbar: String,
    val chatListDeletedUndo: String,
```

**Step 2: Add NL values**

After the `chatListChatPlaceholder` NL value (line 267), add:
```kotlin
    chatListDeleteAction = "Verwijder gesprek",
    chatListDeletedSnackbar = "Gesprek verwijderd",
    chatListDeletedUndo = "Ongedaan maken",
```

**Step 3: Add EN values**

After the `chatListChatPlaceholder` EN value (line 461), add:
```kotlin
    chatListDeleteAction = "Delete conversation",
    chatListDeletedSnackbar = "Conversation removed",
    chatListDeletedUndo = "Undo",
```

**Step 4: Verify it compiles**

Run: `./gradlew composeApp:compileKotlinDesktop` (or equivalent KMP compile task)

**Step 5: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/steun/ui/localization/Localization.kt
git commit -m "feat: add localization strings for delete conversation"
```

---

### Task 4: Update `ChatListScreenModel` with hide/unhide logic

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/steun/ui/screens/chat/ChatListScreenModel.kt`

**Step 1: Add `HiddenChatService` as constructor parameter**

```kotlin
class ChatListScreenModel(
    private val authRepository: AuthRepository,
    private val sosService: SosService,
    private val randomChatService: RandomChatService,
    private val messageService: MessageService,
    private val userService: UserService,
    private val hiddenChatService: HiddenChatService,
) : ScreenModel {
```

Add import:
```kotlin
import com.steun.data.remote.HiddenChatService
```

**Step 2: Add `deletedChat` to state**

```kotlin
data class ChatListState(
    val chats: List<ChatListItem> = emptyList(),
    val filter: String = "all",
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentUserAvatarUrl: String? = null,
    val currentUserNickname: String? = null,
    val deletedChat: ChatListItem? = null,
) {
```

Add import for ChatListItem if not already present (it is).

**Step 3: Filter hidden chats in `loadChats()`**

Inside `loadChats()`, after `val userId = ...` and before the `screenModelScope.launch`, add a fetch of hidden IDs. Then filter the sources list. Specifically, inside the `coroutineScope` block, after Wave 1 fetches but alongside them, add:

```kotlin
val hiddenIdsDeferred = async { hiddenChatService.getHiddenChatIds(userId) }
```

Then after building the `sources` list (before Wave 4 parallel fetch), filter:

```kotlin
val hiddenIds = hiddenIdsDeferred.await()
val visibleSources = sources.filter { (it.chatType to it.chatId) !in hiddenIds }
```

And change the Wave 4 `.map` to operate on `visibleSources` instead of `sources`.

**Step 4: Add `deleteChat` and `undoDeleteChat` methods**

```kotlin
fun deleteChat(item: ChatListItem) {
    val userId = authRepository.getCurrentUserId() ?: return
    // Optimistically remove from list
    _state.value = _state.value.copy(
        chats = _state.value.chats.filter { it.chatId != item.chatId || it.chatType != item.chatType },
        deletedChat = item,
    )
    screenModelScope.launch {
        try {
            hiddenChatService.hideChat(userId, item.chatType, item.chatId)
        } catch (e: Exception) {
            // Restore on failure
            _state.value = _state.value.copy(
                chats = (_state.value.chats + item).sortedByDescending { it.lastMessageAt },
                deletedChat = null,
            )
        }
    }
}

fun undoDeleteChat() {
    val item = _state.value.deletedChat ?: return
    val userId = authRepository.getCurrentUserId() ?: return
    _state.value = _state.value.copy(
        chats = (_state.value.chats + item).sortedByDescending { it.lastMessageAt },
        deletedChat = null,
    )
    screenModelScope.launch {
        try {
            hiddenChatService.unhideChat(userId, item.chatType, item.chatId)
        } catch (_: Exception) {
            // Best effort — item is already restored in UI
        }
    }
}

fun clearDeletedChat() {
    _state.value = _state.value.copy(deletedChat = null)
}
```

**Step 5: Verify it compiles**

**Step 6: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/steun/ui/screens/chat/ChatListScreenModel.kt
git commit -m "feat: add delete/undo logic to ChatListScreenModel"
```

---

### Task 5: Update `ChatListScreen` UI with long-press menu and snackbar

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/steun/ui/screens/chat/ChatListScreen.kt`

**Step 1: Add imports**

```kotlin
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
```

**Step 2: Add SnackbarHostState and scope to `ChatListScreen`**

At the top of the `ChatListScreen` composable, after existing state collection:

```kotlin
val snackbarHostState = remember { SnackbarHostState() }
val scope = rememberCoroutineScope()
val strings = LocalStrings.current
```

**Step 3: React to `deletedChat` state changes**

```kotlin
LaunchedEffect(state.deletedChat) {
    val deleted = state.deletedChat ?: return@LaunchedEffect
    val result = snackbarHostState.showSnackbar(
        message = strings.chatListDeletedSnackbar,
        actionLabel = strings.chatListDeletedUndo,
        duration = SnackbarDuration.Short,
    )
    when (result) {
        SnackbarResult.ActionPerformed -> screenModel.undoDeleteChat()
        SnackbarResult.Dismissed -> screenModel.clearDeletedChat()
    }
}
```

**Step 4: Wrap the Column content in a Box with SnackbarHost**

Wrap the existing `Column` inside a `Box` so we can overlay the snackbar at the bottom:

```kotlin
Box(modifier = Modifier.fillMaxSize()) {
    Column(
        // ... existing column content unchanged ...
    ) {
        // ... all existing content ...
    }
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
    )
}
```

**Step 5: Update `ChatListItemCard` to support long-press**

Add `onLongClick` parameter to `ChatListItemCard`:

```kotlin
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatListItemCard(
    item: ChatListItem,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
```

Inside the composable, add menu state:

```kotlin
var showMenu by remember { mutableStateOf(false) }
```

Replace the existing `.clickable(onClick = onClick)` modifier on the Row with:

```kotlin
.combinedClickable(
    onClick = onClick,
    onLongClick = { showMenu = true },
)
```

After the Row's closing content (inside the Row or as a sibling in a wrapping Box), add the DropdownMenu:

```kotlin
Box {
    Row(
        // ... existing row with combinedClickable ...
    ) {
        // ... existing content ...
    }
    DropdownMenu(
        expanded = showMenu,
        onDismissRequest = { showMenu = false },
    ) {
        DropdownMenuItem(
            text = { Text(LocalStrings.current.chatListDeleteAction) },
            onClick = {
                showMenu = false
                onDeleteClick()
            },
            leadingIcon = {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
        )
    }
}
```

**Step 6: Update the call site in `ChatListScreen`**

Where `ChatListItemCard` is called in the `LazyColumn`, add the `onDeleteClick`:

```kotlin
ChatListItemCard(
    item = chat,
    onClick = {
        navigator.push(
            ChatScreen(
                chatId = chat.chatId,
                chatType = chat.chatType,
                otherUsername = chat.otherUsername,
                isSosSender = chat.isSosSender,
                otherAvatarUrl = chat.otherAvatarUrl,
            )
        )
    },
    onDeleteClick = { screenModel.deleteChat(chat) },
)
```

**Step 7: Verify it compiles**

**Step 8: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/steun/ui/screens/chat/ChatListScreen.kt
git commit -m "feat: add long-press delete menu and undo snackbar to chat list"
```

---

### Task 6: Apply Supabase migration

**Files:**
- None (remote operation)

**Step 1: Apply the migration to Supabase**

Use the Supabase MCP tool `apply_migration` to run the SQL from `008_hidden_chats.sql`.

**Step 2: Verify the table exists**

Use `execute_sql` to run:
```sql
SELECT column_name, data_type FROM information_schema.columns WHERE table_name = 'hidden_chats';
```

**Step 3: Commit** (already done in Task 1)

---

### Task 7: Final build verification

**Step 1: Full build**

Run the full project build to ensure everything compiles and links correctly.

**Step 2: Verify DI wiring**

Ensure `ChatListScreenModel` constructor now expects `HiddenChatService` and Koin can resolve it. The `factoryOf(::ChatListScreenModel)` in `UiModule.kt` should automatically resolve the new parameter since `HiddenChatService` is registered as a singleton in `SharedModule`.
