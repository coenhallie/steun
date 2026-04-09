# Google Sign-In Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Add "Continue with Google" OAuth sign-in to the auth screen on both Android and iOS.

**Architecture:** Use supabase-kt's standard `signInWith(Google)` OAuth flow. On Android, this opens a Chrome Custom Tab; on iOS, supabase-kt uses `ASWebAuthenticationSession` (system browser sheet). After successful OAuth, the app catches the deep link callback, Supabase establishes the session, and the existing `SessionStatus.Authenticated` observer in App.kt navigates to the main app. Profile creation for first-time Google users is handled in App.kt's session observer.

**Tech Stack:** supabase-kt 3.1.0 Auth (already installed), Android deep links, iOS URL scheme (already configured)

---

### Task 1: Configure Auth plugin for OAuth callbacks

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/remote/SupabaseProvider.kt`

**Step 1: Add scheme and host to Auth plugin config**

```kotlin
install(Auth) {
    scheme = "gamblechat"
    host = "login-callback"
}
```

This tells Supabase which redirect URL to use after OAuth: `gamblechat://login-callback`.

**Step 2: Verify it compiles**

Run: `./gradlew :shared:compileKotlinIosArm64`
Expected: BUILD SUCCESSFUL

**Step 3: Commit**

```bash
git add shared/src/commonMain/kotlin/com/gamblechat/data/remote/SupabaseProvider.kt
git commit -m "feat: configure Auth plugin with OAuth callback scheme"
```

---

### Task 2: Add Android deep link handling

**Files:**
- Modify: `composeApp/src/androidMain/AndroidManifest.xml`
- Modify: `composeApp/src/androidMain/kotlin/com/gamblechat/MainActivity.kt`

**Step 1: Add deep link intent-filter to AndroidManifest.xml**

Add to the `<activity>` element, after the existing LAUNCHER intent-filter:

```xml
<intent-filter>
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="gamblechat" android:host="login-callback" />
</intent-filter>
```

**Step 2: Handle auth deep links in MainActivity**

Import `SupabaseProvider` and `handleDeeplinks`:

```kotlin
import com.gamblechat.data.remote.SupabaseProvider
import io.github.jan.supabase.auth.handleDeeplinks
```

Update `onCreate` — add `SupabaseProvider.client.handleDeeplinks(intent)` before `setContent`:

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    requestNotificationPermission()
    handleSosIntent(intent)
    SupabaseProvider.client.handleDeeplinks(intent)

    setContent { App() }
}
```

Update `onNewIntent` — also handle deep links:

```kotlin
override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    handleSosIntent(intent)
    SupabaseProvider.client.handleDeeplinks(intent)
}
```

**Step 3: Verify it compiles**

Run: `./gradlew :composeApp:compileDebugKotlin`
Expected: BUILD SUCCESSFUL

**Step 4: Commit**

```bash
git add composeApp/src/androidMain/AndroidManifest.xml composeApp/src/androidMain/kotlin/com/gamblechat/MainActivity.kt
git commit -m "feat: add Android deep link handling for OAuth callback"
```

---

### Task 3: Add iOS auth callback handling

**Files:**
- Modify: `iosApp/iosApp/iOSApp.swift`

**Step 1: Handle auth callback in handleDeepLink**

The `gamblechat` URL scheme is already registered in Info.plist. Update the `handleDeepLink` function to pass auth callbacks to Supabase:

```swift
import Shared

