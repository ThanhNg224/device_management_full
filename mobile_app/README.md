# Device Management Android app

The Android module uses Kotlin, Compose, and Hilt. Its JVM coverage exercises the telemetry use cases through an in-memory repository. It does not connect to a backend, start a device service, or execute privileged operations.

## Local verification

Install a JDK 17 and Android SDK Platform 36 with Build Tools 35.0.0. Open this directory in Android Studio, or run these commands from `mobile_app/`:

```sh
bash ./gradlew --version
bash ./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

The Gradle 8.14.5 wrapper checks the distribution checksum. The [mobile-only CI workflow](../.github/workflows/mobile-android.yml) uses the same SDK versions and verifies that the Android debug APK builds, without publishing it. Passing these checks does not validate privileged capabilities, device compatibility, or terminal connectivity.
