# Anonymous Signup + Phone Sharing — Design

**Goal:** Replace email/password auth with frictionless nickname-only signup, add optional account recovery, and enable one-tap phone number sharing in chat.

## Authentication

- Signup requires only a nickname. Supabase Anonymous Auth creates a session with zero credentials.
- No email, phone, or password required to get in.
- Sign-in is automatic — the anonymous session persists until uninstall or sign-out.
- Current WelcomeScreen + SignUpScreen flow replaced with a single screen: enter nickname, tap "Join", you're in.

## Account Recovery (Optional)

- In Profile > Account Recovery, users can link an email or phone to their anonymous account.
- Purely optional, surfaced as a gentle suggestion, never forced.
- If linked, the sign-in screen allows email/phone login to recover.

## Phone Number in Profile

- New "My Phone Number" field in Profile (optional, private, never shown to others).
- Stored on the user's profile, visible only to them.
- Used exclusively as the source for "Share my number" in chat.

## Phone Sharing in Chat

- Phone icon button next to message input (only visible if user has a number saved).
- Sends a special message with `message_type = "phone_contact"`.
- MessageBubble renders it as a styled contact card with phone icon, number, and tap-to-call action.

## Data Model Changes

- **User model:** Add optional `phone_number` field (private). `username` stays required but is set from nickname at signup.
- **Message model:** Add `message_type` field (`"text"` default, `"phone_contact"` for shared numbers).
- **Database migration:** Add `phone_number` to `users`, add `message_type` to `messages`.

## What Gets Removed

- Email + password signup/signin flow
- The "Welcome back" / sign-in path (replaced by anonymous session + optional recovery login)
