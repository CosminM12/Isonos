# Isonos

Minimal Kotlin Multiplatform starter for the Isonos Android and iOS apps.

- `androidApp/` — Android application entry point.
- `sharedUI/` — Android Compose UI.
- `sharedLogic/` — Kotlin code intended to be shared across platforms.
- `iosApp/` — SwiftUI iOS application scaffold.

Build the Android app from Windows with:

```powershell
.\gradlew.bat :androidApp:assembleDebug
```

Building or running the iOS app requires macOS and Xcode.
