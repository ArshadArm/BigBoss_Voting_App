# 👁️ BigBoss Live Voting System & Show Companion

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-2.4.21-purple.svg?logo=kotlin)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.12.2-blue.svg?logo=jetpackcompose)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![Android SDK](https://img.shields.io/badge/Android_SDK-37-green.svg?logo=android)](https://developer.android.com)
[![Gradle](https://img.shields.io/badge/Gradle-9.1.1-02303A.svg?logo=gradle)](https://gradle.org)
[![Targets](https://img.shields.io/badge/Targets-Android%20%7C%20iOS%20%7C%20Desktop%20%7C%20Web%20(Wasm)-orange.svg)](#-supported-platforms--hardware-abstractions)

A single-codebase **Compose Multiplatform (CMP)** reality television fan engagement application targeting **Android**, **iOS**, **Desktop (JVM)**, and **Web (WebAssembly & JavaScript)**.

This repository contains the complete implementation across all **5 development phases** plus newly shipped features: live eviction voting, biometric & OTP anti-bot authorization, real-time WebSocket poll updates, offline-first local persistence, adaptive multi-pane interfaces for foldables/tablets, interactive fan prediction league, **live fan emoji reaction hype engine**, **dynamic multi-theme switcher**, **Eviction What-If Simulator**, and **Control Center preference management**.

---

## 📑 Table of Contents
1. [Architecture & System Flow](#-architecture--system-flow)
2. [Complete Feature Breakdown & New Shipments](#-complete-feature-breakdown--new-shipments)
3. [Responsive Layouts & Breakpoints](#-responsive-layouts--breakpoints)
4. [Supported Platforms & Hardware Abstractions](#-supported-platforms--hardware-abstractions)
5. [User Manual & Step-by-Step Operations](#-user-manual--step-by-step-operations)
6. [Getting Started & Build Commands](#-getting-started--build-commands)
7. [Cross-Platform Test Execution](#-cross-platform-test-execution)
8. [Git & GitHub Publication Workflow](#-git--github-publication-workflow)

---

## 🏗️ Architecture & System Flow

```mermaid
graph TD
    subgraph UI ["Compose Multiplatform UI (shared/commonMain)"]
        Scaffold["Responsive Scaffold, Multi-Theme Engine & Adaptive Navigation (BottomBar / NavigationRail)"]
        Tab1["🗳️ Voting Hub (Search, Sort & Fan Reactions)"]
        Tab2["📊 Poll Analytics & Eviction What-If Simulator"]
        Tab3["🏆 Fan Prediction League & Win Streaks"]
        Tab4["⏰ Show Companion, Category Search & Alarms"]
        ControlCenter["⚙️ Control Center & Data Preferences Dialog"]
    end

    subgraph Security ["Phase 4: Anti-Bot Verification Layer"]
        SecMgr["VotingSecurityManager"]
        BioAuth["Biometric / Fingerprint / FaceID Challenge"]
        OtpAuth["6-Digit Cryptographic OTP Challenge"]
    end

    subgraph DomainData ["Domain & State (shared/commonMain)"]
        Contestants["Contestant Model, Votes & Fan Reaction Engine"]
        Predictions["FanPrediction & Season Points Model"]
        Notes["Show Notes & Category Search Engine"]
        Quota["Daily 10-Vote Quota Limiter"]
    end

    subgraph PersistenceAndSync ["Phase 2: Data Persistence & Sync Engine"]
        Repo["VotingRepository (Data Persistence & Reset Engine)"]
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
    Scaffold --> ControlCenter

    Tab1 --> SecMgr
    SecMgr --> BioAuth
    SecMgr --> OtpAuth

    Tab1 --> Contestants
    Tab1 --> Quota
    Tab2 --> Contestants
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

## 🌟 Complete Feature Breakdown & New Shipments

### 🗳️ Phase 1: Core Voting Hub, Search & Fan Reaction Engine
- **Live Voting Hub**: Cast votes for nominated housemates with instant progress recalculation (`(votes / total) * 100`).
- **🔥 Live Fan Hype & Emoji Reactions**: Interactive reaction buttons on every contestant card:
  - 🔥 **Hype Counter**
  - 💖 **Love & Support Counter**
  - 👑 **Crown / Winner Counter**
  All reaction counts update instantly and persist to local storage.
- **🔍 Dynamic Search & Multi-Sort Engine**:
  - Filter housemates instantly with a real-time search field (by name, alias, or profession).
  - Sort housemates with quick filter chips: **Votes 📈** (descending), **Name 🔤** (alphabetical), **Risk ⚠️** (nomination risk), and **Hype 🔥** (most cheered).
- **Quota Limiting**: Built-in 10 votes/day limit with remaining quota indicators and anti-mistake lockout on immune/safe contestants.

### 💾 Phase 2: Offline Local Persistence & Real-Time WebSocket Sync
- **Unified `LocalStorage`**: Low-overhead persistent key-value storage engine implemented natively on all four targets:
  - **Android**: `SharedPreferences` in private mode (`MODE_PRIVATE`).
  - **Desktop (JVM)**: `java.util.prefs.Preferences` saved to system user root nodes.
  - **iOS**: Apple `NSUserDefaults.standardUserDefaults`.
  - **Web (Wasm & JS)**: Browser `window.localStorage` accessed via `@JsFun` interop.
- **Real-Time WebSocket Synchronization**: `RealtimeSyncEngine` emulates live bidirectional updates (`wss://live.bigboss-voting.internal`):
  - Ingests incoming vote packets (+2 to +15 votes).
  - Connection status toggle (*Live WebSocket 🟢*, *Connecting 🟡*, *Disconnected ⚪*).
  - Live rolling audit transaction log feed.

### 📱 Phase 3: Adaptive Multi-Pane Layouts & Dynamic Multi-Theme Engine
- **🎨 Dynamic Theme Customization**: Switch between 3 custom visual palettes via top app bar button:
  - 👑 **Royalty Gold (Default)**: Dark obsidian background with vibrant amber and gold accents.
  - 🌙 **Midnight Dark**: Deep slate navy with indigo and pink highlights.
  - ☀️ **Studio Light**: Clean white layout with slate gray typography.
- **Responsive Viewport Breakpoints (`BoxWithConstraints`)**:
  - **Compact (< 600dp)**: Standard smartphone mode with bottom `NavigationBar` and thumb-friendly single column scrolling.
  - **Medium (600dp – 839dp)**: Unfolded foldables and small tablets featuring a side `NavigationRail` and 2-column adaptive voting grid (`LazyVerticalGrid`).
  - **Expanded (>= 840dp)**: Large tablets (landscape) and desktop windows with a leading `NavigationRail` and a **Two-Column Master-Detail Layout**:
    - **Master Column (Left ~58%)**: Search, sort, voting cards, and filter chips.
    - **Detail Column (Right ~42%)**: Selected contestant strategy bio, fan reaction buttons, contribution breakdown, and live WebSocket audit feed.

### 🛡️ Phase 4: Biometric & OTP Anti-Bot Security & Control Center
- **Anti-Bot Verification Engine**: `VotingSecurityManager` prevents automated voting scripts:
  - **Biometric Authorization Challenge**: Native fingerprint, FaceID, or screen lock verification modal before casting votes.
  - **6-Digit Cryptographic OTP Challenge**: High-security fallback challenge modal requiring verification code input.
  - **⚙️ Settings & Control Center Hub**: Dialog allowing users to toggle strict anti-bot verification, reset daily vote quotas, or trigger a full application data reset to baseline state.

### 🏆 Phase 5: Fan Prediction League & Eviction What-If Simulator
- **🧪 Eviction What-If Simulator**: Interactive slider in Poll Analytics allowing fans to simulate adding +0 to +10,000 votes to any nominated housemate and instantly previewing how standings and eviction danger zones shift.
- **📋 Export Standing Summary**: One-tap button to copy current vote standings and simulation summaries.
- **Weekly Fan Prediction Questions**: Answer category-tagged questions (*Secret Task*, *Captaincy Arena*, *Weekend Twist*) to earn season points (+40 to +75 pts).
- **🔥 Prediction Win Streaks & Progress Bar**: Track active prediction streaks and completion progress.
- **Season 18 Fan Leaderboard**: Dynamic ranking table featuring top superfan analysts, badges, and win streak indicators.

---

## 📐 Responsive Layouts & Breakpoints

| Device Category | Width | Navigation Mode | Content Layout |
|---|---|---|---|
| **Compact (Phones)** | `< 600dp` | Bottom `NavigationBar` | Single-column `LazyColumn` |
| **Medium (Foldables)** | `600dp` – `839dp` | Leading `NavigationRail` | 2-column `LazyVerticalGrid` |
| **Expanded (Tablets / PC)** | `>= 840dp` | Leading `NavigationRail` + TopBar | Two-Column Master-Detail Pane |

---

## 🔌 Supported Platforms & Hardware Abstractions

```
shared/
├── src/commonMain/kotlin/   # Shared Compose UI, Repository, State, Models, Themes
├── src/androidMain/kotlin/  # Android Notifier, LocalStorage, Biometrics
├── src/jvmMain/kotlin/      # Desktop Notifier, LocalStorage, Biometrics
├── src/iosMain/kotlin/      # iOS Notifier, LocalStorage, Biometrics
├── src/jsMain/kotlin/       # JS Browser Notifier, LocalStorage, Biometrics
└── src/wasmJsMain/kotlin/   # Wasm Browser Notifier, LocalStorage, Biometrics
```

---

## 📖 User Manual & Step-by-Step Operations

### 1. Voting for a Housemate & Sending Fan Cheers
1. Navigate to the **Voting Hub** (`🗳️`).
2. Search housemates using the **Search Bar** or filter with **All**, **Nominated**, or **Safe** chips.
3. Tap **🔥**, **💖**, or **👑** on any contestant card to send immediate live fan cheers.
4. Tap **Vote 🗳️** to cast an official vote.
5. If **Anti-Bot Strict Mode** is enabled:
   - Verify via **Biometrics** (fingerprint/face ID) or tap **Use OTP Code**.
   - Input the 6-digit code and tap **Verify & Vote 🗳️**.

### 2. Simulating Eviction Scenarios & Poll Analytics
1. Tap **Poll Analytics** (`📊`).
2. Review top rankings (🥇, 🥈, 🥉) and the **Eviction Danger Zone** card.
3. In the **Eviction What-If Simulator** card, select a housemate and drag the vote slider (+0 to +10,000 votes) to preview real-time rank shifts.
4. Tap **Export Standing Summary** to copy the current standing report.

### 3. Playing the Fan Prediction League
1. Tap **Fan League** (`🏆`).
2. Review active prediction questions categorized by show events.
3. Tap an option to lock in your answer and earn **+50 Season Points**.
4. Track your **Win Streak 🔥** and rank on the **Season 18 Leaderboard**.

### 4. Customizing Theme & Control Center
1. Tap **👑 / 🌙 / ☀️** in the Top App Bar to cycle between **Royalty Gold**, **Midnight Dark**, and **Studio Light** themes.
2. Tap **⚙️** in the Top App Bar to open **Control Center**:
   - Toggle Anti-Bot Strict Mode.
   - Reset daily vote quota (10 votes).
   - Perform a full data reset.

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
# Android host unit tests (8 passing unit tests)
./gradlew :shared:testAndroidHostTest

# Desktop JVM unit tests (8 passing unit tests)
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
git commit -m "feat: ship fan reaction hype engine, multi-theme switcher, eviction what-if simulator, and updated README"

# 3. Ensure branch is main
git branch -M main

# 4. Push to remote origin
git push origin main
```