private func handleDeepLink(_ url: URL) {
    guard url.scheme == "gamblechat" else { return }

    switch url.host {
    case "login-callback":
        // Supabase Auth handles the OAuth token exchange automatically
        // when the session detects the callback URL
        break
    case "sos":
        NavigationEvents.shared.emitOpenSosFinding()
    default:
        break
    }
}
```

Note: supabase-kt on iOS uses `ASWebAuthenticationSession` which handles the callback internally. The deep link handler is a fallback. The session is established automatically.

**Step 2: Commit**

```bash
git add iosApp/iosApp/iOSApp.swift
git commit -m "feat: add iOS auth callback deep link handler"
```

---

### Task 4: Ensure profile exists after OAuth sign-in

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/remote/AuthService.kt`
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/repository/AuthRepository.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/App.kt`

**Step 1: Add getOAuthMetadata to AuthService**

Add method to extract display name from OAuth user metadata (Google provides `full_name`, `name`, or `email`):

```kotlin
fun getOAuthDisplayName(): String? {
    val user = auth.currentUserOrNull() ?: return null
    val meta = user.userMetadata ?: return null
    return (meta["full_name"] ?: meta["name"])
        ?.toString()?.trim('"')
}
```

**Step 2: Add ensureProfileExists to AuthRepository**

This is called after any OAuth sign-in to create the profile if it doesn't exist:

```kotlin
suspend fun ensureProfileExists() {
    val userId = awaitCurrentUserId() ?: return
    val existing = userService.getProfile(userId)
    if (existing != null) return

    val name = authService.getOAuthDisplayName()
        ?: "User-${userId.take(8)}"
    val timezone = kotlinx.datetime.TimeZone.currentSystemDefault().id
    userService.createProfile(userId, name, timezone)
}
```

Add `import kotlinx.datetime.TimeZone` to the imports.

**Step 3: Call ensureProfileExists in App.kt session observer**

In the `SessionStatus.Authenticated` branch of the `LaunchedEffect`, add a try/catch around profile creation:

```kotlin
is SessionStatus.Authenticated -> {
    notificationManager.startPersistentNotification()
    val userId = authRepository.getCurrentUserId()
    if (userId != null) {
        try {
            authRepository.ensureProfileExists()
        } catch (_: Exception) {
            // Profile creation may fail on network error; non-blocking
        }
        oneSignalManager.login(userId)
        userRepository.updateLastSeen(userId)
    }
}
```

**Step 4: Verify it compiles**

Run: `./gradlew :shared:compileKotlinIosArm64`
Expected: BUILD SUCCESSFUL

**Step 5: Commit**

```bash
git add shared/src/commonMain/kotlin/com/gamblechat/data/remote/AuthService.kt \
        shared/src/commonMain/kotlin/com/gamblechat/data/repository/AuthRepository.kt \
        composeApp/src/commonMain/kotlin/com/gamblechat/ui/App.kt
git commit -m "feat: ensure user profile exists after OAuth sign-in"
```

---

### Task 5: Add localization strings

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/localization/Localization.kt`

**Step 1: Add string fields to the data class**

Add after `authErrorGeneric`:

```kotlin
val authOrContinueWith: String,
val authContinueWithGoogle: String,
val authErrorGoogleSignIn: String,
```

**Step 2: Add Dutch values**

After the existing `authErrorGeneric` Dutch value:

```kotlin
authOrContinueWith = "of ga verder met",
authContinueWithGoogle = "Doorgaan met Google",
authErrorGoogleSignIn = "Inloggen met Google is mislukt. Probeer het opnieuw.",
```

**Step 3: Add English values**

After the existing `authErrorGeneric` English value:

```kotlin
authOrContinueWith = "or continue with",
authContinueWithGoogle = "Continue with Google",
authErrorGoogleSignIn = "Google sign-in failed. Please try again.",
```

**Step 4: Verify it compiles**

Run: `./gradlew :composeApp:compileKotlinIosArm64`
Expected: BUILD SUCCESSFUL

**Step 5: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/ui/localization/Localization.kt
git commit -m "feat: add Google sign-in localization strings"
```

---

### Task 6: Add AuthService.signInWithGoogle

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/remote/AuthService.kt`

**Step 1: Add signInWithGoogle method**

```kotlin
import io.github.jan.supabase.auth.providers.Google

suspend fun signInWithGoogle() {
    auth.signInWith(Google)
}
```

This opens the OAuth browser flow. The callback is handled by deep links (Android) or ASWebAuthenticationSession (iOS).

**Step 2: Add signInWithGoogle to AuthRepository**

In `AuthRepository.kt`:

```kotlin
suspend fun signInWithGoogle() {
    authService.signInWithGoogle()
}
```

**Step 3: Verify it compiles**

Run: `./gradlew :shared:compileKotlinIosArm64`
Expected: BUILD SUCCESSFUL

**Step 4: Commit**

```bash
git add shared/src/commonMain/kotlin/com/gamblechat/data/remote/AuthService.kt \
        shared/src/commonMain/kotlin/com/gamblechat/data/repository/AuthRepository.kt
git commit -m "feat: add signInWithGoogle to auth layer"
```

