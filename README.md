# Pixgram

A visual social photo, stories, and short-video sharing app for Android phones, tablets, and Android TV, built with Kotlin and Jetpack Compose.

## Features

- **Home, Shorts, Subscriptions, Notifications & Library** with both **Liquid Glass** and **Classic** bottom navigation bar styles and optional **Duotone** icons.
- **Docked Bar & Floating Window** quick switcher for Photos, Videos, Shorts, Stories, and Live.
- **Pixgram Control Center** for live system status (app version, online/offline state, account mode, Chrome version), quick toggles (Incognito, Private account, Notifications, Liquid Glass, Duotone icons, Media dock), visible tab chips, and quick actions.
- **Settings**:
  - **Feed & content**: Hide or show any combination of **Shorts**, **Home**, **Subscriptions**, **Notifications**, and **Library** (including hiding all tabs, with a one-tap **Show all tabs** recovery screen).
  - **App updates**: Installed version details, latest available version info, and **Check for updates**.
  - **Update Chrome**: Inspects the installed Google Chrome version via Android `PackageManager`, flags outdated/disabled/missing installs, and links to Google Play or Chrome app info.
  - **About**: App summary, version, package ID, and Android compatibility.
- **Account Status & Moderation UI**: Account standing summary, suspended profile view (`/u/username` / `pixgram://u`), suspended account dialog, and profile edit security check states.
- **Android TV Support**: Declares `LEANBACK_LAUNCHER` and optional `android.software.leanback` / `android.hardware.touchscreen` features so the app installs on both mobile and TV devices.

## Download Pixgram 2.0.00

| Target | Package / File | Notes |
| --- | --- | --- |
| **Android TV** | `pixgram-Android-TV-2.0.00.apk` | Requested release filename for Android TV (`LEANBACK_LAUNCHER`). Not pre-built as a separate APK in this workspace; the current app project builds a single universal APK (`versionName 2.2.4`, `versionCode 2`). |
| **Current Build (Universal)** | `build-outputs/app-pixgram.apk` | Local workspace APK (`APK DOWNLOAD/app-pixgram.apk`, `APK_DOWNLOAD/app-pixgram.apk`) |
| **Debug Build** | `.build-outputs/app-debug.apk` | Latest debug build generated in this workspace |

> **Compatibility note:** The Android project in this repository is currently configured as package `com.aistudio.pixgram.kxmzqr` with `versionName = "2.2.4"`, `versionCode = 2`, `minSdk = 24` (Android 7.0+), and `targetSdk = 36`.

### Installing on Android TV

1. Transfer the APK to your Android TV (or open the downloaded file with a file manager on the TV).
2. Enable **Install unknown apps** for your file manager in Android TV settings if prompted.
3. Install the APK and launch **Pixgram** from the Android TV launcher (`LEANBACK_LAUNCHER`).

## Build & Run

- **Language / UI:** Kotlin, Jetpack Compose, Material Design 3
- **Build System:** Gradle (Kotlin DSL)
- **Debug Build:** `./gradlew :app:assembleDebug`
- **Unit Tests:** `./gradlew :app:testDebugUnitTest`
