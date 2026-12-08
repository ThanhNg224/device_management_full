# Device Management Android app

The Android module uses Kotlin, Compose, and Hilt. Its JVM coverage exercises the telemetry use cases through an in-memory repository. It does not connect to a backend, start a device service, or execute privileged operations.

## Local verification

Install a JDK 17 and Android SDK Platform 36 with Build Tools 35.0.0. Open this directory in Android Studio, or run these commands from `mobile_app/`:

```sh
bash ./gradlew --version
bash ./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

AndroidX Activity is on the 1.12.4 patch line, and Hilt code generation uses KSP. The Gradle 8.14.8 wrapper checks the distribution checksum. The [mobile-only CI workflow](../.github/workflows/mobile-android.yml) uses the same SDK versions and verifies that the Android debug APK builds, without publishing it. Passing these checks does not validate privileged capabilities, device compatibility, or terminal connectivity.

## Dashboard boundaries

The Device Info feature has a read-only dashboard gateway. The app binds it to its existing telemetry use cases through Hilt. A domain stream delivers independent configuration, performance, version, and availability updates; an immutable UI state reducer keeps the last known values when a source is unavailable. Compose observes the state through the route's lifecycle. Existing device commands and heartbeat service behavior are outside this dashboard boundary.
