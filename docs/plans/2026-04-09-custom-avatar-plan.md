# Custom Avatar Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Allow users to pick a photo from their gallery as their avatar, displayed across profile, navigation bar, chat list, and chat screen, with a styled initials fallback.

**Architecture:** Peekaboo library for cross-platform image picking with built-in resize/compress. Supabase Storage for hosting. Shared `AvatarImage` composable replaces all placeholder icons. No platform-specific `expect`/`actual` needed — peekaboo handles resize and returns `ByteArray`, Supabase KT handles upload.

**Tech Stack:** Peekaboo 0.5.2 (image picker + resize), Supabase Storage KT (upload + public URL), Coil 3 (image display), Compose Multiplatform

---

### Task 1: Add Dependencies

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `shared/build.gradle.kts`
- Modify: `composeApp/build.gradle.kts`

**Step 1: Add peekaboo and supabase-storage to version catalog**

In `gradle/libs.versions.toml`, add the peekaboo version and libraries:

```toml
# In [versions] section, add:
peekaboo = "0.5.2"

# In [libraries] section, add:
peekaboo-image-picker = { module = "io.github.onseok:peekaboo-image-picker", version.ref = "peekaboo" }
supabase-storage = { module = "io.github.jan-tennert.supabase:storage-kt" }
```

Note: `supabase-storage` uses the BOM so no version needed.

**Step 2: Add supabase-storage to shared module**

In `shared/build.gradle.kts`, in `commonMain.dependencies`, add after the existing supabase deps:

```kotlin
implementation(libs.supabase.storage)
```

**Step 3: Add peekaboo to composeApp module**

In `composeApp/build.gradle.kts`, in `commonMain.dependencies`, add:

```kotlin
// Image picker
implementation(libs.peekaboo.image.picker)
```

**Step 4: Sync Gradle and verify it compiles**

Run: `./gradlew composeApp:compileKotlinIosSimulatorArm64 --dry-run`
Expected: BUILD SUCCESSFUL (or task graph listed without errors)

**Step 5: Commit**

```bash
git add gradle/libs.versions.toml shared/build.gradle.kts composeApp/build.gradle.kts
git commit -m "deps: add peekaboo image picker and supabase storage"
```

---

### Task 2: Install Supabase Storage Plugin

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/remote/SupabaseProvider.kt`

**Step 1: Add Storage import and install**

Add the Storage plugin to the Supabase client initialization. Add import:

```kotlin
import io.github.jan.supabase.storage.Storage
```

Add in the client builder block, after `install(Functions)`:

```kotlin
install(Storage)
```

**Step 2: Verify it compiles**

Run: `./gradlew shared:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

**Step 3: Commit**

```bash
git add shared/src/commonMain/kotlin/com/gamblechat/data/remote/SupabaseProvider.kt
git commit -m "feat: install Supabase Storage plugin"
```

---

### Task 3: Create Supabase Storage Bucket + RLS Migration

**Files:**
- Create: `supabase/migrations/002_avatar_storage.sql`

**Step 1: Write the migration**

```sql
-- Create avatars storage bucket (public, images only, 5MB limit)
INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES ('avatars', 'avatars', true, 5242880, ARRAY['image/jpeg', 'image/png']);

-- RLS policies for avatars bucket
-- Anyone can view avatars (public bucket, but policies still needed for upload)
CREATE POLICY "Anyone can view avatars"
    ON storage.objects FOR SELECT
    USING (bucket_id = 'avatars');

-- Users can upload/overwrite their own avatar only
CREATE POLICY "Users can upload own avatar"
    ON storage.objects FOR INSERT TO authenticated
    WITH CHECK (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = auth.uid()::text
    );

CREATE POLICY "Users can update own avatar"
    ON storage.objects FOR UPDATE TO authenticated
    USING (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = auth.uid()::text
    );

CREATE POLICY "Users can delete own avatar"
    ON storage.objects FOR DELETE TO authenticated
    USING (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = auth.uid()::text
    );
```

Note: Files will be stored as `{userId}/avatar.jpg` so `storage.foldername` checks the folder matches the user's ID.

**Step 2: Apply migration via Supabase MCP or SQL editor**

Run the migration against the Supabase project using `mcp__supabase__apply_migration` or the Supabase dashboard SQL editor.

**Step 3: Commit**

```bash
git add supabase/migrations/002_avatar_storage.sql
git commit -m "feat: add avatars storage bucket with RLS policies"
```

---

### Task 4: Create AvatarUploadService

**Files:**
- Create: `shared/src/commonMain/kotlin/com/gamblechat/data/remote/AvatarService.kt`

**Step 1: Write the avatar upload service**

