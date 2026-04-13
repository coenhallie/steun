# Delete Conversation — Design

## Goal

Let users remove conversations from their chat list without affecting the other person. Long-press triggers a context menu; deletion is instant with an undo snackbar.

## Decisions

- **Personal hide, not mutual close** — the other person is never notified or affected.
- **Delete only, no archive** — chats are anonymous/temporary; an archive section adds complexity for little value.
- **Long-press context menu** — deliberate action, extensible for future actions (report, block).
- **Undo snackbar** — low-friction recovery without a confirmation dialog.
- **Native UI elements** — Material3 DropdownMenu + Snackbar on both platforms.

## Data Layer

### New table: `hidden_chats`

```sql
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

### New service: `HiddenChatService`

- `hideChat(userId, chatType, chatId)` — upsert into `hidden_chats`
- `unhideChat(userId, chatType, chatId)` — delete from `hidden_chats`
- `getHiddenChatIds(userId)` — returns `Set<Pair<String, String>>` of `(chatType, chatId)`

## Chat List Filtering

`ChatListScreenModel` fetches hidden IDs once during `loadChats()` and filters them out when building chat item sources. No changes to existing SOS/Random service queries.

## UI Changes

### `ChatListScreen.kt`

- Wrap `ChatListItemCard` with `combinedClickable(onLongClick = ...)` to show a `DropdownMenu`
- Menu contains one item: "Delete conversation" with `Icons.Outlined.Delete`
- Add `SnackbarHost` + `SnackbarHostState` for the undo snackbar
- On delete:
  1. Optimistically remove chat from state
  2. Call `hideChat()` in background
  3. Show snackbar with "Undo" action
  4. On undo: call `unhideChat()`, restore item to state

### `ChatListScreenModel.kt`

- New `deleteChat(chatId, chatType)` method — updates state optimistically, calls service
- New `undoDeleteChat(item)` method — restores item, calls unhide service
- State gains `deletedChat: ChatListItem?` to hold the last deleted item for undo

## Localization

| Key | NL | EN |
|-----|----|----|
| `chatListDeleteAction` | Verwijder gesprek | Delete conversation |
| `chatListDeletedSnackbar` | Gesprek verwijderd | Conversation removed |
| `chatListDeletedUndo` | Ongedaan maken | Undo |

## Out of Scope

- Batch delete / select multiple
- Archive section
- Notifying the other person
