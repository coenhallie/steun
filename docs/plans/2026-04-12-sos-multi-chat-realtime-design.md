# SOS Multi-Chat with Real-Time Chat List

## Problem

When an SOS is sent, the sender is navigated to a single chat with the first randomly-selected helper. If that helper is slow to respond, the sender is stuck waiting — even though up to 4 other helpers may be ready to help immediately.

## Solution

After sending an SOS, navigate the sender to the existing ChatListScreen instead of a single ChatScreen. All 5 SOS chats appear in the list with the sender's initial message. Replace the 30-second polling with Supabase realtime so helper responses instantly bubble chats to the top. The sender can tap whichever chat they want.

## Design Decisions

- **Reuse existing ChatListScreen** — no new screens needed. SOS chats are already visually distinct (coral styling with star symbol).
- **Simultaneous multi-chat** — the sender can open and talk in multiple SOS chats at once. No auto-closing of other chats.
- **Real-time for all chats** — the realtime subscription benefits both SOS and random chats, not just the SOS flow.
- **Chat list sorting** — sorted by last message timestamp (newest first), same as WhatsApp.

## Navigation Change

`SosFindingScreen` on successful SOS send:
- Instead of `navigator.replace(ChatScreen(chatIds.first(), ...))`, fire a `NavigationEvent` that switches to the Chats tab.
- The SOS chats are already created server-side with the initial message inserted, so they appear immediately.

## Real-Time Chat List

Replace 30-second polling in `ChatListScreenModel` with a Supabase realtime subscription on the `messages` table:
- On new/updated message: update last message preview, timestamp, unread count, re-sort list.
- Subscription filters on messages where the current user is a participant.
- Cleaned up on screen disposal.
- Initial load still fetches the full chat list as today — realtime keeps it fresh after that.

## What Stays the Same

- Edge Function (`send-sos`) — already creates chats and sends initial message into all of them.
- `ChatScreen` — already works with any chatId/chatType.
- `ChatListScreen` UI — existing list items, filter chips, styling all reused.
- Push notifications to helpers via OneSignal.

## What Changes

1. **`SosFindingScreen`** — navigate to Chats tab instead of single ChatScreen.
2. **`ChatListScreenModel`** — replace 30s polling with Supabase realtime subscription.
3. **`ChatRepository`** (or equivalent) — add realtime subscription method for messages.
