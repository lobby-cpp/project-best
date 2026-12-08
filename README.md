# Project Best

Android application source for the **Fire Cloud Bundles** app.

## Requirements

- Minimum supported Android version: Android 6.0 (API 23).

- Android Studio with Android SDK Platform 34 and Build Tools 34.0.0
- JDK 17
- Gradle 8.13 (the checked-in Gradle wrapper uses this version)
- Android Gradle Plugin 8.12.0

## Android compatibility

The minimum SDK is API 23 because Firebase Realtime Database 22.0.0 requires API 23 or newer. Android 5.x devices (API 21–22) are no longer supported.

## Build

On macOS or Linux:

```bash
./gradlew assembleDebug
```

On Windows:

```bat
gradlew.bat assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Project materialization

The initial repository upload is `ProjectBest.zip`. The `build-readiness` branch's GitHub Actions workflow expands that archive into the repository source tree, applies the manifest cleanup described below, generates the Gradle 8.13 wrapper, and commits the expanded project to this branch. The original ZIP is retained as the uploaded source archive.

## Manifest cleanup

The application manifest is normalized by:
- Removing the duplicate `INTERNET` permission.
- Removing the reference to the absent `SketchApplication` class (the application uses the Android default Application class).
- Removing the absent `DebugActivity` declaration.

The existing launcher activity and application ID are preserved.

## Firebase configuration

The archive contains Firebase client configuration values in `app/src/main/res/values/secrets.xml`. These are client configuration values, not a substitute for server-side Firebase security. Verify Realtime Database Security Rules, restrict API keys where supported, and avoid putting service-account credentials or other privileged secrets in the Android app.

No `google-services.json` is included. The project currently uses its bundled resource values and calls `FirebaseApp.initializeApp(...)`; validate Firebase initialization and live database access against the intended Firebase project before release.

## Verification scope

GitHub Actions runs a debug APK build. A successful build confirms compilation and packaging only; it does not prove that every screen, Firebase operation, phone-call flow, or accessibility-service behavior works. The archive does not include an automated test suite.

## Release caution

Before publishing, review permissions, cleartext HTTP usage, backup behavior, legacy storage settings, API-key restrictions, Firebase database rules, and the app's handling of user data. These behaviors are intentionally not changed by the build-readiness preparation.
