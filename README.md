# 👁️ BigBoss Live Voting System & Show Companion

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-2.4.21-purple.svg?logo=kotlin)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.12.2-blue.svg?logo=jetpackcompose)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![Android SDK](https://img.shields.io/badge/Android_SDK-37-green.svg?logo=android)](https://developer.android.com)
[![Gradle](https://img.shields.io/badge/Gradle-9.1.1-02303A.svg?logo=gradle)](https://gradle.org)
[![Targets](https://img.shields.io/badge/Targets-Android%20%7C%20iOS%20%7C%20Desktop%20%7C%20Web%20(Wasm)-orange.svg)](#-supported-platforms)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

An enterprise-grade, single-codebase **Compose Multiplatform (CMP)** reality television fan engagement application targeting **Android**, **iOS**, **Desktop (JVM)**, and **Web (WebAssembly & JavaScript)**. 

This repository contains the complete implementation across all **5 development phases**, featuring live eviction voting, biometric & OTP anti-bot authorization, real-time WebSocket poll updates, offline-first local persistence, adaptive multi-pane interfaces for foldables/tablets, and an interactive fan prediction league.

---

## 📑 Table of Contents
1. [Architecture & System Flow](#-architecture--system-flow)
2. [Complete 5-Phase Implementation Breakdown](#-complete-5-phase-implementation-breakdown)
3. [Responsive Layouts & Breakpoints](#-responsive-layouts--breakpoints)
4. [Supported Platforms & Hardware Abstractions](#-supported-platforms--hardware-abstractions)
5. [Project Directory Layout](#-project-directory-layout)
6. [User Manual & Step-by-Step Operations](#-user-manual--step-by-step-operations)
7. [Getting Started & Build Commands](#-getting-started--build-commands)
8. [Cross-Platform Test Execution](#-cross-platform-test-execution)
9. [Git & GitHub Publication Workflow](#-git--github-publication-workflow)

---

## 🏗️ Architecture & System Flow

```mermaid
graph TD
    subgraph UI ["Compose Multiplatform UI (shared/commonMain)"]
        Scaffold["Responsive Scaffold & Adaptive Navigation (BottomBar / NavigationRail)"]
        Tab1["🗳️ Voting Hub"]
        Tab2["📊 Poll Analytics & Eviction Danger Zone"]
        Tab3["🏆 Fan Prediction League & Season Leaderboard"]
        Tab4["⏰ Show Companion, Episode Notes & Alarms"]
    end

    subgraph Security ["Phase 4: Anti-Bot Verification Layer"]
        SecMgr["VotingSecurityManager"]
        BioAuth["Biometric / Fingerprint / FaceID Challenge"]
        OtpAuth["6-Digit Cryptographic OTP Challenge"]
    end

    subgraph DomainData ["Domain & State (shared/commonMain)"]
        Contestants["Contestant Model & Vote Allocation Engine"]
        Predictions["FanPrediction & Season Points Model"]
        Notes["Show Notes & Category Search Engine"]
        Quota["Daily 10-Vote Quota Limiter"]
    end

    subgraph PersistenceAndSync ["Phase 2: Data Persistence & Sync Engine"]
        Repo["VotingRepository"]
        Storage["LocalStorage Abstraction (SharedPreferences, Preferences, UserDefaults, WebStorage)"]
        Sync["RealtimeSyncEngine (WebSocket Client & Heartbeat Monitor)"]
    end

    subgraph HardwareBridge ["Platform Abstraction (expect / actual)"]
        Notifier["expect fun getNotifier(): Notifier"]
        Bio["expect fun getBiometricAuthenticator(): BiometricAuthenticator"]
        LocalStore["expect fun getLocalStorage(): LocalStorage"]
    end

    subgraph PlatformTargets ["Native Platform Targets"]
        AndroidTarget["Android (AlarmManager, SharedPreferences, BiometricPrompt)"]
        DesktopTarget["Desktop JVM (SystemTray, ThreadPool, Java Preferences)"]
        IOSTarget["iOS (UNUserNotificationCenter, NSUserDefaults, LocalAuthentication)"]
        WebTarget["Web Browser (Wasm & JS LocalStorage, Notification API)"]
    end

    Scaffold --> Tab1
    Scaffold --> Tab2
    Scaffold --> Tab3
    Scaffold --> Tab4

    Tab1 --> SecMgr
    SecMgr --> BioAuth
    SecMgr --> OtpAuth

    Tab1 --> Contestants
    Tab1 --> Quota
    Tab3 --> Predictions
    Tab4 --> Notes

    Contestants <--> Repo
    Quota <--> Repo
    Predictions <--> Repo
    Notes <--> Repo

    Repo <--> Storage
    Repo <--> Sync

    Notifier -.-> AndroidTarget
    Notifier -.-> DesktopTarget
    Notifier -.-> IOSTarget
    Notifier -.-> WebTarget

    Bio -.-> AndroidTarget
    Bio -.-> DesktopTarget
    Bio -.-> IOSTarget
    Bio -.-> WebTarget

    LocalStore -.-> AndroidTarget
    LocalStore -.-> DesktopTarget
    LocalStore -.-> IOSTarget
    LocalStore -.-> WebTarget
```

---

## 🌟 Complete 5-Phase Implementation Breakdown

### 🗳️ Phase 1: Core Voting Hub, Analytics & Hardware Alarm Engine
- **Live Voting Hub**: Cast votes for nominated housemates with instant progress recalculation (`(votes / total) * 100`).
- **Quota Limiting**: Built-in 10 votes/day limit with remaining quota indicators and anti-mistake lockout on immune/safe contestants.
- **Poll Analytics & Eviction Danger Zone**: Dynamic rankings with 🥇 Gold, 🥈 Silver, and 🥉 Bronze indicators, plus automated flagging of the bottom 2 nominated contestants at risk of eviction.
- **Cross-Platform Alarms**: Platform-native timer alarms (10s, 30s, 1m, 5m, 15m, 1h) powered by Android `AlarmManager` wakeup intents, Desktop JVM `ScheduledThreadPool`, iOS `UNUserNotificationCenter`, and Web JavaScript timers.

### 💾 Phase 2: Offline Local Persistence & Real-Time WebSocket Sync
- **Unified `LocalStorage`**: Low-overhead persistent key-value storage engine implemented natively on all four targets:
  - **Android**: `SharedPreferences` in private mode (`MODE_PRIVATE`).
  - **Desktop (JVM)**: `java.util.prefs.Preferences` saved to system user root nodes.
  - **iOS**: Apple `NSUserDefaults.standardUserDefaults`.
  - **Web (Wasm & JS)**: Browser `window.localStorage` accessed via `@JsFun` interop.
- **Real-Time WebSocket Synchronization**: `RealtimeSyncEngine` emulates live bidirectional updates (`wss://live.bigboss-voting.internal`):
  - Ingests incoming vote packets (+2 to +15 votes).
  - Provides connection toggles (*Connected 🟢*, *Connecting 🟡*, *Disconnected ⚪*).
  - Live rolling transaction audit log and one-tap manual sync button in the top app bar.

### 📱 Phase 3: Adaptive Multi-Pane Layouts for Foldables & Tablets
- **Responsive Viewport Breakpoints (`BoxWithConstraints`)**:
  - **Compact (< 600dp)**: Standard smartphone mode with bottom `NavigationBar` and thumb-friendly single column scrolling.
  - **Medium (600dp – 839dp)**: Unfolded foldables and small tablets featuring a side `NavigationRail` and 2-column adaptive voting grid (`LazyVerticalGrid`).
  - **Expanded (>= 840dp)**: Large tablets (landscape) and desktop windows with a leading `NavigationRail` and a **Two-Column Master-Detail Layout**:
    - **Master Column (Left ~58%)**: Voting cards, quick actions, and filter chips.
    - **Detail Column (Right ~42%)**: Selected contestant deep strategy bio, user contribution breakdown, and live WebSocket audit feed.
- **Configuration State Preservation**: All interactive states, selected targets, and draft inputs use `rememberSaveable` to survive screen rotation and folding/unfolding.

### 🛡️ Phase 4: Biometric & OTP Verified Anti-Bot Voting
- **Anti-Bot Verification Engine**: `VotingSecurityManager` prevents automated voting scripts and bot manipulation:
  - **Biometric Authorization Challenge**: Native fingerprint, FaceID, or screen lock verification modal before casting votes.
  - **6-Digit Cryptographic OTP Challenge**: High-security fallback challenge modal requiring users to input randomly generated verification codes.
  - **Strict Mode Toggle**: Real-time switch in the top app bar and navigation rail enabling or disabling strict verification for testing.

### 🏆 Phase 5: Interactive Fan Prediction League & Season Leaderboard
- **Weekly Fan Prediction Questions**: Answer questions on secret tasks, captaincy arena challenges, and eviction outcomes to earn season points (+40 to +75 pts).
- **Persistent Fan Scores & Selections**: User answers and cumulative scores are saved to disk via `VotingRepository`.
- **Season 18 Fan Leaderboard**: Dynamic ranking table featuring top superfan analysts, fan badges, and accuracy percentages.

---

## 📐 Responsive Layouts & Breakpoints

| Device Category | Width | Navigation Mode | Content Layout |
|---|---|---|---|
| **Compact (Phones)** | `< 600dp` | Bottom `NavigationBar` | Single-column `LazyColumn` |
| **Medium (Foldables)** | `600dp` – `839dp` | Leading `NavigationRail` | 2-column `LazyVerticalGrid` |
| **Expanded (Tablets / PC)** | `>= 840dp` | Leading `NavigationRail` + Status | Two-Column Master-Detail Pane |

---

## 🔌 Supported Platforms & Hardware Abstractions

```
shared/
├── src/commonMain/kotlin/   # Shared Compose UI, Repository, State, Expects
├── src/androidMain/kotlin/  # Android Notifier, LocalStorage, Biometrics
├── src/jvmMain/kotlin/      # Desktop Notifier, LocalStorage, Biometrics
├── src/iosMain/kotlin/      # iOS Notifier, LocalStorage, Biometrics
├── src/jsMain/kotlin/       # JS Browser Notifier, LocalStorage, Biometrics
└── src/wasmJsMain/kotlin/   # Wasm Browser Notifier, LocalStorage, Biometrics
```

---

## 📖 User Manual & Step-by-Step Operations

### 1. Voting for a Nominated Contestant
1. Navigate to the **Voting Hub** (first tab `🗳️`).
2. Filter contestants using the chips: **All**, **Nominated**, or **Safe**.
3. Tap **Vote 🗳️** on any nominated contestant card.
4. If **Anti-Bot Strict Mode** is enabled, an authorization dialog appears:
   - Authenticate via the **Biometric** prompt, or tap **Use OTP Code**.
   - If using OTP, type the displayed 6-digit code and tap **Verify & Vote 🗳️**.
5. Your vote is recorded, daily votes decrease by 1, and your contribution badge updates.

### 2. Inspecting Poll Analytics & Eviction Danger
1. Tap the **Poll Analytics** tab (`📊`).
2. Review real-time medal rankings (🥇, 🥈, 🥉).
3. Check the **Eviction Danger Zone** card to see the two lowest-voted nominated contestants.
4. Tap **15s Eviction Alarm** or **1 Min Alarm** to schedule an elimination countdown alert.

### 3. Playing the Fan Prediction League
1. Tap the **Fan League** tab (`🏆`).
2. Review the active prediction questions (e.g., *Next House Captain*, *Wild Card Entry*).
3. Tap your choice to lock in your prediction and earn **+40 to +75 points**.
4. Check your rank and score on the **Season 18 Top Fan Leaderboard**.

### 4. Setting Show Reminders & Alarms
1. Tap the **Show Alarms** tab (`⏰`).
2. Tap `+` to add a note or select a quick preset (*Weekend Ka Vaar Tonight*, *Daily 9 PM Episode*).
3. Choose an alarm timer delay (10s, 30s, 1m, 5m, 15m, 1h) and tap **Save & Set Alarm**.

---

## 🚀 Getting Started & Build Commands

### Prerequisites
- **JDK 17** or **JDK 21** configured in `JAVA_HOME`.
- **Android Studio Ladybug (2024.2+)** or **Fleet**.
- Android SDK Platform **API 37**.
- *(Optional for iOS)* macOS with **Xcode 15+**.

### Build & Run Commands

```bash
# 🤖 Android Application
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:installDebug

# 💻 Desktop Application (JVM)
./gradlew :desktopApp:run
./gradlew :desktopApp:hotRun --auto     # Compose Hot Reload mode

# 🌐 Web Application (WebAssembly & JavaScript)
./gradlew :webApp:wasmJsBrowserDevelopmentRun   # Modern WebAssembly (Fastest)
./gradlew :webApp:jsBrowserDevelopmentRun       # Standard JS fallback

# 🍎 iOS Shared Framework
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
# Then open iosApp/iosApp.xcodeproj in Xcode
```

---

## 🧪 Cross-Platform Test Execution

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

## 📤 Git & GitHub Publication Workflow

To commit and push all updates directly to your GitHub repository:

```bash
# 1. Stage all project changes
git add .

# 2. Commit with semantic message
git commit -m "feat: complete Phase 1-5 with anti-bot voting, fan prediction league, and adaptive UI"

# 3. Ensure branch is main
git branch -M main

# 4. Push to remote origin
git push origin main
```

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
