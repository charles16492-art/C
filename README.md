# DocFlow Android project

DocFlow is a local-only Android sample-document UI project. It does not request the Android Internet permission and does not connect to remote services. The document preview is synthetic/sample-only; document export is intentionally disabled.

## Build requirements

- JDK 17
- Gradle 8.9
- Android SDK Platform 35 and Android Build Tools installed
- Internet access may be needed once to download Gradle and Android dependencies. The installed app does not need network access.

## Build

From this directory, run:

```bash
gradle assembleDebug
```

The debug APK is normally written to `app/build/outputs/apk/debug/app-debug.apk`. For a release APK, run `gradle assembleRelease`.

## Signing key

The project retains `docflow.jks` to preserve the existing app signing identity. Keep this file and its password private, backed up, and out of public repositories. Do not share the keystore or signing credentials.

## Version 1.4 changes

- Updated Android Gradle Plugin to 8.7.3 (compatible with Gradle 8.9).
- Updated compile/target SDK to 35.
- Incremented version to 1.4 / versionCode 5.
- Explicitly enforces Java and Kotlin JVM target 17 to prevent the previous CI target mismatch.
