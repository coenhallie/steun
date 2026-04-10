# SOS Default Message — Design

## Summary

Users can set a personal default SOS message on their Profile screen. When they tap the SOS button on HomeScreen, this saved message is sent instead of the hardcoded "I need support right now". If no custom message is set, the existing hardcoded fallback is used.

## Data layer

- New nullable column on `users` table: `sos_default_message TEXT`
- New field on `User` data class: `sosDefaultMessage: String?`
- New method on `UserService` / `UserRepository`: `updateSosDefaultMessage(userId, message)`
- Supabase migration: `ALTER TABLE users ADD COLUMN sos_default_message TEXT;`

## Profile screen

- New "SOS Message" section placed between the stats cards and the Custom Quick Tags section
- Same inline editing pattern as phone number: title + description text, "Edit"/"Done" toggle, `BasicTextField` in a `SurfaceContainerHigh` rounded card
- Placeholder text: `"e.g. Please call me at +31 6 1234 5678"`
- Multiline (`singleLine = false`)
- ProfileState gets `isEditingSosMessage: Boolean` and `editingSosMessageText: String`
- ProfileScreenModel gets `toggleEditSosMessage()`, `updateEditingSosMessageText()`, `saveSosMessage()`

## HomeScreen change

- HomeScreenModel already loads the current user
- SOS button click uses `user.sosDefaultMessage ?: "I need support right now"` as the message passed to `SosFindingScreen`

## What stays the same

- SosFindingScreen, SendSosUseCase, send-sos edge function — all untouched, they already accept a `message` parameter
- No new UI components, no bottom sheets, no new libraries

## Localization

- New string keys: `profileSosMessage`, `profileSosMessageDesc`, `profileSosMessagePlaceholder`
