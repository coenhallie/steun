# SOS Home Screen Widget Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Add an SOS home screen widget to Android (Glance) and iOS (WidgetKit) that opens the app's SOS finding flow with one tap.

**Architecture:** The widget on both platforms opens the main app and triggers navigation to `SosFindingScreen(message = "I'm having a craving", quickTag = "Craving")`. On Android, this is done via an intent extra on `MainActivity`. On iOS, this is done via a `gamblechat://sos` deep link. A new `NavigationEvent.OpenSosFinding` event bridges the platform layer to the shared navigation system.

**Tech Stack:** Jetpack Glance 1.1.1 (Android), WidgetKit + SwiftUI + App Intents (iOS 17+), Kotlin Multiplatform shared navigation events.

---

### Task 1: Add Glance dependencies

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `composeApp/build.gradle.kts`

**Step 1: Add Glance version and libraries to version catalog**

In `gradle/libs.versions.toml`, add to `[versions]`:

```toml
glance = "1.1.1"
```

Add to `[libraries]`:

```toml
# Glance (Android widget)
androidx-glance = { module = "androidx.glance:glance", version.ref = "glance" }
androidx-glance-appwidget = { module = "androidx.glance:glance-appwidget", version.ref = "glance" }
```

**Step 2: Add Glance dependencies to composeApp**

In `composeApp/build.gradle.kts`, add to the `androidMain.dependencies` block:

```kotlin
implementation(libs.androidx.glance)
implementation(libs.androidx.glance.appwidget)
```

**Step 3: Verify project syncs**

Run: `cd /Users/coenhallie/Desktop/projects/gamblechat && ./gradlew composeApp:dependencies --configuration debugCompileClasspath | grep glance`

Expected: Lines showing `androidx.glance:glance:1.1.1` and `androidx.glance:glance-appwidget:1.1.1`

**Step 4: Commit**

```bash
git add gradle/libs.versions.toml composeApp/build.gradle.kts
git commit -m "feat: add Jetpack Glance dependencies for SOS widget"
```

---

### Task 2: Add OpenSosFinding navigation event

The widget needs to trigger navigation to `SosFindingScreen` from outside the Compose tree. Extend the existing `NavigationEvents` system.

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/navigation/NavigationEvents.kt`
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/ui/navigation/AppNavigator.kt`

**Step 1: Add the new event type**

In `NavigationEvents.kt`, add a new event variant to the sealed class:

```kotlin
sealed class NavigationEvent {
    data class OpenSosChat(val chatId: String, val otherUsername: String) : NavigationEvent()
    data object OpenSosFinding : NavigationEvent()
}
```

Add a new emit function in the `NavigationEvents` object:

```kotlin
fun emitOpenSosFinding() {
    _events.tryEmit(NavigationEvent.OpenSosFinding)
}
```

**Step 2: Handle the event in AppNavigator**

In `AppNavigator.kt`, in the `HomeRootScreen.Content()` composable, add a new branch to the `when` block inside the `LaunchedEffect`:

```kotlin
is NavigationEvent.OpenSosFinding -> {
    navigator.push(
        SosFindingScreen(
            message = "I'm having a craving",
            quickTag = "Craving",
        ),
    )
}
```

Add the missing import at the top of the file:

```kotlin
import com.gamblechat.ui.screens.sos.SosFindingScreen
```

**Step 3: Verify the project compiles**

Run: `cd /Users/coenhallie/Desktop/projects/gamblechat && ./gradlew composeApp:compileKotlinAndroid`

Expected: BUILD SUCCESSFUL

