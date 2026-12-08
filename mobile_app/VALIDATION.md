# Android validation

## Offline verification

From `mobile_app/`, with JDK 17 and the SDK packages listed in the [root README](../README.md#android-development):

```sh
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

| Check | What it proves | What it does not prove |
| --- | --- | --- |
| Offline dashboard JVM tests | A fresh state receives independent version, configuration, and performance updates from fake sources; a failure stays isolated; passive collection does not read the serial; cancelling the consumer stops an outstanding collector. | Activity launch, permission prompts, real hardware data, or foreground service behavior. |
| Debug APK inspection | The packaged minimum is API 24, the target is API 36, and the legacy storage permission is declared only through API 28. The toolchain compiles against API 37.2. | Device compatibility at runtime or a signed release. |
| Android lint | Static resource, manifest, and source checks. Remaining diagnostics are visible in CI logs. | Terminal boot, reconnect after boot, or any live operation. |

The JVM suite makes no network requests. It does not exercise a terminal, send commands, or perform updates. Building an APK or running this suite is not a recommendation to install or launch the app against a live fleet.

## Before considering a target-SDK change

Keep target API 36 until a representative managed terminal is available in an isolated, authorized environment. Record the commit, APK identity and build type, terminal model and OS/build, and the observed result for cold boot, the dashboard, foreground synchronization after restart, and the existing managed update lifecycle. Mark missing observations **not tested**. Compare them with an API 36 baseline before deciding whether to raise the target. No such device acceptance is covered by the offline checks above.
