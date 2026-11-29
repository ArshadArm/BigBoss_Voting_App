# 👁️ BigBoss Live Voting System & Show Companion

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-2.4.21-purple.svg?logo=kotlin)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.12.2-blue.svg?logo=jetpackcompose)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![Android SDK](https://img.shields.io/badge/Android_SDK-37-green.svg?logo=android)](https://developer.android.com)
[![Gradle](https://img.shields.io/badge/Gradle-9.1.1-02303A.svg?logo=gradle)](https://gradle.org)
[![Targets](https://img.shields.io/badge/Targets-Android%20%7C%20iOS%20%7C%20Desktop%20%7C%20Web%20(Wasm)-orange.svg)](#supported-platforms)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

An enterprise-grade, single-codebase **Compose Multiplatform (CMP)** application engineered for reality TV fan engagement, real-time eviction voting, poll analytics, and scheduled show alarm notifications across **Android**, **iOS**, **Desktop (JVM)**, and **Web (WebAssembly & JS)**.

Now updated with **Phase 2 (Offline Local Persistence & Real-time WebSocket syncing)** and **Phase 3 (Adaptive Multi-Pane Layouts for Foldables, Tablets, and Desktops)**!

---

## 📸 Architecture & Multi-Pane Layout Overview

```mermaid
graph TD
    subgraph Viewports ["Adaptive Screen Breakpoints (BoxWithConstraints)"]
        Compact["📱 Compact (< 600dp)<br/>Phones / Folded Foldables"]
        Medium["📖 Medium (600dp - 839dp)<br/>Tablets Portrait / Foldables Unfolded"]
        Expanded["💻 Expanded (>= 840dp)<br/>Tablets Landscape / Desktop"]
    end

    subgraph Navigation ["Adaptive Navigation Hierarchy"]
        BottomNav["NavigationBar (Bottom)"]
        NavRail["NavigationRail (Leading Side) + WebSocket Toggle"]
    end

    subgraph Presentation ["Adaptive Presentation (shared/commonMain)"]
        SinglePane["Single Column / 2-Column Adaptive Grid"]
        MultiPane["Two-Column Master-Detail Pane<br/>(Master: Voting Cards | Detail: Bio, Strategy & WebSocket Feed)"]
    end

    subgraph PersistenceAndSync ["Phase 2: Data & Sync Engine"]
        Repo["VotingRepository"]
        Sync["RealtimeSyncEngine (WebSocket Client & Heartbeat)"]
        Storage["LocalStorage (SharedPreferences, Preferences, UserDefaults, WebStorage)"]
    end

    Compact --> BottomNav --> SinglePane
    Medium --> NavRail --> SinglePane
    Expanded --> NavRail --> MultiPane

    SinglePane --> Repo
    MultiPane --> Repo
    Repo <--> Storage
    Repo <--> Sync
```

---

## ✨ Features at a Glance

| Feature | Description | Platform Support |
|---|---|---|
| **🗳️ Live Voting Engine** | Cast votes for nominated contestants with real-time percentage allocation and a daily 10-vote quota. | All Platforms |
| **💾 Phase 2: Offline Local Persistence** | Disk-backed storage (`LocalStorage`) persisting votes, quotas, and show notes across app restarts via `SharedPreferences` (Android), Java `Preferences` (Desktop), `NSUserDefaults` (iOS), and Web Storage (Wasm/JS). | All Platforms |
| **📡 Phase 2: Real-time WebSocket Sync** | Continuous live polling updates, heartbeat packet processing, manual resync triggers, and connection state toggling. | All Platforms |
| **📱 Phase 3: Adaptive Multi-Pane Layouts** | Responsive screen adaptations: `NavigationRail` + Two-Column Master-Detail pane on large screens (Tablets, Desktops, Foldables unfolded) and bottom `NavigationBar` on phones. | All Platforms |
| **📊 Poll Analytics & Eviction Forecaster** | Live public vote aggregation, 🥇/🥈/🥉 rankings, and automated Eviction Danger Zone alerts. | All Platforms |
| **⏰ Cross-Platform Alarm Engine** | Precision timer alarms (10s to 1h) alerting viewers before voting deadlines and eviction reveals. | Android, Desktop, iOS, Web |
| **📝 Show Notes & Live Search** | Filterable episode journal with categorized tags (`Show Note`, `Eviction Alert`, `Nomination Watch`). | All Platforms |
| **🎨 Material 3 Reality TV Theme** | Custom prime-time television theme with dynamic purple, gold, and crimson palettes. | All Platforms |

For the full architectural specification and future plans, please see [FEATURES.md](./FEATURES.md).

---

## 📐 Responsive Breakpoints & Adaptive Behaviors

- **Compact (`< 600dp`) — Phones & Folded Foldables**:
  - Displays ergonomic bottom `NavigationBar`.
  - Content flows in a clean single-column `LazyColumn` for high thumb reachability.
- **Medium (`600dp` – `839dp`) — Unfolded Foldables & Small Tablets**:
  - Replaces bottom bar with a side `NavigationRail` to maximize vertical reading area.
  - Switches contestant layout into an adaptive 2-column grid (`LazyVerticalGrid`).
- **Expanded (`>= 840dp`) — Tablets (Landscape), Desktops & Widescreen Web**:
  - Displays leading `NavigationRail` with persistent WebSocket connectivity monitors.
  - Splits the interface into an interactive **Two-Column Master-Detail Layout**:
    - **Master Pane (Left ~60%)**: Voting cards, quick deadline alarms, and nomination status filters.
    - **Detail Pane (Right ~40%)**: Selected contestant deep-dive (detailed strategy bio, user contribution tallies, vote progress) alongside a live **WebSocket Audit Feed**.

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
│   ├── src/commonMain/      # App.kt (Adaptive UI), VotingRepository.kt, RealtimeSyncEngine.kt, LocalStorage.kt
│   ├── src/androidMain/     # Android Notifier (AlarmManager) & LocalStorage (SharedPreferences)
│   ├── src/jvmMain/         # Desktop Notifier (SystemTray) & LocalStorage (Java Preferences)
│   ├── src/iosMain/         # iOS Notifier (UNUserNotificationCenter) & LocalStorage (NSUserDefaults)
│   ├── src/jsMain/          # JS Notifier & LocalStorage (window.localStorage)
│   └── src/wasmJsMain/      # Wasm Notifier & LocalStorage (@JsFun window.localStorage)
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

## 🗺️ Roadmap & Phases

- [x] **Phase 1**: Core Voting Hub, Live Analytics, Eviction Forecaster, Cross-Platform Alarm Engine.
- [x] **Phase 2**: Offline Local Persistence (`LocalStorage` across all 4 targets) and Real-time WebSocket syncing engine.
- [x] **Phase 3**: Adaptive Multi-Pane Layouts for Foldables, Tablets, and Desktops (`BoxWithConstraints`, `NavigationRail`, Two-Column Master-Detail).
- [ ] **Phase 4**: Biometric & OTP Verified Anti-Bot Voting.
- [ ] **Phase 5**: Interactive Fan Prediction League & Season Leaderboards.

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