**Step 4: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/navigation/NavigationEvents.kt composeApp/src/commonMain/kotlin/com/gamblechat/ui/navigation/AppNavigator.kt
git commit -m "feat: add OpenSosFinding navigation event for widget integration"
```

---

### Task 3: Handle OPEN_SOS intent in MainActivity

When the widget launches `MainActivity` with an `OPEN_SOS` extra, emit the navigation event.

**Files:**
- Modify: `composeApp/src/androidMain/kotlin/com/gamblechat/MainActivity.kt`

**Step 1: Handle the intent extra in onCreate and onNewIntent**

Replace the entire `MainActivity.kt` with:

```kotlin
package com.gamblechat

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.gamblechat.navigation.NavigationEvents
import com.gamblechat.ui.App

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermission()
        handleSosIntent(intent)

        setContent {
            App()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleSosIntent(intent)
    }

    private fun handleSosIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_OPEN_SOS, false) == true) {
            intent.removeExtra(EXTRA_OPEN_SOS)
            NavigationEvents.emitOpenSosFinding()
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    companion object {
        const val EXTRA_OPEN_SOS = "OPEN_SOS"
    }
}
```

**Step 2: Verify the project compiles**

Run: `cd /Users/coenhallie/Desktop/projects/gamblechat && ./gradlew composeApp:compileKotlinAndroid`

Expected: BUILD SUCCESSFUL

**Step 3: Commit**

```bash
git add composeApp/src/androidMain/kotlin/com/gamblechat/MainActivity.kt
git commit -m "feat: handle OPEN_SOS intent extra in MainActivity"
```

---

### Task 4: Create the Android Glance widget

**Files:**
- Create: `composeApp/src/androidMain/kotlin/com/gamblechat/widget/SosWidget.kt`
- Create: `composeApp/src/androidMain/kotlin/com/gamblechat/widget/SosWidgetReceiver.kt`
- Create: `composeApp/src/androidMain/res/xml/sos_widget_info.xml`
- Modify: `composeApp/src/androidMain/AndroidManifest.xml`

**Step 1: Create the widget metadata XML**

Create `composeApp/src/androidMain/res/xml/sos_widget_info.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:initialLayout="@android:layout/simple_list_item_1"
    android:minWidth="180dp"
    android:minHeight="60dp"
    android:resizeMode="horizontal|vertical"
    android:targetCellWidth="3"
    android:targetCellHeight="1"
    android:updatePeriodMillis="0"
    android:widgetCategory="home_screen"
    android:description="@string/widget_description"
    android:previewLayout="@android:layout/simple_list_item_1" />
```

**Step 2: Add string resource for widget description**

Create `composeApp/src/androidMain/res/values/strings.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="widget_description">Quick SOS support button for immediate help</string>
</resources>
```

**Step 3: Create the GlanceAppWidget**

Create `composeApp/src/androidMain/kotlin/com/gamblechat/widget/SosWidget.kt`:

```kotlin
package com.gamblechat.widget

import android.content.Context
import android.content.Intent
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.appwidget.cornerRadius
import androidx.glance.GlanceTheme
import com.gamblechat.MainActivity

class SosWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val sosColor = android.graphics.Color.parseColor("#8F4C35")
            val whiteColor = android.graphics.Color.parseColor("#FFFFFF")
            val whiteAlpha = android.graphics.Color.parseColor("#CCffffff")

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_OPEN_SOS, true)
            }

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(16.dp)
                    .background(androidx.glance.color.ColorProvider(sosColor))
                    .padding(16.dp)
                    .clickable(actionStartActivity(intent)),
                verticalAlignment = Alignment.Vertical.Top,
                horizontalAlignment = Alignment.Horizontal.Start,
            ) {
                Text(
                    text = "\u2731",
                    style = TextStyle(
                        color = ColorProvider(whiteColor),
                        fontSize = 28.sp,
                    ),
                )

                Spacer(modifier = GlanceModifier.height(12.dp))

                Text(
                    text = "SOS Support",
                    style = TextStyle(
                        color = ColorProvider(whiteColor),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Normal,
                    ),
                )

                Spacer(modifier = GlanceModifier.height(2.dp))

                Text(
                    text = "IMMEDIATE INTERVENTION",
                    style = TextStyle(
                        color = ColorProvider(whiteAlpha),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
        }
    }
}
```

**Note:** Glance uses its own `dp` and `sp` units from `androidx.glance.unit`. The `clickable` modifier with `actionStartActivity(intent)` launches the `MainActivity` with the `OPEN_SOS` extra. If the Glance API doesn't expose `clickable` as a modifier directly, use `actionStartActivity` on a `Button` composable instead, or wrap in a `Box` — adjust based on compile errors.

**Step 4: Create the GlanceAppWidgetReceiver**

Create `composeApp/src/androidMain/kotlin/com/gamblechat/widget/SosWidgetReceiver.kt`:

```kotlin
package com.gamblechat.widget

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class SosWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SosWidget()
}
```

**Step 5: Register the receiver in AndroidManifest.xml**

Add inside the `<application>` tag in `composeApp/src/androidMain/AndroidManifest.xml`, after the existing `<receiver>` for `CravingAlertReceiver`:

```xml
<receiver
    android:name=".widget.SosWidgetReceiver"
    android:exported="true">
    <intent-filter>
        <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
    </intent-filter>
    <meta-data
        android:name="android.appwidget.provider"
        android:resource="@xml/sos_widget_info" />