---

### Task 7: Add Google button to AuthScreen

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/onboarding/AuthScreen.kt`

**Step 1: Add the divider and Google button after the primary CTA**

After the existing `Spacer(modifier = Modifier.height(24.dp))` on line 230 (after the Button), replace the spacer and add the Google section before the toggle row:

Replace this block (lines 230-231):
```kotlin
            Spacer(modifier = Modifier.height(24.dp))

            // Toggle sign up / log in
```

With:

```kotlin
            Spacer(modifier = Modifier.height(24.dp))

            // Divider with "or continue with"
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
                Text(
                    text = strings.authOrContinueWith,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Google sign-in button
            var isGoogleLoading by remember { mutableStateOf(false) }

            Button(
                onClick = {
                    isGoogleLoading = true
                    error = null
                    scope.launch {
                        try {
                            authRepository.signInWithGoogle()
                        } catch (e: Exception) {
                            error = strings.authErrorGoogleSignIn
                        } finally {
                            isGoogleLoading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                enabled = !isLoading && !isGoogleLoading,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SurfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                if (isGoogleLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    GoogleLogo(modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = strings.authContinueWithGoogle,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Toggle sign up / log in
```

**Step 2: Add GoogleLogo composable**

Add at the bottom of the file, after the `FooterLink` composable:

```kotlin
@Composable
private fun GoogleLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2
        val cy = h / 2
        val r = w * 0.45f
        val strokeW = w * 0.18f

        // Blue arc (top-right)
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -45f, sweepAngle = -105f,
            useCenter = false, style = Stroke(width = strokeW, cap = StrokeCap.Butt),
            topLeft = Offset(cx - r, cy - r), size = Size(r * 2, r * 2),
        )
        // Green arc (bottom-right)
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 75f, sweepAngle = -120f,
            useCenter = false, style = Stroke(width = strokeW, cap = StrokeCap.Butt),
            topLeft = Offset(cx - r, cy - r), size = Size(r * 2, r * 2),
        )
        // Yellow arc (bottom-left)
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 75f, sweepAngle = 60f,
            useCenter = false, style = Stroke(width = strokeW, cap = StrokeCap.Butt),
            topLeft = Offset(cx - r, cy - r), size = Size(r * 2, r * 2),
        )
        // Red arc (top-left)
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 135f, sweepAngle = 75f,
            useCenter = false, style = Stroke(width = strokeW, cap = StrokeCap.Butt),
            topLeft = Offset(cx - r, cy - r), size = Size(r * 2, r * 2),
        )
        // Blue horizontal bar (the "notch" of the G)
        drawRect(
            color = Color(0xFF4285F4),
            topLeft = Offset(cx, cy - strokeW / 2),
            size = Size(r + strokeW / 2, strokeW),
        )
    }
}
```

Add these imports at the top of the file:

```kotlin
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
```

**Step 3: Verify it compiles**

Run: `./gradlew :composeApp:compileKotlinIosArm64`
Expected: BUILD SUCCESSFUL

**Step 4: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/ui/screens/onboarding/AuthScreen.kt
git commit -m "feat: add Google sign-in button to auth screen"
```

---

### Task 8: Configure Supabase Dashboard (manual)

This task requires manual action in the browser.

**Step 1: Enable Google provider in Supabase**

1. Go to Supabase Dashboard → Authentication → Providers
2. Enable **Google**
3. You'll need a Google OAuth **Client ID** and **Client Secret**

**Step 2: Create Google OAuth credentials**

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create or select a project
3. Go to APIs & Services → Credentials
4. Create OAuth 2.0 Client ID (type: **Web application**)
5. Add authorized redirect URI: `https://kpnpbxlqxrmwsreepoew.supabase.co/auth/v1/callback`
6. Copy the Client ID and Client Secret

**Step 3: Configure in Supabase**

1. Paste the Client ID and Client Secret into the Supabase Google provider config
2. Save

**Step 4: Test**

1. Run the app on a device/simulator
2. Tap "Continue with Google" on the auth screen
3. Complete the Google OAuth flow
4. Verify the app navigates to the main screen
5. Verify the user profile was created in the `users` table
