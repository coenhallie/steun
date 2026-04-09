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
