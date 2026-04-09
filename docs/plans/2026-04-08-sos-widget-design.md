# SOS Home Screen Widget — Design

## Overview

Add a home screen widget to both Android and iOS that acts as an SOS button. When tapped, it immediately sends a craving alert to available helpers via the existing SOS infrastructure and opens the app to the SOS finding screen so the user can start chatting.

## Requirements

- **Instant send**: One tap sends the craving alert (no confirmation dialogs)
- **Opens app**: After sending, opens the app to the SOS flow so the user lands in a chat
- **2x1 compact widget**: Icon + text, matching the in-app SOS button design
- **Auth fallback**: If not logged in, opens the app to the login screen
- **Both platforms**: Android (Jetpack Glance) and iOS (WidgetKit + App Intent)

## Visual Design

Matches the existing in-app `SosButton` component exactly:

- Background: `#8F4C35` (SosColor/warm coral), 16dp rounded corners
- Top-left: `✱` icon in white, 28sp
- Title: "SOS Support" in white
- Subtitle: "IMMEDIATE INTERVENTION" in white at 80% opacity, spaced letter tracking
- Entire surface is tappable

## Android — Jetpack Glance

### New files

| File | Purpose |
|------|---------|
| `composeApp/src/androidMain/kotlin/com/gamblechat/widget/SosWidget.kt` | `GlanceAppWidget` — widget UI |
| `composeApp/src/androidMain/kotlin/com/gamblechat/widget/SosWidgetReceiver.kt` | `GlanceAppWidgetReceiver` — system entry point |
| `composeApp/src/androidMain/kotlin/com/gamblechat/widget/SendSosAction.kt` | `ActionCallback` — handles tap |
| `composeApp/src/androidMain/res/xml/sos_widget_info.xml` | Widget metadata (size, preview) |

### Modified files

| File | Change |
|------|--------|
| `gradle/libs.versions.toml` | Add `glance = "1.1.1"` + library entries |
| `composeApp/build.gradle.kts` | Add Glance dependencies to `androidMain` |
| `composeApp/src/androidMain/AndroidManifest.xml` | Add `<receiver>` for `SosWidgetReceiver` |
| `composeApp/src/androidMain/kotlin/com/gamblechat/MainActivity.kt` | Handle `OPEN_SOS` intent extra |

### Tap flow

1. `SendSosAction.onAction()` fires
2. Injects `SendCravingAlertUseCase` via Koin
3. Calls the use case (sends SOS via Supabase edge function)
4. Shows result notification via `NotificationChannels.SOS_RESULT_CHANNEL_ID`
5. Launches `MainActivity` with intent extra `OPEN_SOS = true`
6. `MainActivity` emits navigation event to open `SosFindingScreen`
7. If not authenticated, user lands on login screen naturally

## iOS — WidgetKit + App Intent

### New files

| File | Purpose |
|------|---------|
| `iosApp/SosWidget/SosWidget.swift` | Widget definition + SwiftUI timeline provider |
| `iosApp/SosWidget/SosWidgetBundle.swift` | Widget bundle entry point |
| `iosApp/SosWidget/SendSosIntent.swift` | `AppIntent` that opens app via deep link |
| `iosApp/SosWidget/Info.plist` | Widget extension plist |

### Modified files

| File | Change |
|------|--------|
| `iosApp/iosApp/iOSApp.swift` | Handle `gamblechat://sos` deep link |
| `iosApp/iosApp/Info.plist` | Register `gamblechat://` URL scheme |

### Tap flow

1. User taps widget, `SendSosIntent` fires
2. Intent opens `gamblechat://sos` deep link
3. Main app receives URL, triggers `SendCravingAlertUseCase` via shared KMP code
4. Navigates to `SosFindingScreen`
5. If not authenticated, lands on login screen

### Xcode setup (manual steps)

1. Add Widget Extension target (iOS 17+ deployment target)
2. Add source files to the widget target
3. Register `gamblechat://` URL scheme in main app target
4. No App Group needed — widget delegates to the main app

## Decisions

- **No widget state management** — notification handles success/error feedback
- **No widget configuration** — single-purpose SOS button, nothing to configure
- **No dark mode variant** — coral button is consistent on any wallpaper
- **System font on iOS widget** — Manrope not available in widget extension without bundling; acceptable trade-off
- **iOS delegates to main app** — widget extensions have strict limits; since we need to open the app for chat anyway, deep linking is the reliable pattern

## Dependencies

- `androidx.glance:glance:1.1.1`
- `androidx.glance:glance-appwidget:1.1.1`
- iOS 17+ (for interactive WidgetKit buttons)