</receiver>
```

**Step 6: Verify the project compiles**

Run: `cd /Users/coenhallie/Desktop/projects/gamblechat && ./gradlew composeApp:assembleDebug`

Expected: BUILD SUCCESSFUL

If there are compile errors in `SosWidget.kt` related to Glance API (e.g., `clickable` not available as modifier, missing imports for `dp`/`sp`), fix them by consulting the Glance API. Common adjustments:
- Import `androidx.glance.unit.dp` and `androidx.glance.unit.sp` if not auto-resolved
- Use `androidx.glance.action.clickable` modifier
- Use `androidx.glance.color.ColorProvider` for color references

**Step 7: Commit**

```bash
git add composeApp/src/androidMain/kotlin/com/gamblechat/widget/ composeApp/src/androidMain/res/xml/sos_widget_info.xml composeApp/src/androidMain/res/values/strings.xml composeApp/src/androidMain/AndroidManifest.xml
git commit -m "feat: add Android SOS home screen widget with Glance"
```

---

### Task 5: Create iOS widget source files

These files go in a new `iosApp/SosWidget/` directory. The user will need to add them as a Widget Extension target in Xcode manually (instructions in Task 6).

**Files:**
- Create: `iosApp/SosWidget/SosWidgetBundle.swift`
- Create: `iosApp/SosWidget/SosWidget.swift`
- Create: `iosApp/SosWidget/SendSosIntent.swift`

**Step 1: Create the Widget Bundle**

Create `iosApp/SosWidget/SosWidgetBundle.swift`:

```swift
import SwiftUI
import WidgetKit

@main
struct SosWidgetBundle: WidgetBundle {
    var body: some Widget {
        SosWidget()
    }
}
```

**Step 2: Create the Widget definition**

Create `iosApp/SosWidget/SosWidget.swift`:

```swift
import SwiftUI
import WidgetKit

struct SosProvider: TimelineProvider {
    func placeholder(in context: Context) -> SosEntry {
        SosEntry(date: Date())
    }

    func getSnapshot(in context: Context, completion: @escaping (SosEntry) -> Void) {
        completion(SosEntry(date: Date()))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<SosEntry>) -> Void) {
        let entry = SosEntry(date: Date())
        // Static widget — no updates needed
        let timeline = Timeline(entries: [entry], policy: .never)
        completion(timeline)
    }
}

struct SosEntry: TimelineEntry {
    let date: Date
}

struct SosWidgetEntryView: View {
    var entry: SosProvider.Entry

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text("\u{2731}")
                .font(.system(size: 28))
                .foregroundColor(.white)

            Spacer()

            Text("SOS Support")
                .font(.system(size: 18, weight: .regular))
                .foregroundColor(.white)

            Text("IMMEDIATE INTERVENTION")
                .font(.system(size: 10, weight: .medium))
                .foregroundColor(.white.opacity(0.8))
                .tracking(1.5)
                .padding(.top, 2)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
        .padding(16)
        .containerBackground(for: .widget) {
            Color(red: 0x8F / 255.0, green: 0x4C / 255.0, blue: 0x35 / 255.0)
        }
    }
}

struct SosWidget: Widget {
    let kind: String = "SosWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: SosProvider()) { entry in
            SosWidgetEntryView(entry: entry)
        }
        .configurationDisplayName("SOS Support")
        .description("Quick SOS support button for immediate help")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}
```

**Step 3: Create the App Intent for interactive button**

Create `iosApp/SosWidget/SendSosIntent.swift`:

```swift
import AppIntents
import Foundation

struct SendSosIntent: AppIntent {
    static var title: LocalizedStringResource = "Send SOS"
    static var description = IntentDescription("Opens GambleChat and sends an SOS alert")
    static var openAppWhenRun: Bool = true

