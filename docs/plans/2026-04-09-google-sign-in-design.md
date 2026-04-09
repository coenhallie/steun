# Google Sign-In Design

## Approach

Use the supabase-kt `compose-auth` module to add Google Sign-In on both Android and iOS with minimal platform-specific code.

- Android: Google One Tap / Credential Manager (stays in-app)
- iOS: ASWebAuthenticationSession (system browser sheet)

## Dependencies & Supabase Client

Add `compose-auth` from supabase-kt BOM. Configure `ComposeAuth` plugin with Google provider in `SupabaseProvider.kt` alongside the existing Auth, Postgrest, Realtime, and Functions plugins.

## Auth Layer

- **AuthService**: Add `signInWithGoogle(idToken, nonce)` using Supabase `signInWith(IDToken)` with Google provider.
- **AuthRepository**: Add `signInWithGoogle()` wrapper. Check if profile exists, create if missing (use Google display name as username). Same pattern as `signInWithEmail`.

## UI (AuthScreen)

After the primary CTA button, add:

1. Divider row: "of ga verder met" / "or continue with"
2. Google button: white background, Google logo, "Doorgaan met Google" / "Continue with Google", rounded style matching the app
3. On success: same navigation as email login
4. On failure: friendly localized error message

## Platform Configuration

- **Android**: Google OAuth web client ID in ComposeAuth config for One Tap
- **iOS**: Callback URL scheme for ASWebAuthenticationSession redirect

## Supabase Console (manual)

Enable Google provider in Supabase Auth dashboard. Configure with Google Cloud OAuth client ID + secret.
