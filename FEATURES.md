# BigBoss Voting System & Show Companion — Feature Specification

This document provides a detailed, feature-by-feature specification of the **BigBoss Live Voting System and Show Companion Application**, engineered using **Compose Multiplatform (CMP)** for Android, Desktop (JVM), Web (Wasm/JS), and iOS.

---

## Table of Contents
1. [Core Philosophy & Architecture](#1-core-philosophy--architecture)
2. [Feature 1: Interactive Voting Engine](#2-feature-1-interactive-voting-engine)
3. [Feature 2: Live Poll Analytics & Eviction Forecaster](#3-feature-2-live-poll-analytics--eviction-forecaster)
4. [Feature 3: Cross-Platform Notification & Alarm System](#4-feature-3-cross-platform-notification--alarm-system)
5. [Feature 4: Show Companion & Episode Notes Manager](#5-feature-4-show-companion--episode-notes-manager)
6. [Feature 5: Offline Local Persistence (Phase 2)](#6-feature-5-offline-local-persistence-phase-2)
7. [Feature 6: Real-Time WebSocket Synchronization (Phase 2)](#7-feature-6-real-time-websocket-synchronization-phase-2)
8. [Feature 7: Adaptive Multi-Pane Layouts for Foldables & Tablets (Phase 3)](#8-feature-7-adaptive-multi-pane-layouts-for-foldables--tablets-phase-3)
9. [Feature 8: Adaptive Multiplatform UI & Theming](#9-feature-8-adaptive-multiplatform-ui--theming)
10. [Upcoming Roadmap & Additional Planned Features](#10-upcoming-roadmap--additional-planned-features)

---

## 1. Core Philosophy & Architecture

The application is built around single-codebase UI rendering and unified domain logic with platform-native hardware hooks.

```mermaid
flowchart TD
    User([App User / Viewer]) --> ResponsiveLayout[BoxWithConstraints Viewport Selector]

    subgraph Breakpoints ["Screen Breakpoints"]
        ResponsiveLayout -->|Compact < 600dp| CompactLayout[Bottom Navigation + Single Column]
        ResponsiveLayout -->|Medium 600dp - 839dp| MediumLayout[Navigation Rail + 2-Column Grid]
        ResponsiveLayout -->|Expanded >= 840dp| ExpandedLayout[Navigation Rail + Two-Column Master-Detail Pane]
    end

    subgraph FeatureLayers ["Feature Modules (commonMain)"]
        CompactLayout & MediumLayout & ExpandedLayout --> F1[Interactive Voting Hub]
        CompactLayout & MediumLayout & ExpandedLayout --> F2[Live Poll Analytics & Eviction Forecaster]
        CompactLayout & MediumLayout & ExpandedLayout --> F3[Show Companion & Alarm Manager]
    end

    subgraph DataAndSync ["Phase 2: Offline Persistence & Realtime Engine"]
        F1 & F2 & F3 <--> Repo[VotingRepository]
        Repo <--> Storage[LocalStorage Bridge]
        Repo <--> Sync[RealtimeSyncEngine]
    end

    subgraph HardwareBridge ["Platform Abstraction (expect/actual)"]
        F1 -.->|Cheer / Vote Alert| Notifier[Notifier Interface]
        F2 -.->|Eviction Countdown| Notifier
        F3 -.->|Scheduled Timer| Notifier
        Storage -.-> LocalStorageActual[LocalStorage Actuals]
    end

    subgraph NativeTargets ["Native System Execution"]
        Notifier --> AndroidSys[Android AlarmManager & NotificationChannel]
        Notifier --> DesktopSys[JVM ScheduledThreadPool & SystemTray]
        Notifier --> IOSSys[iOS UNUserNotificationCenter]
        Notifier --> WebSys[Web Notification API & Timers]

        LocalStorageActual --> SharedPreferences[Android SharedPreferences]
        LocalStorageActual --> JavaPrefs[Desktop Java Preferences]
        LocalStorageActual --> NSUserDefaults[iOS NSUserDefaults]
        LocalStorageActual --> WebStorage[Browser localStorage API]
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
  - Quotas are persisted to disk and survive application restarts.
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

## 6. Feature 5: Offline Local Persistence (Phase 2)

A robust offline-first persistence engine anchored by the `LocalStorage` interface and orchestrated through `VotingRepository`:

```kotlin
interface LocalStorage {
    fun getString(key: String, defaultValue: String = ""): String
    fun setString(key: String, value: String)
    fun getInt(key: String, defaultValue: Int = 0): Int
    fun setInt(key: String, value: Int)
    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean
    fun setBoolean(key: String, value: Boolean)
    fun remove(key: String)
    fun clear()
}
```

### Native Storage Bindings
- **Android**: `Context.getSharedPreferences("bigboss_voting_prefs", MODE_PRIVATE)` ensures fast asynchronous commit of votes and notes.
- **Desktop (JVM)**: `java.util.prefs.Preferences.userRoot()` safely saves configuration and state across Windows Registry, macOS user defaults, or Linux configuration directories.
- **iOS**: `NSUserDefaults.standardUserDefaults` provides persistent standard storage.
- **Web (Wasm & JS)**: Interoperates directly with `window.localStorage` through `@JsFun` bindings.

---

## 7. Feature 6: Real-Time WebSocket Synchronization (Phase 2)

Managed by `RealtimeSyncEngine`:
- **WebSocket Channel Simulation & Connection Management**:
  - Supports live streaming simulation (`wss://live.bigboss-voting.internal`).
  - Allows manual connection toggling (*Connected*, *Connecting*, *Disconnected*) directly from the TopAppBar or NavigationRail.
- **Automated Heartbeat & Public Delta Ingestion**:
  - Periodically processes incoming vote packets (+2 to +15 votes) across nominated contestants.
  - Re-calculates leaderboard percentages and updates the UI without page reload or stutter.
- **Audit Logging Stream**:
  - Records real-time timestamped event logs (e.g., `Incoming vote packet: +12 votes for Aryan Sharma`).
  - Rendered dynamically in the right-hand inspection pane on tablets and desktops.
- **Manual Full Resync**:
  - One-tap sync trigger in the top app bar for reconciling local vote tallies with cloud records.

---

## 8. Feature 7: Adaptive Multi-Pane Layouts for Foldables & Tablets (Phase 3)

The UI dynamically adapts to any device viewport using `BoxWithConstraints`:

### Screen Breakpoints & Behavior
1. **Compact (< 600dp) — Smartphones & Folded Foldables**:
   - Ergonomic bottom `NavigationBar` with icons and titles.
   - Vertically scrolling `LazyColumn` for thumb-friendly navigation.
2. **Medium (600dp – 839dp) — Foldables Unfolded & Small Tablets**:
   - Replaces bottom bar with a leading `NavigationRail` to maximize vertical reading area.
   - Displays contestant items in a 2-column adaptive grid (`LazyVerticalGrid`).
3. **Expanded (>= 840dp) — Tablets (Landscape), Desktops & Large Displays**:
   - Persistent `NavigationRail` with real-time WebSocket connection state toggles.
   - **Two-Column Master-Detail Layout**:
     - **Master Column (Left, ~58% width)**: Scrollable list of contestant cards with voting buttons, filters, and quota summaries. Clicking any contestant sets the active inspection target.
     - **Detail Column (Right, ~42% width)**:
       - **Contestant Inspection Pane**: High-resolution avatar, detailed house strategy bio, user contribution counters, and personal voting controls.
       - **Live WebSocket Audit Feed**: Rolling feed of incoming server delta packets and synchronization statuses.

---

## 9. Feature 8: Adaptive Multiplatform UI & Theming

Designed in accordance with **Material 3 (M3)** specifications, tailored with a vibrant reality TV visual identity.

- **Signature Palette**:
  - **Primary**: Deep Regal Purple (`#673AB7`) symbolizing prime-time television.
  - **Secondary**: Electric Magenta (`#E91E63`) for alerts, chips, and voting buttons.
  - **Tertiary & Accents**: Vibrant Gold (`#FFB300`) for top contestant awards and rankings.
  - **Danger**: Bold Crimson (`#D32F2F`) for nomination badges and the eviction danger zone.

---

## 10. Upcoming Roadmap & Additional Planned Features

```mermaid
gantt
    title Feature Implementation & Release Roadmap
    dateFormat  YYYY-MM-DD
    section Phase 1 (Completed)
    Core Voting Hub & Daily Quota             :done, p1, 2026-11-01, 2026-11-29
    Live Analytics & Danger Zone              :done, p2, 2026-11-10, 2026-11-29
    Cross-Platform Alarm Engine               :done, p3, 2026-11-15, 2026-11-29
    Show Companion & Search                   :done, p4, 2026-11-20, 2026-11-29
    section Phase 2 (Completed)
    LocalStorage Native Offline Persistence   :done, p5, 2026-11-29, 2026-11-29
    Realtime WebSocket Sync Engine            :done, p6, 2026-11-29, 2026-11-29
    section Phase 3 (Completed)
    Adaptive Multi-Pane (Foldable/Tablet/PC)  :done, p7, 2026-11-29, 2026-11-29
    section Phase 4 (Planned)
    Verified OTP / Biometric Vote Security    :p8, 2026-12-15, 2027-01-15
    Interactive Fan Predictions & Badges      :p9, 2027-01-20, 2027-02-28
```

- [x] **Phase 1**: Core Voting Hub, Live Analytics, Eviction Forecaster, Cross-Platform Alarm Engine.
- [x] **Phase 2**: Offline Local Persistence (`LocalStorage` across all 4 targets) and Real-time WebSocket syncing engine.
- [x] **Phase 3**: Adaptive Multi-Pane Layouts for Foldables, Tablets, and Desktops (`BoxWithConstraints`, `NavigationRail`, Two-Column Master-Detail).
- [ ] **Phase 4**: Biometric & OTP Verified Anti-Bot Voting.
- [ ] **Phase 5**: Interactive Fan Prediction League & Season Leaderboards.
