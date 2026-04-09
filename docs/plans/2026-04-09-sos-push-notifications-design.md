# SOS Push Notifications — Design

## Problem

When a user sends an SOS/craving alert, the edge function `send-sos` creates chat sessions with up to 5 helpers but push notifications never actually deliver. The function queries an empty `push_tokens` table and uses `include_player_ids` — nothing populates that table.

Additionally, the `get_available_users()` DB function is too restrictive for SOS: it requires availability schedule matches and a 15-minute last_seen window.

## Solution

### 1. New DB function: `get_sos_available_users()`

Relaxed matching for SOS emergencies:
- `last_seen_at > now() - INTERVAL '7 days'` (vs 15 minutes)
- No availability schedule check (SOS is urgent, contact anyone)
- Still excludes blocked users and the sender
- `ORDER BY random() LIMIT max_count` (default 5)
- Existing `get_available_users()` stays untouched for random chat

### 2. Edge function `send-sos/index.ts` changes

**Matching:** Call `get_sos_available_users` instead of `get_available_users`.

**Push delivery:** Replace `push_tokens` table lookup + `include_player_ids` with OneSignal `include_aliases` targeting by `external_id`. Since the app calls `OneSignal.login(userId)` at auth, OneSignal already maps Supabase user IDs to devices.

### 3. No client-side changes

- `OneSignal.login(userId)` already called at `App.kt:73`
- Notification click handlers already implemented (Android + iOS)
- SOS UI flow unchanged
