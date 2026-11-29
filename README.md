# 👁️ BigBoss Live Voting System & Show Companion

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-2.4.21-purple.svg?logo=kotlin)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.12.2-blue.svg?logo=jetpackcompose)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![Android SDK](https://img.shields.io/badge/Android_SDK-37-green.svg?logo=android)](https://developer.android.com)
[![Gradle](https://img.shields.io/badge/Gradle-9.1.1-02303A.svg?logo=gradle)](https://gradle.org)
[![Targets](https://img.shields.io/badge/Targets-Android%20%7C%20iOS%20%7C%20Desktop%20%7C%20Web%20(Wasm)-orange.svg)](#supported-platforms)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

An enterprise-grade, single-codebase **Compose Multiplatform (CMP)** application engineered for reality TV fan engagement, real-time eviction voting, poll analytics, and scheduled show alarm notifications across **Android**, **iOS**, **Desktop (JVM)**, and **Web (WebAssembly & JS)**.

---

## 📸 Overview & Architecture

```mermaid
graph TD
    subgraph UI ["Shared UI (shared/commonMain)"]
        Scaffold["App Scaffold & Material 3 Navigation"]
        Tab1["🗳️ Voting Hub"]
        Tab2["📊 Poll Analytics & Rankings"]
        Tab3["⏰ Show Notes & Alarms"]
    end

    subgraph StateLogic ["Domain & State"]
        Contestants["Contestant Model & Vote Allocator"]
        Notes["Show Notes & Search Filter Engine"]
        Quota["Daily Vote Quota (10 votes/day)"]
    end

    subgraph HardwareBridge ["Platform Abstraction (expect/actual)"]
        NotifierBridge["expect fun getNotifier(): Notifier"]
    end

    subgraph Platforms ["Target Platforms"]
        Android["Android (AlarmManager + NotificationCompat)"]
        Desktop["Desktop JVM (SystemTray + ThreadPool)"]
        iOS["iOS (UNUserNotificationCenter)"]
        Web["Web (Wasm & JS Notification API)"]
    end

    Scaffold --> Tab1
    Scaffold --> Tab2
    Scaffold --> Tab3

    Tab1 --> Contestants
    Tab1 --> Quota
    Tab3 --> Notes

    Tab1 -.-> NotifierBridge
    Tab2 -.-> NotifierBridge
    Tab3 -.-> NotifierBridge

    NotifierBridge --> Android
    NotifierBridge --> Desktop
    NotifierBridge --> iOS
    NotifierBridge --> Web
```

---

## ✨ Features at a Glance

| Feature | Description | Platform Support |
|---|---|---|
| **🗳️ Live Voting Engine** | Cast votes for nominated contestants with real-time percentage allocation and a daily 10-vote quota. | All Platforms |
| **📊 Poll Analytics & Eviction Forecaster** | Live public vote aggregation, 🥇/🥈/🥉 rankings, and automated Eviction Danger Zone alerts. | All Platforms |
| **⏰ Cross-Platform Alarm Engine** | Precision timer alarms (10s to 1h) alerting viewers before voting deadlines and eviction reveals. | Android, Desktop, iOS, Web |
| **📝 Show Notes & Live Search** | Filterable episode journal with categorized tags (`Show Note`, `Eviction Alert`, `Nomination Watch`). | All Platforms |
| **🎨 Material 3 Reality TV Theme** | Custom prime-time television theme with dynamic purple, gold, and crimson palettes. | All Platforms |

For the full architectural specification and future plans, please see [FEATURES.md](./FEATURES.md).

---

## 📁 Repository Structure

```
BigBoss_Voting_App/
├── androidApp/               # Android Application Module
│   └── src/main/kotlin/     # MainActivity, TaskAlarmReceiver & AndroidManifest.xml
├── desktopApp/               # Desktop (JVM) Application Module
│   └── src/main/kotlin/     # Main entry point (Compose Window)
├── webApp/                   # Web Application Module
│   ├── src/webMain/         # Kotlin/Wasm & Kotlin/JS ComposeViewport entry
│   └── src/webMain/resources# index.html
├── iosApp/                   # Xcode iOS Application Module
│   └── iosApp/              # SwiftUI App & ContentView
├── shared/                   # Shared Multiplatform Core
│   ├── src/commonMain/      # Shared Compose UI, Models, State & Notifier expect
│   ├── src/androidMain/     # Android Notifier actual (AlarmManager)
│   ├── src/jvmMain/         # Desktop Notifier actual (SystemTray)
│   ├── src/iosMain/         # iOS Notifier actual (UNUserNotificationCenter)
│   ├── src/jsMain/          # JS Notifier actual (Browser Notification)
│   └── src/wasmJsMain/      # Wasm Notifier actual (@JsFun interoperability)
├── gradle/
│   └── libs.versions.toml   # Centralized Version Catalog
├── FEATURES.md              # Detailed Feature Documentation
└── README.md                # Project README
```

---

## 🚀 Getting Started

### Prerequisites
- **JDK 17** or **JDK 21** installed and configured in `JAVA_HOME`.
- **Android Studio Ladybug | 2024.2+** or **Fleet**.
- Android SDK Platform **API 37** (installed via SDK Manager).
- *(For iOS target)* macOS with **Xcode 15+** and CocoaPods / Xcode Command Line Tools.
- *(For Web target)* Modern WebAssembly-compatible browser (Chrome 119+, Firefox 120+, Safari 17+).

---

## 🛠️ Build & Run Commands

### 1. Android App
Run on an emulator or connected device:
```bash
# Build Debug APK
./gradlew :androidApp:assembleDebug

# Install and launch directly via Gradle
./gradlew :androidApp:installDebug
```

### 2. Desktop Application (JVM)
Runs on Windows, macOS, and Linux:
```bash
# Standard Launch
./gradlew :desktopApp:run

# Hot Reload Mode (Instant Compose UI refresh on code changes)
./gradlew :desktopApp:hotRun --auto
```

### 3. Web Application (Wasm & JS)
Launches a local development server in your default browser:
```bash
# WebAssembly target (Fastest, modern browsers)
./gradlew :webApp:wasmJsBrowserDevelopmentRun

# JavaScript target (Fallback for legacy browsers)
./gradlew :webApp:jsBrowserDevelopmentRun
```

### 4. iOS Application
Compile the shared framework and launch in Xcode:
```bash
# Link debug framework for simulator
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
```
Then open `iosApp/iosApp.xcodeproj` in Xcode and select your preferred iPhone simulator.

---

## 🧪 Running Tests

Execute cross-platform unit and host tests:

```bash
# Android host unit tests
./gradlew :shared:testAndroidHostTest

# Desktop JVM tests
./gradlew :shared:jvmTest

# WebAssembly tests
./gradlew :shared:wasmJsTest

# Web JS tests
./gradlew :shared:jsTest

# iOS simulator unit tests (macOS only)
./gradlew :shared:iosSimulatorArm64Test
```

---

## 🗺️ Roadmap

- [x] **Phase 1**: Core Voting Hub, Live Analytics, Eviction Forecaster, Cross-Platform Alarm Engine.
- [ ] **Phase 2**: Offline Local Persistence (Room KMP / DataStore) and Real-time WebSocket syncing.
- [ ] **Phase 3**: Adaptive Multi-Pane Layouts for Foldables and Tablets.
- [ ] **Phase 4**: Biometric & OTP Verified Anti-Bot Voting.

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
