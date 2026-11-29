# BigBoss Voting System & Show Companion — Feature Specification

This document provides a detailed, feature-by-feature specification of the **BigBoss Live Voting System and Show Companion Application**, engineered using **Compose Multiplatform (CMP)** for Android, Desktop (JVM), Web (Wasm/JS), and iOS.

---

## Table of Contents
1. [Core Philosophy & Architecture](#1-core-philosophy--architecture)
2. [Feature 1: Interactive Voting Engine](#2-feature-1-interactive-voting-engine)
3. [Feature 2: Live Poll Analytics & Eviction Forecaster](#3-feature-2-live-poll-analytics--eviction-forecaster)
4. [Feature 3: Cross-Platform Notification & Alarm System](#4-feature-3-cross-platform-notification--alarm-system)
5. [Feature 4: Show Companion & Episode Notes Manager](#5-feature-4-show-companion--episode-notes-manager)
6. [Feature 5: Adaptive Multiplatform UI & Theming](#6-feature-5-adaptive-multiplatform-ui--theming)
7. [Upcoming Roadmap & Additional Planned Features](#7-upcoming-roadmap--additional-planned-features)

---

## 1. Core Philosophy & Architecture

The application is built around single-codebase UI rendering and unified domain logic with platform-native hardware hooks.

```mermaid
flowchart TD
    User([App User / Viewer]) --> Nav[Scaffold & Material 3 Navigation]

    subgraph FeatureLayers ["Feature Modules (commonMain)"]
        Nav -->|Tab 1| F1[Interactive Voting Hub]
        Nav -->|Tab 2| F2[Live Poll Analytics & Eviction Forecaster]
        Nav -->|Tab 3| F3[Show Companion & Alarm Manager]
    end

    subgraph LogicLayer ["Business Logic & State"]
        F1 --> VoteState[Vote Quota & Validation Logic]
        F2 --> AnalyticsEngine[Percentage Calculation & Danger Zone Engine]
        F3 --> TaskEngine[Search, Filter & Note Lifecycle]
    end

    subgraph HardwareBridge ["Platform Abstraction (expect/actual)"]
        F1 -.->|Cheer / Vote Alert| Notifier[Notifier Interface]
        F2 -.->|Eviction Countdown| Notifier
        F3 -.->|Scheduled Timer| Notifier
    end

    subgraph NativeTargets ["Native System Execution"]
        Notifier --> AndroidSys[Android AlarmManager & NotificationChannel]
        Notifier --> DesktopSys[JVM ScheduledThreadPool & SystemTray]
        Notifier --> IOSSys[iOS UNUserNotificationCenter]
        Notifier --> WebSys[Web Notification API & Timers]
    end
```

---

## 2. Feature 1: Interactive Voting Engine

The voting engine is designed to mirror official reality TV voting mechanisms with fair-use limits and immediate user feedback.

### Key Capabilities
- **Daily Voting Quota**:
  - Each viewer is allocated **10 votes per day**.
  - Remaining votes update reactively across the UI upon every cast.
  - Quota exhaustion disables the voting trigger and alerts the user when lines refresh.
- **Contestant Status Indicators**:
  - **Nominated**: Actively eligible for elimination votes. Styled with high-contrast alert badges.
  - **Safe / Captain**: Immune contestants have their voting triggers securely locked with positive reassurance badges (`SAFE / CAPTAIN`).
- **Real-Time Visual Vote Progress**:
  - Each contestant card computes `(contestantVotes / totalVotes) * 100` reactively.
  - Linear smooth progress bars convey immediate visual status of public backing.
- **Fan Cheer Trigger**:
  - Viewers can send instant cheers (`Cheer 🦁`) to express support without consuming official eviction votes.
- **Voting Deadline Alarms**:
  - Quick action to schedule a 30-second test alarm or customized timer to remind the viewer before voting lines close on Saturday night.

---

## 3. Feature 2: Live Poll Analytics & Eviction Forecaster

The analytics module provides deep visibility into public sentiment, voting trends, and house dynamics.

### Key Capabilities
- **Aggregated Vote Count**: Displays cumulative public votes across all participants.
- **Automated Medal Rankings**:
  - 🥇 **Gold Medal**: 1st Place (Highest public vote share).
  - 🥈 **Silver Medal**: 2nd Place.
  - 🥉 **Bronze Medal**: 3rd Place.
  - `#N`: Numerical placement for subsequent contestants.
- **Eviction Danger Zone Heuristic**:
  - Automatically filters the contestants for those who are nominated and determines the **bottom 2** individuals with the lowest vote counts.
  - Renders a prominent high-priority warning card identifying contestants in immediate danger of eviction.
- **Pre-Configured Eviction Countdown Alarms**:
  - **15-Second Test Eviction Alarm**: Instantly schedules an alert simulating the eviction announcement by the host.
  - **1-Minute Showdown Alert**: Prepares viewers before the elimination envelope is opened.

---

## 4. Feature 3: Cross-Platform Notification & Alarm System

A unified `expect/actual` pattern gives Compose Multiplatform direct access to native operating system alarm clocks and notifications.

### Hardware Bridge Implementation
```kotlin
interface Notifier {
    fun sendNotification(title: String, message: String)
    fun scheduleAlarm(id: String, title: String, message: String, delaySeconds: Int)
    fun cancelAlarm(id: String)
    fun requestPermission()
}
```

### Platform Implementations
1. **Android (`androidMain`)**:
   - Utilizes `AlarmManager.setExactAndAllowWhileIdle` for exact wakeups even in Doze mode.
   - Triggers `TaskAlarmReceiver` (`BroadcastReceiver`) to display persistent heads-up notifications via `NotificationChannel` with high importance.
   - Enforces Android 13+ `POST_NOTIFICATIONS` runtime permissions.
2. **Desktop JVM (`jvmMain`)**:
   - Manages background timers using a thread-safe `ScheduledExecutorService` (`Executors.newScheduledThreadPool(2)`).
   - Surfaces native desktop system notifications via Java AWT `SystemTray` and `TrayIcon`, with audio fallback using `Toolkit.getDefaultToolkit().beep()`.
3. **iOS (`iosMain`)**:
   - Uses Apple's `UserNotifications` framework (`UNUserNotificationCenter`).
   - Dispatches `UNTimeIntervalNotificationTrigger` with custom authorization for alert and audio (`UNAuthorizationOptionAlert | UNAuthorizationOptionSound`).
4. **Web Browser (`jsMain` & `wasmJsMain`)**:
   - Interoperates with the modern browser `Notification` API via Kotlin/Wasm `@JsFun` bindings.
   - Manages asynchronous timers using browser window event loops with clear/cancel registry.

---

## 5. Feature 4: Show Companion & Episode Notes Manager

Enables superfans, bloggers, and reviewers to document weekly episode events, task reviews, and predictions.

### Key Capabilities
- **Universal Search**:
  - Live query parsing that searches across note titles, descriptions, and category tags simultaneously.
- **Status & Type Filtering**:
  - **All**: Displays all saved notes.
  - **Active**: Unresolved tasks and reminders.
  - **Alarms**: Shows only notes that have an active hardware alarm scheduled.
  - **Completed**: Archived or checked-off tasks with strike-through typography.
- **Category Taxonomy**:
  - `Show Note`: General episode observations and quotes.
  - `Eviction Alert`: Elimination watch and voting countdowns.
  - `Nomination Watch`: Alliances, betrayal tracking, and secret task analyses.
  - `General`: Everyday app notes and personal reminders.
- **One-Tap Presets**:
  - Quick-creation chips for recurring events, e.g., *"Weekend Ka Vaar Tonight"* and *"Daily 9 PM Episode"*.
- **Note Lifecycle Management**:
  - Complete Add, Edit, Delete, Toggle Completion, and Instant "Notify Now" testing.

---

## 6. Feature 5: Adaptive Multiplatform UI & Theming

Designed in accordance with **Material 3 (M3)** specifications, tailored with a vibrant reality TV visual identity.

- **Signature Palette**:
  - **Primary**: Deep Regal Purple (`#673AB7`) symbolizing prime-time television.
  - **Secondary**: Electric Magenta (`#E91E63`) for alerts, chips, and voting buttons.
  - **Tertiary & Accents**: Vibrant Gold (`#FFB300`) for top contestant awards and rankings.
  - **Danger**: Bold Crimson (`#D32F2F`) for nomination badges and the eviction danger zone.
- **Cross-Form Adaptability**:
  - Mobile bottom navigation bar for touch-friendly ergonomics.
  - Scrollable rows and responsive cards that scale gracefully to desktop windows and widescreen web viewports.

---

## 7. Upcoming Roadmap & Additional Planned Features

The following additional features are scoped for subsequent minor releases:

```mermaid
gantt
    title Feature Implementation & Release Roadmap
    dateFormat  YYYY-MM-DD
    section Phase 1 (Completed)
    Core Voting Hub & Daily Quota             :done, p1, 2026-11-01, 2026-11-29
    Live Analytics & Danger Zone              :done, p2, 2026-11-10, 2026-11-29
    Cross-Platform Alarm Engine               :done, p3, 2026-11-15, 2026-11-29
    Show Companion & Search                   :done, p4, 2026-11-20, 2026-11-29
    section Phase 2 (Planned)
    DataStore / SQLDelight Local Persistence  :active, p5, 2026-12-01, 2026-12-20
    Realtime Ktor / WebSocket Backend Sync    :p6, 2026-12-15, 2027-01-10
    Adaptive Dual-Pane Layouts (Foldables/PC) :p7, 2027-01-05, 2027-01-25
    section Phase 3 (Planned)
    Verified OTP / Biometric Vote Security    :p8, 2027-02-01, 2027-02-28
    Interactive Fan Predictions & Badges      :p9, 2027-03-01, 2027-03-31
```

### Detailed Breakdown of Additional Planned Features

#### 1. Local Offline Persistence (Phase 2)
- Integration of **Room KMP** or **DataStore Preferences** across all 4 targets.
- Retains user vote counts, historical notes, and customized alarm delays between application restarts and system reboots.

#### 2. Live Cloud Synchronization & WebSockets (Phase 2)
- Real-time vote tally updates via a high-throughput **Ktor Client** or **Firebase Firestore** subscription.
- Synchronized push notifications when voting lines open or close.

#### 3. Adaptive Dual-Pane Layouts (Phase 2)
- Master-Detail interface optimized for tablets (e.g. Pixel Tablet, iPad), foldable devices (Galaxy Z Fold, Pixel Fold), and wide Desktop monitors.
- Left pane hosts contestant lists; right pane displays rich bio, fan analytics, and voting history.

#### 4. Verified Voting & Anti-Bot Protection (Phase 3)
- Integration with Android Credential Manager and SMS/Biometric verification to prevent vote manipulation and bot automation.

#### 5. Interactive Fan Prediction League (Phase 3)
- Gamified weekly prediction system where users earn fan badges for accurately forecasting eviction outcomes, captaincy task winners, and wild-card entries.
