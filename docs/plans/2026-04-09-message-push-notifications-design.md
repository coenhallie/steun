# Message Push Notifications — Design

## Problem

Users don't receive push notifications when someone sends them a chat message. They only see new messages if the app is open. This applies to both SOS chats and random chats.

## Solution

### New edge function: `notify-message`

- Called by the client after sending a message (fire-and-forget)
- Receives: `chat_type`, `chat_id`, `message_content`
- Authenticates the sender via JWT
- Resolves the recipient by looking up the other participant from `sos_chats` (helper_id or session sender_id) or `random_chats` (user1_id or user2_id)
- Fetches the sender's username
- Sends OneSignal push via `include_aliases` with `external_id`
- Notification format: heading = sender's username, content = message text (truncated to 100 chars)
- Data payload: `{ type: "chat_message", chat_type, chat_id, other_username }` for click navigation

### Client-side changes

- `MessageService` / `ChatRepository`: after inserting a message, fire-and-forget call to `notify-message`
- Notification click handlers (Android + iOS): add `chat_message` type handling alongside existing `sos_chat` type
