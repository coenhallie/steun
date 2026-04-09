# Anonymous Signup + Phone Sharing — Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Replace email/password auth with nickname-only anonymous signup, add optional account recovery, and add one-tap phone number sharing in chat via styled contact cards.

**Architecture:** Supabase Anonymous Auth replaces Email auth. New DB migration adds phone_number and message_type columns. Onboarding screens simplified. Profile gets phone number field. Chat gets share-number button and contact card rendering.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, Supabase-kt (Anonymous Auth), Voyager, Koin

---

### Task 1: Database migration

**Files:**
- Create: `supabase/migrations/002_anonymous_auth_phone_sharing.sql`

Add phone_number to users, message_type to messages, update custom_quick_tags column if not present.

### Task 2: Update AuthService for anonymous auth

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/remote/AuthService.kt`

Replace email signUp/signIn with `signInAnonymously()`. Add method to link email/phone for recovery.

### Task 3: Update AuthRepository

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/repository/AuthRepository.kt`

Simplify signUp to take only nickname+timezone. Remove email/password params. Add linkEmail/linkPhone for recovery.

### Task 4: Update User model

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/model/Message.kt`
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/model/User.kt`

Add phone_number to User. Add message_type to Message.

### Task 5: Update UserService

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/remote/UserService.kt`

Add updatePhoneNumber method.

### Task 6: Update UserRepository

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/repository/UserRepository.kt`

Expose updatePhoneNumber.

### Task 7: Rewrite WelcomeScreen

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/onboarding/WelcomeScreen.kt`

Remove "Welcome back" button. Keep "Join the community" → new JoinScreen.

### Task 8: Replace SignUpScreen with JoinScreen

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/onboarding/SignUpScreen.kt`

Single field: nickname. Tap "Join" → anonymous auth + profile creation.

### Task 9: Add phone number to ProfileScreen

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreen.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreenModel.kt`

New card for "My Phone Number" with edit/save. Account recovery section.

### Task 10: Add phone sharing to ChatScreen

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/chat/ChatScreen.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/chat/ChatScreenModel.kt`

Phone icon button in input row. Sends message with messageType="phone_contact".

### Task 11: Add contact card rendering to MessageBubble

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/chat/components/MessageBubble.kt`

Render phone_contact messages as styled card with phone icon and tap-to-call.