    func perform() async throws -> some IntentResult {
        // The app will be opened via the URL scheme
        // The actual SOS sending is handled by the main app
        return .result()
    }
}
```

**Note:** Since `StaticConfiguration` widgets are tappable by default (tapping anywhere opens the app), and we're using a URL scheme to handle the deep link, the `SendSosIntent` is kept simple. The widget tap will open the app; the deep link handling in `iOSApp.swift` does the rest.

**Step 4: Commit**

```bash
git add iosApp/SosWidget/
git commit -m "feat: add iOS WidgetKit SOS widget source files"
```

---

### Task 6: Configure iOS deep link handling

**Files:**
- Modify: `iosApp/iosApp/iOSApp.swift`
- Modify: `iosApp/iosApp/Info.plist`

**Step 1: Register the URL scheme in Info.plist**

Replace `iosApp/iosApp/Info.plist` with:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>CFBundleDevelopmentRegion</key>
    <string>$(DEVELOPMENT_LANGUAGE)</string>
    <key>CFBundleExecutable</key>
    <string>$(EXECUTABLE_NAME)</string>
    <key>CFBundleIdentifier</key>
    <string>$(PRODUCT_BUNDLE_IDENTIFIER)</string>
    <key>CFBundleInfoDictionaryVersion</key>
    <string>6.0</string>
    <key>CFBundleName</key>
    <string>GambleChat</string>
    <key>CFBundlePackageType</key>
    <string>APPL</string>
    <key>CFBundleShortVersionString</key>
    <string>1.0</string>
    <key>CFBundleVersion</key>
    <string>1</string>
    <key>LSRequiresIPhoneOS</key>
    <true/>
    <key>UILaunchStoryboardName</key>
    <string>LaunchScreen</string>
    <key>UIRequiredDeviceCapabilities</key>
    <array>
        <string>armv7</string>
    </array>
    <key>UISupportedInterfaceOrientations</key>
    <array>
        <string>UIInterfaceOrientationPortrait</string>
    </array>
    <key>CFBundleURLTypes</key>
    <array>
        <dict>
            <key>CFBundleURLSchemes</key>
            <array>
                <string>gamblechat</string>
            </array>
            <key>CFBundleURLName</key>
            <string>com.gamblechat</string>
        </dict>
    </array>
</dict>
</plist>
```

**Step 2: Handle deep link in iOSApp.swift**

Replace `iosApp/iosApp/iOSApp.swift` with:

```swift
import SwiftUI
import ComposeApp
import OneSignalFramework

let ONESIGNAL_APP_ID = "YOUR_ONESIGNAL_APP_ID"

class AppDelegate: NSObject, UIApplicationDelegate {
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        OneSignal.initialize(ONESIGNAL_APP_ID, withLaunchOptions: launchOptions)
        OneSignal.Notifications.requestPermission({ accepted in }, fallbackToSettings: true)
        OneSignal.Notifications.addClickListener(SosNotificationClickListener())

        // Bridge OneSignal calls from Kotlin
        OneSignalBridge.shared.onLogin = { externalUserId in
            OneSignal.login(externalUserId)
        }
        OneSignalBridge.shared.onLogout = {
            OneSignal.logout()
        }
        OneSignalBridge.shared.onInitialize = { _ in
            // Already initialized in AppDelegate
        }

        return true
    }
}

class SosNotificationClickListener: NSObject, OSNotificationClickListener {
    func onClick(event: OSNotificationClickEvent) {
        let data = event.notification.additionalData ?? [:]
        guard let type = data["type"] as? String, type == "sos_chat",
              let chatId = data["chat_id"] as? String else { return }
        let otherUsername = data["other_username"] as? String ?? "Support"
        NavigationEvents.shared.emitOpenSosChat(chatId: chatId, otherUsername: otherUsername)
    }
}

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) var appDelegate

    var body: some Scene {
        WindowGroup {
            ContentView()
                .onOpenURL { url in
                    handleDeepLink(url)
                }
        }
    }

    private func handleDeepLink(_ url: URL) {
        guard url.scheme == "gamblechat" else { return }

        switch url.host {
        case "sos":
            NavigationEvents.shared.emitOpenSosFinding()
        default:
            break
        }
    }
}

struct ContentView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
```