```kotlin
package com.gamblechat.data.remote

import io.github.jan.supabase.storage.storage

class AvatarService {
    private val storage = SupabaseProvider.client.storage

    suspend fun uploadAvatar(userId: String, imageBytes: ByteArray): String {
        val bucket = storage["avatars"]
        val path = "$userId/avatar.jpg"

        bucket.upload(path, imageBytes) {
            upsert = true
            contentType = "image/jpeg"
        }

        return bucket.publicUrl(path)
    }
}
```

**Step 2: Register in Koin**

In `shared/src/commonMain/kotlin/com/gamblechat/di/SharedModule.kt`, add import:

```kotlin
import com.gamblechat.data.remote.AvatarService
```

Add in the module block, after the existing services:

```kotlin
singleOf(::AvatarService)
```

**Step 3: Add repository method**

In `shared/src/commonMain/kotlin/com/gamblechat/data/repository/UserRepository.kt`, add `AvatarService` as a constructor parameter and an upload method:

```kotlin
class UserRepository(
    private val userService: UserService,
    private val avatarService: AvatarService,
) {
    // ... existing methods ...

    suspend fun uploadAvatar(userId: String, imageBytes: ByteArray): String {
        val url = avatarService.uploadAvatar(userId, imageBytes)
        userService.updateProfile(userId, username = null, avatarUrl = url, timezone = null)
        return url
    }
}
```

**Step 4: Verify it compiles**

Run: `./gradlew shared:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

**Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/gamblechat/data/remote/AvatarService.kt \
        shared/src/commonMain/kotlin/com/gamblechat/di/SharedModule.kt \
        shared/src/commonMain/kotlin/com/gamblechat/data/repository/UserRepository.kt
git commit -m "feat: add AvatarService for uploading to Supabase Storage"
```

---

### Task 5: Create Shared AvatarImage Composable

**Files:**
- Create: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/components/AvatarImage.kt`

**Step 1: Write the composable**

```kotlin
package com.gamblechat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.gamblechat.ui.theme.SurfaceContainer

@Composable
fun AvatarImage(
    avatarUrl: String?,
    nickname: String?,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val cornerRadius = if (size >= 44.dp) 16.dp else 12.dp
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                if (avatarUrl != null) MaterialTheme.colorScheme.surfaceContainerLow
                else MaterialTheme.colorScheme.primaryContainer
            ),
        contentAlignment = Alignment.Center,
    ) {
        when {
            avatarUrl != null -> {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(size).clip(shape),
                )
            }
            nickname != null -> {
                val initial = nickname.first().uppercase()
                val fontSize = when {
                    size >= 100.dp -> 40.sp
                    size >= 44.dp -> 20.sp
                    else -> 14.sp
                }
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = fontSize,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            else -> {
                val iconSize = when {
                    size >= 100.dp -> 64.dp
                    size >= 44.dp -> 24.dp
                    else -> 16.dp
                }
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                )
            }
        }
    }
}
```

**Step 2: Verify it compiles**

Run: `./gradlew composeApp:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

**Step 3: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/ui/components/AvatarImage.kt
git commit -m "feat: add shared AvatarImage composable with initials fallback"
```

---

### Task 6: Wire Up Profile Screen — Image Picker + Upload

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreenModel.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreen.kt`

**Step 1: Add upload logic to ProfileScreenModel**

Add state fields to `ProfileState`:

```kotlin
data class ProfileState(
    // ... existing fields ...
    val isUploadingAvatar: Boolean = false,
)
```

Add method to `ProfileScreenModel`:

```kotlin
fun uploadAvatar(imageBytes: ByteArray) {
    val userId = authRepository.getCurrentUserId() ?: return
    _state.value = _state.value.copy(isUploadingAvatar = true, error = null)
    screenModelScope.launch {
        try {
            val url = userRepository.uploadAvatar(userId, imageBytes)
            _state.value = _state.value.copy(
                user = _state.value.user?.copy(avatarUrl = url),
                isUploadingAvatar = false,
            )
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                isUploadingAvatar = false,
                error = e.message ?: "Failed to upload avatar",
            )
        }
    }
}
```

**Step 2: Update ProfileScreen avatar section**

Replace the avatar Box (lines 125-155) with the peekaboo picker and `AvatarImage`:

Add imports at top of ProfileScreen.kt:

```kotlin
import com.gamblechat.ui.components.AvatarImage
import com.onseok.peekaboo.image.picker.SelectionMode
import com.onseok.peekaboo.image.picker.ResizeOptions
import com.onseok.peekaboo.image.picker.rememberImagePickerLauncher
import androidx.compose.runtime.rememberCoroutineScope
```

Replace the avatar section (lines 124-155):

