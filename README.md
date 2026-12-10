# Project Best

Android application source for the Fire Cloud app, based on the replacement archive supplied by the owner.

## Build requirements

- JDK 17
- Android SDK Platform 34 and Build Tools 34.0.0
- Gradle 8.13 (checked-in wrapper)
- Android Gradle Plugin 8.12.0

## Android compatibility

The supplied app module declares minimum SDK 21 and target SDK 34.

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

## Source and build corrections

The `build-readiness` branch expands `ProjectBest.zip` into the source tree during its push build. The build step removes the absent Sketchware Application-class declaration and the absent `DebugActivity` declaration, and removes duplicate INTERNET permissions.

The existing Fire Cloud launcher artwork is retained and used by the manifest. The supplied `SketchwareUtil.java` is retained because it is part of the provided source and is referenced by `MainActivity`. No activity or Java class is added by this repair.

The build workflow also places the supplied Gradle namespace declaration in the Android module's required `android` block.

## Verification scope

GitHub Actions builds a debug APK. A successful build confirms compilation and packaging; it does not prove that every screen, carrier USSD flow, payment flow, or accessibility-service behavior works on a physical device.