**Step 3: Configure the widget to use the deep link**

Update `iosApp/SosWidget/SosWidget.swift` — add the widget URL to the `SosWidget` configuration so tapping the widget opens the deep link:

In the `SosWidget` struct's body, add `.widgetURL(URL(string: "gamblechat://sos"))` after `.supportedFamilies(...)`:

```swift
struct SosWidget: Widget {
    let kind: String = "SosWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: SosProvider()) { entry in
            SosWidgetEntryView(entry: entry)
        }
        .configurationDisplayName("SOS Support")
        .description("Quick SOS support button for immediate help")
        .supportedFamilies([.systemSmall, .systemMedium])
        .widgetURL(URL(string: "gamblechat://sos"))
    }
}
```

**Step 4: Commit**

```bash
git add iosApp/iosApp/iOSApp.swift iosApp/iosApp/Info.plist iosApp/SosWidget/SosWidget.swift
git commit -m "feat: add iOS deep link handling for SOS widget"
```

---

### Task 7: Document Xcode setup steps

Create a guide for the manual Xcode steps needed to add the Widget Extension target.

**Files:**
- Create: `docs/ios-widget-xcode-setup.md`

**Step 1: Write the setup guide**

Create `docs/ios-widget-xcode-setup.md`:

```markdown
# iOS SOS Widget — Xcode Setup

## Prerequisites

- Xcode 15+ (for iOS 17 WidgetKit features)
- iOS 17+ deployment target for the widget extension

## Steps

### 1. Add Widget Extension Target

1. Open the Xcode project
2. File > New > Target
3. Select "Widget Extension"
4. Configure:
   - Product Name: `SosWidget`
   - Team: (your team)
   - Organization Identifier: `com.gamblechat`
   - Bundle Identifier: `com.gamblechat.SosWidget`
   - Include Configuration App Intent: **No** (we handle it manually)
   - Include Live Activity: **No**
5. Click Finish
6. When prompted "Activate SosWidget scheme?", click **Activate**

### 2. Replace generated files

Xcode generates template files. Replace them with the ones in `iosApp/SosWidget/`:

1. Delete the generated files in the SosWidget group (keep the group/folder)
2. Drag in from `iosApp/SosWidget/`:
   - `SosWidgetBundle.swift`
   - `SosWidget.swift`
   - `SendSosIntent.swift`
3. Make sure "Copy items if needed" is **unchecked** (reference, don't copy)
4. Target membership: ensure all 3 files belong to the `SosWidgetExtension` target only

### 3. Set deployment target

1. Select the `SosWidgetExtension` target
2. General > Minimum Deployments > iOS 17.0

### 4. Register URL scheme (main app)

This should already be in `Info.plist`, but verify:

1. Select the main app target (iosApp)
2. Info tab > URL Types
3. Verify there's an entry with:
   - Identifier: `com.gamblechat`
   - URL Schemes: `gamblechat`

### 5. Build and test

1. Select the main app scheme
2. Build and run on a simulator or device
3. Long-press the home screen > Add Widget > Search "GambleChat"
4. Add the SOS Support widget
5. Tap the widget — it should open the app and navigate to the SOS finding screen
```

**Step 2: Commit**

```bash
git add docs/ios-widget-xcode-setup.md
git commit -m "docs: add iOS widget Xcode setup guide"
```

---

### Task 8: Verify Android widget end-to-end

**Step 1: Build and install the debug APK**

Run: `cd /Users/coenhallie/Desktop/projects/gamblechat && ./gradlew composeApp:installDebug`

Expected: APK installed on connected device/emulator

**Step 2: Add the widget to the home screen**

1. Long-press the home screen
2. Tap "Widgets"
3. Find "GambleChat" in the widget list
4. Drag the SOS Support widget to the home screen
5. Verify it shows the coral background with star icon, "SOS Support", and "IMMEDIATE INTERVENTION"

**Step 3: Test the tap flow**

1. Tap the widget
2. Verify the app opens
3. Verify it navigates to the SOS finding screen (pulsing heart animation)
4. If not logged in, verify it shows the login/welcome screen instead

**Step 4: Final commit if any fixes were needed**

```bash
git add -A
git commit -m "fix: address widget integration issues found during testing"
```
