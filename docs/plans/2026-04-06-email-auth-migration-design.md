# Email Auth Migration Design

## Goal
Replace anonymous Supabase auth with email+password registration. Users must stay logged in across app restarts to minimize time-to-help.

## Auth Screen
Single `AuthScreen` replaces both `JoinScreen` and `RecoverAccountScreen`. Two modes toggled by a bottom link:

**Sign Up mode** (default): username, email, password fields. "Create Account" button.
**Log In mode**: email, password fields. "Log In" button.

Toggle links: "Already have an account? Log in" / "Don't have an account? Sign up"

On success, `App.kt`'s reactive `SessionStatus` observer navigates to `MainApp()` automatically.

## WelcomeScreen
Single CTA: "Get Started" -> pushes `AuthScreen`. Updated tagline (remove "No email needed" copy).

## Auth Layer
- `AuthService.signUpAnonymously()` -> `AuthService.signUp(email, password, nickname, timezone)` using `auth.signUpWith(Email)`
- `AuthRepository.signUp()` updated to pass email + password
- `linkEmail()` removed from AuthService and AuthRepository

## Cleanup
- Delete: `JoinScreen.kt`, `RecoverAccountScreen.kt`
- Remove: Account Recovery card from ProfileScreen + related ProfileScreenModel state/methods
- Remove: `linkEmail()` from AuthService, AuthRepository

## Unchanged
- `App.kt` routing (already reactive on SessionStatus)
- Session persistence (Supabase KMP SDK default)
- `User` model and `users` table schema
- `signInWithEmail()` in AuthService (reused for login mode)