```kotlin
// Avatar
val scope = rememberCoroutineScope()
val imagePickerLauncher = rememberImagePickerLauncher(
    selectionMode = SelectionMode.Single,
    scope = scope,
    resizeOptions = ResizeOptions(
        width = 512,
        height = 512,
        compressionQuality = 0.8,
    ),
    onResult = { byteArrays ->
        byteArrays.firstOrNull()?.let { bytes ->
            screenModel.uploadAvatar(bytes)
        }
    },
)

Box(contentAlignment = Alignment.BottomEnd) {
    AvatarImage(
        avatarUrl = user?.avatarUrl,
        nickname = user?.username,
        size = 120.dp,
    )
    // Edit badge
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .clickable { imagePickerLauncher.launch() },
        contentAlignment = Alignment.Center,
    ) {
        if (state.isUploadingAvatar) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
            )
        } else {
            Icon(
                Icons.Default.Edit,
                contentDescription = "Change avatar",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}
```

**Step 3: Verify it compiles**

Run: `./gradlew composeApp:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

**Step 4: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreenModel.kt \
        composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreen.kt
git commit -m "feat: wire up avatar picker and upload on profile screen"
```

---

### Task 7: Replace Top Navigation Bar Avatar (All 3 Screens)

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/home/HomeScreen.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/chat/ChatListScreen.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreen.kt`

The top bar on all three screens currently shows a heart icon in a 36dp circle. Replace with `AvatarImage` showing the current user's avatar.

**Step 1: HomeScreen needs access to current user**

HomeScreen currently has no screen model. Add a parameter or use Koin to get the user's avatar. The simplest approach: inject `UserRepository` and `AuthRepository` directly, load avatar URL as state.

Create a minimal HomeScreenModel or load user info directly. Since the other screens already use screen models, create one:

Create `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/home/HomeScreenModel.kt`:

```kotlin
package com.gamblechat.ui.screens.home

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.gamblechat.data.model.User
import com.gamblechat.data.repository.AuthRepository
import com.gamblechat.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeScreenModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) : ScreenModel {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    init {
        screenModelScope.launch {
            val userId = authRepository.awaitCurrentUserId() ?: return@launch
            _user.value = userRepository.getProfile(userId)
        }
    }
}
```

Register in `UiModule.kt`:

```kotlin
import com.gamblechat.ui.screens.home.HomeScreenModel
// add to module:
factoryOf(::HomeScreenModel)
```

**Step 2: Update HomeScreen top bar**

In `HomeScreen.kt`, add imports and inject the screen model:

```kotlin
import com.gamblechat.ui.components.AvatarImage
import org.koin.compose.koinInject
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
```

At the top of the `HomeScreen` composable, add:

```kotlin
val homeScreenModel = koinInject<HomeScreenModel>()
val currentUser by homeScreenModel.user.collectAsState()
```

Replace the heart icon Box (lines 86-99) with:

```kotlin
AvatarImage(
    avatarUrl = currentUser?.avatarUrl,
    nickname = currentUser?.username,
    size = 36.dp,
)
```

**Step 3: Update ChatListScreen top bar**

ChatListScreen already has a `ChatListScreenModel`. Add user info to its state.

In `ChatListScreenModel`, add a `currentUser` flow (or load it). Check if it already loads user info — if not, add it similarly.

Alternatively, since `ChatListScreenModel` may not have user info, inject `HomeScreenModel` concept or just add user loading to `ChatListScreenModel`. The simplest: add a `currentUserAvatarUrl` and `currentUserNickname` to the ChatList state.

In `ChatListScreen.kt`, replace the heart icon (lines 82-96) the same way as HomeScreen. The ChatListScreenModel already has access to auth. Add user loading there, or share the same approach.

**Pragmatic approach:** Since all 3 screens need the current user's avatar, and the profile screen already has it, the cleanest option is to extract the top bar into a shared composable that loads the current user.

Create `composeApp/src/commonMain/kotlin/com/gamblechat/ui/components/TopBar.kt`:

```kotlin
package com.gamblechat.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamblechat.data.model.User
import com.gamblechat.data.repository.AuthRepository
import com.gamblechat.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.koin.compose.koinInject

@Composable
fun GambleChatTopBar(
    avatarUrl: String?,
    nickname: String?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "GambleChat",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Normal,
            letterSpacing = (-0.3).sp,
        )
        Spacer(modifier = Modifier.weight(1f))
        AvatarImage(
            avatarUrl = avatarUrl,
            nickname = nickname,
            size = 36.dp,
        )
    }
}
```

Then in each screen, replace the top bar Row with `GambleChatTopBar(avatarUrl, nickname)`.

For HomeScreen: use the HomeScreenModel.
For ChatListScreen: add user loading to ChatListScreenModel.
For ProfileScreen: already has `user` in state.

**Step 4: Update ChatListScreen**

Add user info to the ChatListScreenModel state and load it. In `ChatListScreen.kt`, replace the top bar with `GambleChatTopBar`.

**Step 5: Update ProfileScreen**

Replace the top bar with `GambleChatTopBar(user?.avatarUrl, user?.username)`.

**Step 6: Verify it compiles**

Run: `./gradlew composeApp:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

