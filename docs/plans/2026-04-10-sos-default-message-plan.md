# SOS Default Message Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Let users set a personal default SOS message on their Profile, used automatically when tapping the SOS button.

**Architecture:** New `sos_default_message` column on the `users` table, surfaced through User model → UserService → UserRepository → ProfileScreenModel. HomeScreen reads the user's saved message and passes it to SosFindingScreen instead of the hardcoded fallback.

**Tech Stack:** Kotlin Multiplatform (Compose), Supabase (Postgres), Voyager navigation

---

### Task 1: Supabase migration — add column

**Files:**
- Create: `supabase/migrations/007_sos_default_message.sql`

**Step 1: Write the migration**

```sql
-- Add default SOS message column to users table
ALTER TABLE users ADD COLUMN sos_default_message TEXT;
```

**Step 2: Apply the migration**

Run: `supabase db push` or apply via Supabase dashboard.

**Step 3: Commit**

```bash
git add supabase/migrations/007_sos_default_message.sql
git commit -m "feat: add sos_default_message column to users table"
```

---

### Task 2: Data layer — User model + UserService + UserRepository

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/model/User.kt`
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/remote/UserService.kt`
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/repository/UserRepository.kt`

**Step 1: Add field to User data class**

In `User.kt`, add after the `phoneNumber` field:

```kotlin
@SerialName("sos_default_message") val sosDefaultMessage: String? = null,
```

**Step 2: Add method to UserService**

In `UserService.kt`, add after `updatePhoneNumber`:

```kotlin
suspend fun updateSosDefaultMessage(userId: String, message: String?) {
    db.from("users").update({
        set("sos_default_message", message)
    }) { filter { eq("id", userId) } }
}
```

**Step 3: Add method to UserRepository**

In `UserRepository.kt`, add after `updatePhoneNumber`:

```kotlin
suspend fun updateSosDefaultMessage(userId: String, message: String?) {
    userService.updateSosDefaultMessage(userId, message)
}
```

**Step 4: Commit**

```bash
git add shared/src/commonMain/kotlin/com/gamblechat/data/model/User.kt \
      shared/src/commonMain/kotlin/com/gamblechat/data/remote/UserService.kt \
      shared/src/commonMain/kotlin/com/gamblechat/data/repository/UserRepository.kt
git commit -m "feat: add sosDefaultMessage to User model, service, and repository"
```

---

### Task 3: Localization — add string keys

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/localization/Localization.kt`

**Step 1: Add fields to AppStrings**

In the `AppStrings` data class, add after the `profileLanguageDesc` field (line ~185, after the Language toggle section):

```kotlin
// SOS Message
val profileSosMessage: String,
val profileSosMessageDesc: String,
val profileSosMessagePlaceholder: String,
```

**Step 2: Add Dutch strings**

In `NlStrings`, add after `profileLanguageDesc`:

```kotlin
// SOS Message
profileSosMessage = "SOS Bericht",
profileSosMessageDesc = "Dit bericht wordt automatisch verzonden als je op SOS drukt",
profileSosMessagePlaceholder = "Bijv. Bel me alsjeblieft op +31 6 1234 5678",
```

**Step 3: Add English strings**

In `EnStrings`, add after `profileLanguageDesc`:

```kotlin
// SOS Message
profileSosMessage = "SOS Message",
profileSosMessageDesc = "This message is automatically sent when you press SOS",
profileSosMessagePlaceholder = "E.g. Please call me at +31 6 1234 5678",
```

**Step 4: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/ui/localization/Localization.kt
git commit -m "feat: add SOS message localization strings (NL + EN)"
```

---

### Task 4: ProfileScreenModel — add SOS message editing logic

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreenModel.kt`

**Step 1: Add state fields to ProfileState**

In `ProfileState`, add after `isSavingPhone`:

```kotlin
val isEditingSosMessage: Boolean = false,
val editingSosMessageText: String = "",
val isSavingSosMessage: Boolean = false,
```

**Step 2: Add methods to ProfileScreenModel**

Add after `savePhoneNumber()`:

```kotlin
// SOS default message
fun toggleEditSosMessage() {
    _state.value = _state.value.copy(
        isEditingSosMessage = !_state.value.isEditingSosMessage,
        editingSosMessageText = _state.value.user?.sosDefaultMessage ?: "",
    )
}

fun updateEditingSosMessageText(text: String) {
    _state.value = _state.value.copy(editingSosMessageText = text)
}

fun saveSosMessage() {
    val userId = authRepository.getCurrentUserId() ?: return
    val message = _state.value.editingSosMessageText.trim().ifBlank { null }

    _state.value = _state.value.copy(isSavingSosMessage = true)
    screenModelScope.launch {
        try {
            userRepository.updateSosDefaultMessage(userId, message)
            _state.value = _state.value.copy(
                user = _state.value.user?.copy(sosDefaultMessage = message),
                isSavingSosMessage = false,
                isEditingSosMessage = false,
            )
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                isSavingSosMessage = false,
                error = e.message ?: "Failed to save SOS message",
            )
        }
    }
}
```

**Step 3: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreenModel.kt
git commit -m "feat: add SOS message editing state and save logic to ProfileScreenModel"
```

---

### Task 5: ProfileScreen UI — add SOS Message section

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreen.kt`

**Step 1: Add the SOS Message section**

In `ProfileScreen.kt`, insert the following block between the stats cards section (`Spacer(modifier = Modifier.height(32.dp))` after the stats Row, around line 253) and the Custom Quick Tags section:

```kotlin
// SOS Default Message section
Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Bottom,
) {
    Column(modifier = Modifier.weight(1f)) {
        Text(
            text = strings.profileSosMessage,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = strings.profileSosMessageDesc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Text(
        text = if (state.isEditingSosMessage) strings.profileDone else strings.profileManage,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.clickable {
            if (state.isEditingSosMessage) {
                screenModel.saveSosMessage()
            } else {
                screenModel.toggleEditSosMessage()
            }
        },
    )
}

Spacer(modifier = Modifier.height(12.dp))

if (state.isEditingSosMessage) {
    BasicTextField(
        value = state.editingSosMessageText,
        onValueChange = { screenModel.updateEditingSosMessageText(it) },
        singleLine = false,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = MaterialTheme.colorScheme.onSurface,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceContainerHigh)
                    .padding(16.dp),
            ) {
                if (state.editingSosMessageText.isEmpty()) {
                    Text(
                        text = strings.profileSosMessagePlaceholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                }
                innerTextField()
            }
        },
    )
} else {
    val savedMessage = user?.sosDefaultMessage
    if (savedMessage != null) {
        Text(
            text = savedMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceContainerLow)
                .padding(16.dp),
        )
    } else {
        Text(
            text = strings.profileSosMessagePlaceholder,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceContainerLow)
                .padding(16.dp),
        )
    }
}

Spacer(modifier = Modifier.height(32.dp))
```

**Step 2: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreen.kt
git commit -m "feat: add SOS message section to ProfileScreen"
```

---

### Task 6: HomeScreen — use saved SOS message

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/home/HomeScreen.kt`

**Step 1: Update the SOS button click handler**

Replace the current SosButton block (lines 97-106):

```kotlin
SosButton(
    onClick = {
        navigator.push(
            SosFindingScreen(
                message = "I need support right now",
                quickTag = null,
            ),
        )
    },
)
```

With:

```kotlin
SosButton(
    onClick = {
        navigator.push(
            SosFindingScreen(
                message = currentUser?.sosDefaultMessage ?: "I need support right now",
                quickTag = null,
            ),
        )
    },
)
```

**Step 2: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/home/HomeScreen.kt
git commit -m "feat: use saved SOS default message on HomeScreen"
```

---

### Task 7: Build verification

**Step 1: Run the build**

Run: `./gradlew composeApp:compileKotlinIosArm64` (or the relevant target)
Expected: BUILD SUCCESSFUL

**Step 2: Final commit (if any fixes needed)**

Only if build errors required changes.
