# 👁️ BigBoss Live Voting System & Show Companion

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-2.4.21-purple.svg?logo=kotlin)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.12.2-blue.svg?logo=jetpackcompose)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![Android SDK](https://img.shields.io/badge/Android_SDK-37-green.svg?logo=android)](https://developer.android.com)
[![Gradle](https://img.shields.io/badge/Gradle-9.1.1-02303A.svg?logo=gradle)](https://gradle.org)
[![Platforms](https://img.shields.io/badge/Platforms-Android%20%7C%20iOS%20%7C%20Desktop%20%7C%20Web-orange.svg)](#-supported-platforms)

A cross-platform **Compose Multiplatform (CMP)** fan-engagement application for a reality television show. The project targets **Android**, **iOS**, **Desktop (JVM)**, and **Web (WebAssembly and JavaScript)** from a shared codebase.

The application brings together contestant voting, poll analytics, show reminders, anti-bot verification, real-time synchronization, and a fan prediction league.

> **Project status:** The feature descriptions and commands below reflect the project documentation. Confirm that the corresponding modules, Gradle tasks, platform implementations, and backend services exist in your checkout before relying on them.

## 📑 Table of Contents

1. [Features and Implementation Phases](#-features-and-implementation-phases)
2. [Architecture and System Flow](#-architecture-and-system-flow)
3. [Responsive Layouts and Breakpoints](#-responsive-layouts-and-breakpoints)
4. [Supported Platforms](#-supported-platforms)
5. [User Guide](#-user-guide)
6. [Prerequisites](#-prerequisites)
7. [Build and Run](#-build-and-run)
8. [Run Tests](#-run-tests)
9. [Git and GitHub Workflow](#-git-and-github-workflow)

---

## 🌟 Features and Implementation Phases

### Phase 1: Voting Hub, Poll Analytics, and Alarms

- **Voting hub:** Vote for nominated contestants and view updated vote totals and percentages.
- **Daily vote limit:** Enforce a limit of 10 votes per day and display the remaining quota.
- **Contestant protection:** Prevent votes from being cast for contestants marked as safe or immune.
- **Poll analytics:** Display contestant rankings with gold, silver, and bronze indicators.
- **Eviction danger zone:** Highlight the two lowest-ranked nominated contestants.
- **Show alarms:** Provide timer presets (10 seconds, 30 seconds, 1 minute, 5 minutes, 15 minutes, and 1 hour) using platform-specific notification or scheduling APIs.

### Phase 2: Local Persistence and Real-Time Synchronization

- **Shared storage abstraction:** Provide a common key-value storage interface with platform-specific implementations:
  - **Android:** `SharedPreferences`.
  - **Desktop (JVM):** `java.util.prefs.Preferences`.
  - **iOS:** `NSUserDefaults`.
  - **Web:** Browser `localStorage`, accessed through JavaScript or WebAssembly interop as appropriate.
- **Real-time synchronization:** Use `RealtimeSyncEngine` to manage WebSocket communication.
- **Connection status:** Display connected, connecting, and disconnected states.
- **Activity log:** Show synchronization events and provide a manual sync action.

The documented WebSocket endpoint, `wss://live.bigboss-voting.internal`, appears to be an example or private endpoint. Replace it with a reachable service endpoint before using live synchronization.

### Phase 3: Adaptive Layouts for Foldables, Tablets, and Desktop

The interface adapts to the available window width:

- **Compact (< 600 dp):** Single-column content with a bottom navigation bar.
- **Medium (600–839 dp):** Navigation rail and a two-column voting grid.
- **Expanded (≥ 840 dp):** Navigation rail and a two-pane master-detail layout:
  - **Master pane:** Voting cards, quick actions, and filters.
  - **Detail pane:** Selected contestant information, contribution details, and synchronization activity.

Save important UI state so that selections and drafts can survive supported configuration changes.

### Phase 4: Biometric and OTP Verification

- **Biometric verification:** Request platform-supported authentication, such as fingerprint or face authentication, before voting.
- **OTP fallback:** Provide a six-digit verification challenge when biometric authentication is unavailable or not selected.
- **Strict mode:** Allow verification requirements to be enabled or disabled for development and testing.

> A client-side biometric prompt or locally generated OTP is not, by itself, a secure anti-bot system. Production voting should validate authorization and vote limits on a trusted server. OTP generation and verification should also be handled securely.

### Phase 5: Fan Prediction League and Leaderboard

- **Prediction questions:** Let users predict outcomes such as captaincy challenges and evictions.
- **Points:** Award points for correct predictions according to the configured scoring rules.
- **Persistence:** Save user selections and scores through the repository layer.
- **Leaderboard:** Display rankings, fan badges, and prediction accuracy.

---

## 🏗️ Architecture and System Flow

The following diagram illustrates the documented high-level architecture.

```mermaid
flowchart TD
    subgraph UI["Compose Multiplatform UI — commonMain"]
        Scaffold["Responsive Scaffold and Adaptive Navigation"]
        Voting["Voting Hub"]
        Analytics["Poll Analytics and Eviction Danger Zone"]
        League["Fan Prediction League and Leaderboard"]
        Companion["Show Companion, Notes, and Alarms"]
    end

    subgraph Security["Voting Verification"]
        SecurityManager["VotingSecurityManager"]
        Biometrics["Biometric Authentication"]
        OTP["Six-Digit OTP Challenge"]
    end

    subgraph Domain["Shared Domain and State"]
        Contestants["Contestant Model and Vote Allocation"]
        Predictions["FanPrediction and Season Points"]
        Notes["Show Notes and Search"]
        Quota["Daily Vote Quota"]
    end

    subgraph Data["Persistence and Synchronization"]
        Repository["VotingRepository"]
        Storage["LocalStorage Abstraction"]
        Sync["RealtimeSyncEngine — WebSocket Client"]
    end

    subgraph Platform["Platform Abstractions"]
        Notifier["Notifier"]
        Authenticator["BiometricAuthenticator"]
        LocalStore["LocalStorage"]
    end

    subgraph Targets["Platform Implementations"]
        Android["Android"]
        Desktop["Desktop JVM"]
        IOS["iOS"]
        Web["Web — Wasm and JS"]
    end

    Scaffold --> Voting
    Scaffold --> Analytics
    Scaffold --> League
    Scaffold --> Companion

    Voting --> SecurityManager
    SecurityManager --> Biometrics
    SecurityManager --> OTP

    Voting --> Contestants
    Voting --> Quota
    League --> Predictions
    Companion --> Notes

    Contestants <--> Repository
    Predictions <--> Repository
    Notes <--> Repository
    Quota <--> Repository

    Repository <--> Storage
    Repository <--> Sync

    Notifier -.-> Android
    Notifier -.-> Desktop
    Notifier -.-> IOS
    Notifier -.-> Web

    Authenticator -.-> Android
    Authenticator -.-> Desktop
    Authenticator -.-> IOS
    Authenticator -.-> Web

    LocalStore -.-> Android
    LocalStore -.-> Desktop
    LocalStore -.-> IOS
    LocalStore -.-> Web
```

---

## 📐 Responsive Layouts and Breakpoints

| Window size | Width | Navigation | Content |
|---|---:|---|---|
| Compact | `< 600 dp` | Bottom navigation bar | Single-column list |
| Medium | `600–839 dp` | Navigation rail | Two-column grid |
| Expanded | `≥ 840 dp` | Navigation rail | Two-pane master-detail layout |

These are the breakpoints described by the project. Adjust them if the implementation uses different window-size classes or design requirements.

---

## 🔌 Supported Platforms

The documented source-set layout is:

```text
shared/
└── src/
    ├── commonMain/kotlin/   # Shared UI, domain logic, repositories, and declarations
    ├── androidMain/kotlin/  # Android implementations
    ├── jvmMain/kotlin/      # Desktop JVM implementations
    ├── iosMain/kotlin/      # iOS implementations
    ├── jsMain/kotlin/       # JavaScript browser implementations
    └── wasmJsMain/kotlin/   # WebAssembly browser implementations
```

Platform-specific capabilities may include notifications, local storage, and biometric authentication. Availability depends on the target platform, browser support, permissions, and the actual implementation.

---

## 📖 User Guide

### 1. Vote for a Nominated Contestant

1. Open the **Voting Hub**.
2. Use the filters to view **All**, **Nominated**, or **Safe** contestants.
3. Select **Vote** on an eligible nominated contestant.
4. If strict verification is enabled, complete the requested biometric or OTP challenge.
5. Confirm the vote and check the updated daily quota and contribution information.

### 2. View Poll Analytics

1. Open **Poll Analytics**.
2. Review the contestant rankings.
3. Check the **Eviction Danger Zone** for the lowest-ranked nominated contestants.
4. Use an available alarm action to set a reminder, if that feature is enabled.

### 3. Use the Fan Prediction League

1. Open **Fan League**.
2. Review the available prediction questions.
3. Select an answer for each question.
4. Submit or lock in your prediction, according to the app's interface.
5. Review your score and leaderboard position.

### 4. Set Show Reminders and Alarms

1. Open **Show Alarms**.
2. Add a note or choose an available reminder preset.
3. Select a timer duration.
4. Save the reminder and grant notification permissions if prompted.

> Button names and screen labels may differ depending on the current UI implementation.

---

## 🧰 Prerequisites

Install and configure the tools required by the targets you want to build:

- **JDK:** Use the version required by the project's Gradle and Kotlin configuration (the original project notes JDK 17 or 21).
- **Android Studio:** Install a version compatible with the project's Android Gradle Plugin and Kotlin versions.
- **Android SDK:** Install the compile SDK version configured in the project.
- **Xcode:** Required for building and running iOS targets; use a version compatible with the project's Kotlin and Compose Multiplatform toolchain.
- **Gradle:** Prefer the repository's Gradle Wrapper (`./gradlew`) rather than a separately installed Gradle version.

The versions shown in the badges are project metadata; verify them against the version catalog and Gradle build files before upgrading or changing your local environment.

---

## 🚀 Build and Run

Run commands from the repository root. The commands below are the task names documented for this project; available tasks can vary with the Gradle configuration and enabled targets.

### Android

```bash
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:installDebug
```

### Desktop (JVM)

```bash
./gradlew :desktopApp:run
```

If the project applies the Compose Hot Reload plugin and defines the task:

```bash
./gradlew :desktopApp:hotRun --auto
```

### WebAssembly and JavaScript

```bash
./gradlew :webApp:wasmJsBrowserDevelopmentRun
./gradlew :webApp:jsBrowserDevelopmentRun
```

### iOS

Build the iOS simulator framework:

```bash
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
```

Then open the iOS project or workspace in Xcode, if one is included in the repository.

### Discover available Gradle tasks

If a command fails because a task is not found, list the tasks configured in the checkout:

```bash
./gradlew tasks
./gradlew projects
```

---

## 🧪 Run Tests

Run the test tasks supported by your Gradle configuration:

```bash
# Android host tests
./gradlew :shared:testAndroidHostTest

# Desktop JVM tests
./gradlew :shared:jvmTest

# WebAssembly tests
./gradlew :shared:wasmJsTest

# JavaScript tests
./gradlew :shared:jsTest

# iOS simulator tests — macOS with Xcode required
./gradlew :shared:iosSimulatorArm64Test
```

A task may not be available if its target or test source set is not configured. Use `./gradlew tasks` to confirm the exact task names.

---

## 📤 Git and GitHub Workflow

The following commands stage, commit, and push your changes to the `main` branch. Make sure the configured remote points to the correct repository before pushing.

```bash
# Review the changes
git status
git diff

# Stage the intended changes
git add .

# Commit the changes
git commit -m "feat: add voting, verification, predictions, and adaptive UI"

# Rename the current branch to main, if required
git branch -M main

# Push to the remote repository
git push -u origin main
```

If your repository uses a different branch name, replace `main` with that branch. Avoid `git add .` if the working tree contains files that should not be committed; stage specific paths instead.

---

## 📄 License

Add the license used by this project here. If the repository does not yet have a license, do not imply that the project is open source under a particular license.