**Step 7: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/ui/components/TopBar.kt \
        composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/home/HomeScreenModel.kt \
        composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/home/HomeScreen.kt \
        composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/chat/ChatListScreen.kt \
        composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/profile/ProfileScreen.kt \
        composeApp/src/commonMain/kotlin/com/gamblechat/ui/di/UiModule.kt
git commit -m "feat: replace nav bar heart icon with user avatar on all screens"
```

---

### Task 8: Show Other User's Avatar in Chat List + Chat Screen

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/chat/ChatListScreen.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/chat/ChatScreen.kt`

**Step 1: Update ChatListItemCard to use AvatarImage**

The `ChatListItem` model already has `otherAvatarUrl: String?`. Replace the Person icon in `ChatListItemCard` (lines 256-278).

For SOS chats, keep the SOS symbol. For random chats, use `AvatarImage`:

```kotlin
// In ChatListItemCard, replace the avatar Box:
if (isSos) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SosColor.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "\u2731",
            fontSize = 20.sp,
            color = SosColor,
        )
    }
} else {
    AvatarImage(
        avatarUrl = item.otherAvatarUrl,
        nickname = item.otherUsername,
        size = 48.dp,
    )
}
```

**Step 2: Update ChatScreen top bar avatar**

The `ChatScreen` constructor already receives `otherUsername`. It needs `otherAvatarUrl` too.

Update the constructor to accept `otherAvatarUrl: String? = null`:

```kotlin
class ChatScreen(
    private val chatId: String,
    private val chatType: String,
    private val otherUsername: String,
    private val isSosSender: Boolean = false,
    private val otherAvatarUrl: String? = null,
) : Screen {
```

Replace the avatar Box in the top bar (lines 109-122):

```kotlin
AvatarImage(
    avatarUrl = otherAvatarUrl,
    nickname = otherUsername,
    size = 44.dp,
)
```

**Step 3: Pass avatar URL when navigating to ChatScreen**

In `ChatListScreen.kt`, update the navigation call (line 193):

```kotlin
navigator.push(
    ChatScreen(
        chatId = chat.chatId,
        chatType = chat.chatType,
        otherUsername = chat.otherUsername,
        isSosSender = chat.isSosSender,
        otherAvatarUrl = chat.otherAvatarUrl,
    )
)
```

**Step 4: Ensure ChatListItem.otherAvatarUrl is populated**

Check the service/repository that builds `ChatListItem` objects. The `otherAvatarUrl` field exists but may not be populated from the database query. Find where chat list items are constructed and ensure the avatar URL is fetched from the users table join.

Look in the ChatRepository or ChatListScreenModel for where `ChatListItem` is built and ensure it includes the `avatar_url` from the other user's profile.

**Step 5: Verify it compiles**

Run: `./gradlew composeApp:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

**Step 6: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/chat/ChatListScreen.kt \
        composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/chat/ChatScreen.kt
git commit -m "feat: show other user's avatar in chat list and chat screen"
```

---

### Task 9: Apply Supabase Migration

**Step 1: Apply the storage bucket migration**

Use `mcp__supabase__apply_migration` to apply `002_avatar_storage.sql` to the Supabase project, or run the SQL manually in the Supabase dashboard.

**Step 2: Verify bucket exists**

Use `mcp__supabase__execute_sql` to check:

```sql
SELECT * FROM storage.buckets WHERE id = 'avatars';
```

Expected: One row with `id = 'avatars'`, `public = true`.

---

### Task 10: Build and Test End-to-End

**Step 1: Build Android**

Run: `./gradlew composeApp:assembleDebug`
Expected: BUILD SUCCESSFUL

**Step 2: Manual test checklist**

- [ ] Profile screen shows initials circle (first letter) when no avatar set
- [ ] Tapping edit badge opens gallery picker
- [ ] After selecting photo, spinner shows on edit badge during upload
- [ ] After upload, avatar image appears on profile
- [ ] Top nav bar on all 3 screens shows the uploaded avatar
- [ ] Chat list shows other user's avatar (or initials fallback)
- [ ] Chat screen top bar shows other user's avatar
- [ ] Closing and reopening app persists the avatar

**Step 3: Commit any fixes**

```bash
git commit -am "fix: avatar integration adjustments"
```
