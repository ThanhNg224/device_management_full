## 📋 Project Overview

**Device Management** is a full-stack platform designed to manage and update Android-based Face Terminal machines over a local network. The system enables real-time device monitoring, access log viewing, and remote APK updates.

### 🔧 Tech Stack
- **Frontend**: Built with Next.js and Tailwind CSS. Provides a responsive web dashboard to view device status, check logs, and trigger updates.
- **Backend**: Node.js with Express and WebSocket. Handles file uploads, device registration, and sending update commands to terminals.
- **Android Tool**: A native Kotlin service running on rooted Face Terminal devices. Listens for update commands, downloads APKs, and performs silent installation via `pm install -r`.

### 💡 Key Features
- Device table with status (online/offline), CPU/RAM stats, version info
- Detailed device logs fetched from MongoDB
- OTA APK upload + push update per device
- Local-network-first design, no external dependency
- Socket-based real-time communication

This tool is designed for internal deployment in enterprise environments where device fleets need to be maintained efficiently and securely.
<img width="2462" height="1340" alt="image" src="https://github.com/user-attachments/assets/7e07803e-d385-4314-916b-e2380c9fcea5" />

<img width="2455" height="1349" alt="image" src="https://github.com/user-attachments/assets/38374239-b948-4181-8de3-7921179f38e5" />

## Android development

Build from `mobile_app/` with JDK 17, Android SDK Platform 37.2 and Build Tools 36.0.0. The Gradle wrapper uses Gradle 9.9.3; AGP 9.5 uses built-in Kotlin, with Compose and Hilt/KSP kept on compatible versions. The app still supports Android 7.0 (API 24) and above, and the runtime behavior target remains API 36. Updating the target changes Android runtime rules for the boot receiver and foreground synchronization service, so validate cold boot and OTA on a representative terminal before raising it.

For a clean Android SDK installation with the [Android CLI](https://developer.android.com/tools/agents/android-cli/commands/sdk/install), run `android sdk install platforms/android-37.2 build-tools/36.0.0` and accept the SDK license when prompted. Then run `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug`. The JVM tests use synthetic device data and do not contact a terminal. Physical terminal and OTA validation are not part of CI. Kotlin stays at 2.4.21 until Hilt can read Kotlin 2.5 metadata; the newer compiler was tested and rejected by Hilt 2.61.
