<p align="center">
  <img src="./media/banner.png" alt="Pocket Rig — Switch your daily-driver Android phone between Pocket Safe, Desk Rig, and QA Inspector in one tap" width="100%" />
</p>

# Pocket Rig

[![CI Quality & Tests](https://github.com/arrazyfathan/PocketRig/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/arrazyfathan/PocketRig/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/arrazyfathan/PocketRig?label=Release&color=272BFF)](https://github.com/arrazyfathan/PocketRig/releases/latest)
[![Platform](https://img.shields.io/badge/Android-API%2026%E2%80%9337-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203%20Expressive-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](./LICENSE)

**Pocket Rig** (`com.arrazyfathan.pocketrig`) is an Android developer utility built with **Kotlin**, **Jetpack Compose**, **Clean Architecture**, **MVI**, **Haze Blur/Liquid Glass**, and **Jetpack Glance** — designed for **Android engineers who use their personal daily-driver phone as their primary test device**.

When your daily phone doubles as your Android Studio rig, you constantly switch between two conflicting worlds:

- **At your desk**: `Developer Options`, `USB / Wireless ADB`, `Stay Awake While Charging`, touch indicators, slow-motion animations, lifecycle/ANR stress flags, and accessibility/RTL/font-scale QA overlays.
- **In your pocket**: Banking apps, e-wallets, and corporate/payment apps that refuse to open when `Developer Options` or `ADB` is enabled — plus bedside charging where you don't want the screen awake all night.

**Pocket Rig** transitions your phone between **Pocket Safe**, **Desk Rig**, and **QA Inspector** in one tap — from the app, home screen widgets, Quick Settings tiles, or launcher shortcuts.

---

## Table of Contents

- [Mode Matrix](#mode-matrix)
- [Features](#features)
  - [Three-Profile Switcher & Safe Exit](#1-three-profile-switcher--safe-exit)
  - [Workstation, Inspector & Motion Tabs](#2-workstation-inspector--motion-tabs)
  - [Home Screen Widgets, Quick Settings & Shortcuts](#3-home-screen-widgets-quick-settings--shortcuts)
  - [Themes, Surface Effects, App Icons & Design System](#4-themes-surface-effects-app-icons--design-system)
  - [Foldable & Large-Screen Adaptive UI](#5-foldable--large-screen-adaptive-ui)
  - [Background Safeguards](#6-background-safeguards)
  - [In-App GitHub Releases Updater](#7-in-app-github-releases-updater)
- [Permissions & Platform Behavior](#permissions--platform-behavior)
- [Architecture & Tech Stack](#architecture--tech-stack)
- [Versioning & CI/CD Releases](#versioning--cicd-releases)
- [Build, Signing & Installation](#build-signing--installation)
- [Project Structure](#project-structure)
- [License](#license)

---

## Mode Matrix

| System Setting | Pocket Safe | Desk Rig | QA Inspector |
| :--- | :---: | :---: | :---: |
| **Developer Options** | OFF | ON | ON |
| **USB Debugging (ADB)** | OFF | ON *(if Auto-Restore enabled)* | ON *(if Auto-Restore enabled)* |
| **Wireless Debugging** | OFF | Unchanged / Manual | Unchanged / Manual |
| **Stay Awake While Charging** | OFF | ON *(if Auto-Stay-Awake enabled)* | Unchanged |
| **Show Touch Taps** | OFF | OFF | ON |
| **Pointer Coordinates & Force RTL** | OFF | OFF | Manual |
| **Don't Keep Activities & Background ANRs** | OFF | OFF | Manual |
| **Network QA (Offline / Throttler VPN)** | OFF *(restores connectivity)* | Unchanged | Manual *(Offline · 2G · Slow 3G · Flaky · Custom)* |
| **Color Vision Simulator** | OFF | OFF | Manual *(Off / Grayscale / Protan / Deutan / Tritan)* |
| **Bold Text (API 31+) & High-Contrast Text** | OFF | OFF | Manual |
| **Font Scale** | Reset to `1.0x` | Unchanged | Manual (`0.85x–1.5x`) |
| **Animation Speed** | Daily preferred *(e.g. `0.5x`, locked)* | Daily preferred | `2.0x` Slow-Mo |
| **Auto-Revert Timer** | Cleared | Armed *(if configured)* | Armed *(if configured)* |

---

## Features

### 1. Three-Profile Switcher & Safe Exit
- **Gliding Hero Mode Switcher**: Spring-animated, drag-scrubbable 3-mode switcher (`Pocket` | `Desk` | `QA`) with a live pulsing active status dot.
- **Pocket Safe**: Disables `Developer Options`, `USB Debugging`, `Wireless Debugging`, `Stay Awake`, and all QA visual, lifecycle, and accessibility overrides while keeping your preferred daily animation speed (e.g., `0.5x`) locked.
- **Desk Rig**: Turns `Developer Options`, `USB Debugging`, and `Stay Awake While Charging` back on in one tap, and displays your live Wi-Fi IPv4 address for instant `adb connect <ip>:<port>`.
- **QA Inspector**: Enables touch tap indicators (`Show Taps`) and slows system transitions to `2.0x` for recording PR demos, checking Compose motion choreography, and inspecting UI/accessibility edge cases.
- **Safe & Home (`1-Tap Panic Lock`)**: Immediately switches to **Pocket Safe** and jumps straight to your Android home screen so you can open banking or payment apps without extra navigation.
- **Auto-Return Timer**: Optional `Off`, `15m`, `30m`, `60m`, or **Custom Duration** (`1 min – 8 hours` via `CustomAutoRevertBottomSheet`) countdown that automatically shifts your device back to **Pocket Safe** via `AutoRevertJobService`.

### 2. Workstation, Inspector & Motion Tabs
1. **Workstation**
   - Individual switches for `Developer Options`, `USB Debugging (ADB)`, `Wireless Debugging` (with live local IP + 1-tap `Copy ADB IP`), and `Keep Screen Awake While Charging`.
   - Automatic safeguards: `Return to Pocket Safe on USB Unplug` and `Restore ADB & Stay Awake in Desk Rig`.
   - 1-tap pinning shortcuts to add either home screen widget or either Quick Settings tile directly from the app.
2. **Inspector**
   - **Visual Debug Overlays**: `Show Touch Taps`, `Pointer Coordinates Overlay`, and `Force Right-to-Left (RTL) Layout`, plus a 1-tap **Reset All** pill whenever any QA control is active.
   - **Lifecycle & ANR Stress**: `Don't Keep Activities` (`always_finish_activities`) and `Show Background ANRs` (`anr_show_background`) to catch process-death state-loss bugs and silent background freezes during QA.
   - **Network QA Toolkit (Per-App Offline Simulator & On-Device Network Throttler)**:
     - **Target App Picker** (`TargetAppPickerBottomSheet`): Searchable multi-select picker with pinned recently tested apps and `DEBUG` badges — isolates only selected apps via Android's `VpnService.addAllowedApplication(...)` while keeping Wi-Fi, Wireless ADB, and all other apps completely untouched.
     - **Master ON/OFF Switch + Remembered Profile** (`NetworkQaCard`): 2×2 preset mini-cards (**Offline** `0 kbps`, **Edge / 2G** `50/20 kbps · +600ms`, **Slow 3G** `400/150 kbps · +250ms`, **Flaky** `1.5 Mbps · 12% loss`) + full-width **Custom** tile (`CustomNetworkThrottleBottomSheet` with download/upload kbps, RTT latency, jitter, packet loss sliders, and quick presets).
     - **Pure Kotlin/JVM Local TUN Engine (`service/network/`)**: Zero native `.so` bloat (`0 KB` APK overhead), runs on ARM devices and `x86_64` emulators, hot-swaps between Offline and Throttling profiles in-place with zero TUN teardown, separates `TokenBucket` bandwidth pacing from propagation latency pipes, and shows a theme-colorized foreground notification with a 1-tap **Restore Online** stop button.
   - **Accessibility & Vision QA**:
     - **Color Vision Simulator**: 1-tap horizontal pills (`Off`, `Grayscale`, `Protan`, `Deutan`, `Tritan`) wired to Android's `Settings.Secure` daltonizer (`accessibility_display_daltonizer`).
     - **Bold Text** *(Android 12+ / API 31+)* (`font_weight_adjustment`) and **High-Contrast Text** (`high_text_contrast_enabled`) toggles for legibility and contrast audits.
   - Built-in `Allow Modify System Settings` card when `WRITE_SETTINGS` has not yet been granted.
   - **Text Size Stress-Tester**: Graduated stepped bar gauge (`0.85x`, `1.0x`, `1.15x`, `1.3x`, `1.5x`) with 1-tap `Reset 1.0x`.
   - **Live Device & Breakpoint Telemetry**: Collapsible card showing live device model, Android release & API level, viewport `dp`, `swXXXdp` + Material 3 `WindowWidthClass` (`Compact` / `Medium` / `Expanded`), density/DPI bucket, refresh rate (`Hz`), and live QA/a11y state — with 1-tap **Copy** as a formatted Markdown snippet for bug reports (100% offline, zero extra permissions).
3. **Motion**
   - **System Animation Speed**: Stepped bar gauge (`0.0x`, `0.25x`, `0.5x`, `1.0x`, `2.0x`, `5.0x`) with status badge (`Instant`, `Snappy`, `Default`, `Slow-Mo`).
   - **Interactive Preview Bar**: Tap `Test (<ms>)` or the preview track to visually feel the exact current animation duration.
   - **Keep Speed Locked in Pocket Safe**: Persists your preferred animation speed even when Android hides Developer Options.
   - **Adjust Channels Independently**: Expandable sliders to fine-tune `Window`, `Transition`, and `Animator` scales separately.

### 3. Home Screen Widgets, Quick Settings & Shortcuts
- **Pocket Rig Switcher Widget (`4×2`)** (`PocketRigAppWidget`): Full-featured Jetpack Glance widget matching the in-app design system with a live 3-mode pill switcher (`Pocket` | `Desk` | `QA`), live mode description, and a 1-tap animation speed toggle (`0.5x` / `1.0x` / `2.0x`).
- **Pocket Rig Circle Widget (`2×2`)** (`PocketRigCircleWidget`): Minimal circular 1-tap widget with 3 mode-indicator dots that cycles through `Pocket → Desk → QA`.
- **Pocket Rig Network QA Widget (`4×3`, responsive to `4×2` & `2×2`)** (`PocketRigNetworkWidget`): Zero-ADB Jetpack Glance control deck with theme-synced header and master `ON`/`OFF` pill, rounded target app icon chips (`+N` overflow) + live telemetry, and a 2×2 + full-width **Custom** grid of mode tiles showing per-mode speed, latency, and packet loss (`Offline`, `Edge / 2G`, `Slow 3G`, `Flaky`, `Custom`) that start, hot-swap, or stop local VPN simulation in one tap.
- **Custom RemoteViews Previews**: All three widgets ship with `android:previewLayout` XML previews (`widget_preview_switcher.xml`, `widget_preview_circle.xml`, `widget_preview_network.xml`) matching the live widget layouts.
- **Three Quick Settings Tiles** (with live state labels & Android 14+ `TOGGLEABLE_TILE` metadata):
  - **Pocket Rig** (`DevModeTileService`): 1-tap toggle between **Pocket Safe** (`Safe • Dev OFF`) and **Desk Rig** (`Desk • ADB ON`).
  - **Rig Mode** (`ProfileCycleTileService`): Cycles through `Rig Mode (1/3)` (*Pocket Safe*), `Rig Mode (2/3)` (*Desk Rig*), and `Rig Mode (3/3)` (*QA Inspector*).
  - **Network QA** (`NetworkSimulationTileService`): 1-tap binary ON/OFF toggle for the armed per-app Network Simulation profile (**Offline**, **2G**, **Slow 3G**, **Flaky**, or **Custom**) directly from the notification shade with zero ADB requirement.
- **Launcher App Shortcuts** (`shortcuts.xml`): Long-press the launcher icon for direct **Pocket Safe**, **Desk Rig**, or **QA Inspector** actions, each with its own dedicated vector icon.

### 4. Themes, Surface Effects, App Icons & Design System
- **9 Curated Color Themes**: `Cobalt`, `Midnight`, `Sky`, `Obsidian`, `Ceramic`, `Emerald`, `Sunset`, `Violet`, and `Cyber Cyan`, plus optional **Android 12+ Material You Dynamic Color** and **Light / Dark** toggle.
- **Configurable Surface Effects & Performance Modes** (`Appearance → Effects`):
  - Choose between **Liquid Glass** (`haze-glass`), **Regular Blur** (`haze-blur`), or **Material Solid** (authentic Material 3 Expressive surfaces with zero runtime blur/shader passes and automatic `hazeSource` gating).
  - Switch via 1-tap presets — **Performance** (all Material), **Balanced** *(default: Liquid Glass Bottom Nav, Blur Top Bar & Toasts, Material Cards)*, **All Blur**, or **Max Glass** — or customize `Bottom Nav`, `Toasts`, `Cards`, and `Top Bar` independently.
- **Separated App Theme vs. App Icon**:
  - Switching **App Theme** updates the entire UI instantaneously with zero restart.
  - Switching **App Icon** lets you choose among 9 theme-matched stadium-cusp adaptive launcher icons (`<activity-alias>`) with an explicit notice that Android briefly restarts the app while refreshing the launcher.
- **Animated Theme-Aware Native Splash Screen**: Uses `androidx.core:core-splashscreen` with 9 theme-specific splash styles (`values/themes.xml` & `values-v31/themes.xml`), `setSplashScreenTheme(...)` on Android 13+, and a native `980ms` Circle-to-Stadium `AnimatedVectorDrawable` (`avd_splash_logo.xml` / `avd_splash_logo_dark.xml`) with core dot pop and double radar pulse.
- **Modern Visual Polish**:
  - App-wide continuous squircle geometry (`ContinuousRoundedCornerShape`), edge-to-edge top app bar with app icon status badge, and compact drag-scrubbable floating bottom navigation capsule.
  - **Adaptive Stacked Toasts** (`RigToastStackHost`): Powered by `Modifier.hazeGlassContainer` (`haze-glass 2.2.0`) with configurable **Top / Bottom** placement, optical glass fusion, tap-to-expand, and momentum-based swipe-to-dismiss.
  - Bundled variable typography: **Gabarito** (headings/display), **Geist** (body/UI), and **Geist Mono** (telemetry/ADB commands).
  - Centralized color token system (`Color.kt` single source of truth), full XML string resources (`UiText` + `RigStringMappers.kt`), handcrafted 24dp semantic vector icon set (`RigIcons.kt`), and luminance-aware toggle switches (`GoClubSwitch`).

### 5. Foldable & Large-Screen Adaptive UI
- **4 Posture-Aware Layout Modes** (`RigAdaptiveLayout.kt`, powered by `androidx.compose.material3.adaptive` & Jetpack `WindowManager` `FoldingFeature`):
  - **Compact (`< 600dp` / Folded Cover)**: Single-column feed with the floating bottom Liquid Glass capsule (`GoFloatingWhiteNavBar`).
  - **Unfolded Bento (`≥ 600dp` Flat / Tablet)**: Compact 3-row **Wide Horizontal Hero** on top + **balanced 2-column Bento card grids** across `Workstation`, `Inspector`, and `Motion` alongside a **Floating Liquid Glass Vertical Navigation Rail** (`GoFloatingVerticalNavRail`) supporting `Liquid Glass`, `Blur`, `Material Solid`, and vertical drag scrubbing.
  - **Book Posture (Vertical Half-Fold / Separating Hinge)**: Automatically switches to a **hinge-separated Two-Pane** layout (sticky Hero on the left, scrollable active tab on the right) computed via exact `windowToLocal` physical crease coordinates so nothing straddles the vertical fold.
  - **Tabletop Posture (Horizontal Half-Fold)**: Splits around the physical horizontal hinge with an unobstructed upright **Hero Mode & live Motion Preview** viewport on top and a scrollable interactive touch deck + floating bottom capsule below.
- **Constrained Modal Sheets & 2-Column Pickers**: All 5 modal sheets cap cleanly at `560dp` centered on wide displays, with a **2-column app grid** in `TargetAppPickerBottomSheet` and **paired 2-column sliders** in `CustomNetworkThrottleBottomSheet`.
- **Seamless Fold/Unfold Continuity**: Full `rememberSaveable` state preservation across standard Android configuration recreation (zero `configChanges` overrides or orientation locks) so open sheets, active tabs, search queries, and mid-edit sliders survive folding and unfolding intact.

### 6. Background Safeguards
- **`UsbDisconnectReceiver`**: Listens for `ACTION_POWER_DISCONNECTED` and automatically shifts to **Pocket Safe** when enabled.
- **`AutoRevertJobService`**: Schedules an automatic fallback to **Pocket Safe** after the chosen timer expires.
- **`ScaleGuardJobService` & `BootReceiver`**: Direct-boot-aware `JobScheduler` `TriggerContentUri` guard that prevents Android Settings from resetting custom animation scales (`0.5x`) back to `1.0x` when Developer Options is turned off or after a reboot.
- **`SurfaceSyncNotifier`**: Keeps both Glance widgets and both Quick Settings tiles synchronized whenever state changes from any surface.

### 7. In-App GitHub Releases Updater
- Checks `arrazyfathan/PocketRig` GitHub Releases for newer SemVer versions and surfaces an unobtrusive top banner (`MinimalUpdateBanner`) and changelog sheet (`AppUpdateBottomSheet`).
- Downloads release APKs directly from GitHub Releases, verifies the `.sha256` checksum before installation, and hands off to Android's package installer via `FileProvider`.

---

## Permissions & Platform Behavior

Pocket Rig has **zero analytics SDKs, zero crash telemetry, zero third-party tracking, and zero remote VPN servers**. All core device-control features (including the Offline / Timeout blackhole simulator) run **100% offline**.

| Permission | What It Controls | How to Grant |
| :--- | :--- | :--- |
| `android.permission.WRITE_SECURE_SETTINGS` | `Developer Options`, `USB / Wireless ADB`, `Stay Awake`, `Animation Scales`, `Force RTL`, `Don't Keep Activities`, `Show Background ANRs`, `Color Vision Simulator`, `High-Contrast Text`, `Bold Text (API 31+)` | **Once via ADB** (no root required), **Shizuku**, or **Auto-Grant (Root)** inside the app. Persists across reboots and app updates. |
| `android.permission.WRITE_SETTINGS` | `Show Touch Taps`, `Pointer Coordinates`, `Text Size (Font Scale)` | **In-app prompt** — tap **Allow** on the Inspector tab to open Android's *Modify system settings* toggle (no PC needed). |
| `android.permission.BIND_VPN_SERVICE` *(Android VPN Consent)* | **Per-App Network QA** (`RigNetworkGuardVpnService`): local on-device TUN tunnel for Offline blackhole and Network Throttler presets | **In-app Android VPN prompt** when toggling Network Simulation ON for the first time (no root or ADB required). |
| `android.permission.INTERNET` & `REQUEST_INSTALL_PACKAGES` | **Strictly scoped (Single APK)**: (1) optional GitHub Releases update checks & SHA-256-verified APK downloads (`arrazyfathan/PocketRig`) and (2) local on-device `VpnService.protect()` socket forwarding when Network Throttler is active | `INTERNET` is declared in the single APK; `REQUEST_INSTALL_PACKAGES` is only prompted if you install an update in-app. |

### Granting `WRITE_SECURE_SETTINGS` via ADB

```bash
adb shell pm grant com.arrazyfathan.pocketrig android.permission.WRITE_SECURE_SETTINGS
```

> **Platform Notes:**
> - **Android 10+ OEM restrictions on `Show Taps` / `Pointer Location`**: On some non-rooted Android 10+ builds (such as Pixel stock ROMs), Android restricts third-party apps from mutating `show_touches` or `pointer_location` directly in `Settings.System`. When Pocket Rig detects a blocked write, it attempts a `su -c` fallback on rooted devices or opens **Developer Options** with a helpful prompt on non-rooted devices.
> - **Testing on an Android Emulator**: Switching to **Pocket Safe** turns off `adb_enabled`, which disconnects Android Studio's ADB link to the emulator until USB debugging is re-enabled inside the emulator's Settings.

---

## Architecture & Tech Stack

- **Architecture**: **Clean Architecture** (`domain`, `data`, `presentation`, `service`, `widget`, `di`) + **MVI (Model-View-Intent)**
  - Single immutable UI state: `StateFlow<PocketRigUiState>`
  - Single intent entrypoint: `PocketRigViewModel.onIntent(PocketRigIntent)` (with focused handlers such as `QaInspectorIntentHandler` and `AppUpdateController`)
  - Single-consumer one-shot effects: `Channel<PocketRigEffect>(Channel.BUFFERED).receiveAsFlow()`
- **Core Stack**:
  - **Kotlin** `2.5.0` · **Coroutines** `1.11.0`
  - **Koin** `4.2.2` (Kotlin DSL DI: `koin-android`, `koin-androidx-compose`, `koin-test` graph verification)
  - **Jetpack Compose** (`Compose BOM 2026.12.00`) · **Material 3 Expressive** (`1.5.0`)
  - **Material 3 Adaptive** (`1.3.0`) · **Jetpack WindowManager** (`1.5.1`)
  - **Haze** `2.2.0` (`haze`, `haze-blur`, `haze-glass`, `haze-glass-material3`)
  - **Jetpack Glance AppWidget** `1.2.0`
  - **AndroidX Core SplashScreen** `1.2.0`
  - **Code Quality**: **Spotless** `8.12.0` (ktlint + `.editorconfig`), **Detekt** `2.0.0-alpha.6` + **Compose Rules** `0.6.8`, and **Android Lint**
  - **AGP** `9.5.3` · **Gradle** `9.9.3` · `minSdk = 26` · `compileSdk = 37.2` · `targetSdk = 37`

```mermaid
flowchart LR
    UI["PocketRigScreen (Compose)"] -- "PocketRigIntent" --> VM["PocketRigViewModel (MVI)"]
    VM -- "StateFlow<PocketRigUiState>" --> UI
    VM -- "Flow<PocketRigEffect>" --> UI
    VM --> QA["QaInspectorIntentHandler"]
    VM --> UPD["AppUpdateController"]
    VM --> UC["Domain UseCases"]
    QA --> UC
    UPD --> UREPO["AppUpdateRepository"]
    UREPO --> GH["GitHubReleaseDataSource"]
    UC --> REPO["PocketRigRepository"]
    REPO --> PREFS["RigPreferencesDataSource (Direct-Boot)"]
    REPO --> SYS["SystemSettingsDataSource (Global / Secure / System)"]
    REPO --> GRANT["PermissionGranterDataSource (Root / Shizuku)"]
    REPO --> ICON["AppIconManager (<activity-alias>)"]
    REPO --> SYNC["SurfaceSyncNotifier (QS Tiles & Glance Widgets)"]
```

---

## Versioning & CI/CD Releases

### Semantic Versioning (`version.properties`)
Pocket Rig follows [Semantic Versioning 2.0.0](https://semver.org/) (`MAJOR.MINOR.PATCH[-PRERELEASE]`) with [version.properties](./version.properties) as the single source of truth:

- `versionName` = `${VERSION_MAJOR}.${VERSION_MINOR}.${VERSION_PATCH}` (plus optional `-${VERSION_PRERELEASE}`, e.g. `1.4.0-beta.1`)
- `versionCode` = `MAJOR * 10000 + MINOR * 100 + PATCH` (e.g. `1.0.0 → 10000`, `1.4.0 → 10400`)
- CI builds override the version cleanly via `-PversionName=<semver>` (derived from the Git tag).

### Automated CI & GitHub Release Workflows
- **CI Quality & Tests (`.github/workflows/ci.yml`)**: Runs `./gradlew qualityCheck` (Spotless ktlint check, Detekt + Compose rules, Android Lint, and Unit Tests including Koin DI graph verification) on every push and PR to `main`.
- **Release Signed APK (`.github/workflows/release.yml`)**: Pushing any SemVer tag matching `v*.*.*` triggers the release pipeline:
  1. Validates the SemVer tag (`vMAJOR.MINOR.PATCH` or `vMAJOR.MINOR.PATCH-prerelease`).
  2. Runs `./gradlew spotlessCheck :app:detekt :app:testDebugUnitTest`.
  3. Decodes the release keystore, builds a signed R8-optimized APK (`./gradlew assembleRelease`), and verifies the signature with `apksigner`.
  4. Publishes a GitHub Release using `release-notes/vX.Y.Z.md` as the description (with GitHub's auto-generated changelog appended below, or falling back to auto-generated notes if the file is absent), attaching `PocketRig-vX.Y.Z.apk` and `PocketRig-vX.Y.Z.apk.sha256` (tags containing `-` are automatically marked as Pre-release).

#### Required GitHub Repository Secrets
Add these four secrets under **Settings → Secrets and variables → Actions**:

| Secret | Value |
| :--- | :--- |
| `ANDROID_KEYSTORE_BASE64` | Base64 output of `base64 -i keystore/pocketrig-release.jks \| tr -d '\n'` |
| `ANDROID_KEYSTORE_PASSWORD` | Your keystore `storePassword` |
| `ANDROID_KEY_ALIAS` | Your keystore `keyAlias` |
| `ANDROID_KEY_PASSWORD` | Your keystore `keyPassword` |

#### Cutting a Release

```bash
# 1. Update version.properties (e.g. 1.4.0) and add release-notes/v1.4.0.md, then commit
git tag -a v1.4.0 -m "Release v1.4.0"
git push origin v1.4.0
```

---

## Build, Signing & Installation

### Prerequisites
- Android Studio (latest supporting AGP `9.5.3` / Kotlin `2.5.0`)
- JDK `17` bytecode (`JDK 21` on CI)
- Android SDK Platform `37`

### 1. Quick Terminal Workflow (`Makefile`)

The root [Makefile](./Makefile) wraps common build, emulator, permission, and verification commands:

```bash
make help       # List all available targets
make emu        # Build, install, grant WRITE_SECURE_SETTINGS, and launch on Emulator (-e)
make device     # Build, install, grant WRITE_SECURE_SETTINGS, and launch on USB device (-d)
make run        # Build, install, grant permission, and launch on default ADB target
make restart    # Force-stop and cold-relaunch (ideal for testing splash animation)
make fresh      # Clear app data, re-grant WRITE_SECURE_SETTINGS, and relaunch
make boot       # Boot first available AVD (or AVD=<name>) and wait for ADB
make test       # Run unit tests only (fast feedback loop)
make check      # Run formatCode + qualityCheck (Spotless, Detekt, Lint, Unit Tests)
make logs       # Stream Pocket Rig logcat output
```

### 2. Gradle Commands

```bash
# Build & install Debug APK
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Auto-format Kotlin & Gradle files (Spotless / ktlint)
./gradlew formatCode

# Run Spotless check, Detekt + Compose rules, Android Lint & Unit Tests
./gradlew qualityCheck

# CLI Gradle sync
./gradlew syncProject
```

### 3. Build Signed Release APK (R8 Optimized)

Release signing reads credentials from a gitignored `keystore.properties` file at the project root (or via CI environment variables `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`):

```properties
storeFile=keystore/pocketrig-release.jks
storePassword=your_store_password
keyAlias=your_key_alias
keyPassword=your_key_password
```

```bash
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

### 4. Grant One-Time ADB Permission

```bash
adb shell pm grant com.arrazyfathan.pocketrig android.permission.WRITE_SECURE_SETTINGS
```

---

## Project Structure

```text
pocket-rig/
├── .editorconfig                                    # ktlint / IDE formatting rules
├── .github/
│   └── workflows/
│       ├── ci.yml                                   # Push/PR qualityCheck CI (Spotless, Detekt, Lint, Tests)
│       └── release.yml                              # Tag-triggered signed APK GitHub Release CI/CD
├── config/
│   └── detekt/
│       └── detekt.yml                               # Compose-tuned Detekt static analysis config
├── AGENTS.md                                        # Architecture, DI & design system rules for contributors/agents
├── LICENSE                                          # MIT License
├── Makefile                                         # Terminal shortcuts for emulator/device run, logs & checks
├── README.md
├── media/
│   └── banner.png                                   # Product showcase banner & app screenshots
├── release-notes/
│   ├── v1.0.0.md                                    # Tag-matched GitHub Release notes
│   ├── v1.1.0.md
│   ├── v1.2.0.md
│   ├── v1.3.0.md
│   ├── v1.4.0.md
│   ├── v1.5.0.md
│   ├── v1.6.0.md
│   ├── v1.7.0.md
│   └── v1.8.0.md
├── version.properties                               # Semantic Versioning source of truth
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/
│   └── libs.versions.toml                           # Version catalog
└── app/
    ├── build.gradle.kts                             # AGP 9.5.3, Compose, Haze 2.2.0, Glance & signing
    ├── proguard-rules.pro                           # R8 rules for Glance ActionCallbacks
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml                  # Activity aliases, QS tiles, widgets, FileProvider & receivers
        │   ├── java/com/arrazyfathan/pocketrig/
        │   │   ├── PocketRigApp.kt                  # Application entrypoint
        │   │   ├── MainActivity.kt                  # Edge-to-edge host, AVD splash & pin/install intents
        │   │   ├── di/
        │   │   │   └── KoinModules.kt               # Koin 4 DSL modules (data, domain, presentation)
        │   │   ├── domain/
        │   │   │   ├── model/
        │   │   │   │   ├── AppUpdateInfo.kt         # Release metadata, SemVer & download state
        │   │   │   │   ├── DeviceTelemetry.kt       # Viewport, WindowWidthClass & density bucket models
        │   │   │   │   ├── NetworkSimulationMode.kt # Offline, 2G, Slow 3G, Flaky, Custom & throttle config
        │   │   │   │   ├── PermissionGrantResult.kt # Root / Shizuku permission grant outcome
        │   │   │   │   ├── RigColorTheme.kt         # 9 selectable UI & launcher icon themes
        │   │   │   │   ├── RigColorVisionMode.kt    # Daltonizer color-blindness simulator modes
        │   │   │   │   ├── RigProfile.kt            # POCKET_SAFE, DESK_RIG, QA_INSPECTOR
        │   │   │   │   ├── RigSectionTab.kt         # WORKSTATION, INSPECTOR, MOTION
        │   │   │   │   ├── RigState.kt              # Immutable domain state snapshot
        │   │   │   │   ├── RigSurfaceEffect.kt      # Liquid Glass / Blur / Material presets & config
        │   │   │   │   ├── RigToastPosition.kt      # Top / Bottom stacked toast placement
        │   │   │   │   └── TargetAppInfo.kt         # Launchable target app metadata for Network QA
        │   │   │   ├── repository/
        │   │   │   │   ├── AppUpdateRepository.kt
        │   │   │   │   └── PocketRigRepository.kt
        │   │   │   └── usecase/
        │   │   │       ├── CheckAppUpdateUseCase.kt
        │   │   │       ├── DownloadAppUpdateUseCase.kt
        │   │   │       ├── GrantPermissionUseCase.kt
        │   │   │       ├── ObserveRigStateUseCase.kt
        │   │   │       ├── SwitchRigProfileUseCase.kt
        │   │   │       ├── UpdateMotionScaleUseCase.kt
        │   │   │       ├── UpdateNetworkQaUseCase.kt
        │   │   │       ├── UpdateQaInspectorUseCase.kt
        │   │   │       └── UpdateWorkstationUseCase.kt
        │   │   ├── data/
        │   │   │   ├── local/
        │   │   │   │   └── RigPreferencesDataSource.kt
        │   │   │   ├── remote/
        │   │   │   │   └── GitHubReleaseDataSource.kt
        │   │   │   ├── system/
        │   │   │   │   ├── InstalledAppsDataSource.kt
        │   │   │   │   ├── SystemSettingsDataSource.kt
        │   │   │   │   └── PermissionGranterDataSource.kt
        │   │   │   └── repository/
        │   │   │       ├── AppUpdateRepositoryImpl.kt
        │   │   │       └── PocketRigRepositoryImpl.kt
        │   │   ├── presentation/
        │   │   │   ├── adaptive/
        │   │   │   │   ├── PreviewFormFactors.kt    # Multi-form-factor @PreviewFormFactors annotation
        │   │   │   │   └── RigAdaptiveLayout.kt     # WindowSizeClass, FoldingFeature hinge math & postures
        │   │   │   ├── mvi/
        │   │   │   │   ├── AppUpdateController.kt   # Update check, download & install orchestration
        │   │   │   │   ├── PocketRigContract.kt     # UiState, Intent, Effect, Widget/Tile types
        │   │   │   │   ├── PocketRigViewModel.kt
        │   │   │   │   └── QaInspectorIntentHandler.kt
        │   │   │   ├── components/
        │   │   │   │   ├── AppUpdateComponents.kt   # Update banner & release notes bottom sheet
        │   │   │   │   ├── CustomAutoRevertBottomSheet.kt
        │   │   │   │   ├── CustomNetworkThrottleBottomSheet.kt # Custom bandwidth, latency, jitter & loss sheet
        │   │   │   │   ├── DeviceTelemetryCard.kt   # Collapsible live telemetry card & Markdown copy
        │   │   │   │   ├── HazeGlassComponents.kt   # Adaptive Glass/Blur/Material bottom bar, vertical rail, cards, switch, gauge
        │   │   │   │   ├── MinimalTopBar.kt         # Edge-to-edge top bar & app icon status badge
        │   │   │   │   ├── MinimalHeroCard.kt       # Compact, Bento wide horizontal & Tabletop hero switcher
        │   │   │   │   ├── MinimalControlRows.kt    # Control/action rows & permission banner
        │   │   │   │   ├── NetworkQaCard.kt         # Master toggle, live pulse & 2x2 profile mini-cards
        │   │   │   │   ├── RigToastStackHost.kt     # Haze Glass Container stacked toasts
        │   │   │   │   ├── TargetAppPickerBottomSheet.kt # Searchable multi-select target app picker
        │   │   │   │   ├── ThemePickerBottomSheet.kt# Theme, Surface Effects & App Icon picker
        │   │   │   │   └── RigIcons.kt              # Custom 24dp semantic vector icon set
        │   │   │   ├── screen/
        │   │   │   │   └── PocketRigScreen.kt
        │   │   │   ├── theme/
        │   │   │   │   ├── Color.kt                 # Single source of truth for all color hex tokens
        │   │   │   │   ├── Type.kt                  # Gabarito, Geist & Geist Mono typography
        │   │   │   │   └── Theme.kt                 # 9 palettes & splash theme mapping
        │   │   │   └── util/
        │   │   │       ├── DeviceTelemetryReader.kt # Activity configuration & Display telemetry reader
        │   │   │       ├── DeviceTelemetryText.kt   # Telemetry UI & Markdown UiText formatters
        │   │   │       ├── RigStringMappers.kt      # Context-free UiText resource mappers
        │   │   │       └── UiText.kt                # String / plural / dynamic UI text abstraction
        │   │   ├── service/
        │   │   │   ├── network/                     # Pure Kotlin/JVM user-space TUN throttling engine
        │   │   │   │   ├── IpPacketCodec.kt         # IPv4/IPv6 + TCP/UDP parser, builder & RFC 1071 checksums
        │   │   │   │   ├── NetworkShaper.kt         # TokenBucket rate limiter + propagation latency/loss
        │   │   │   │   ├── TcpProxyForwarder.kt     # Full-duplex protected TCP proxy with delivery pipe
        │   │   │   │   ├── TunPacketEngine.kt       # Unified Offline blackhole & hot-swap throttler loop
        │   │   │   │   └── UdpForwarder.kt          # Protected UDP forwarder (DNS/53, QUIC/443)
        │   │   │   ├── AppIconManager.kt            # Dynamic <activity-alias> icon switcher
        │   │   │   ├── RigNetworkGuardVpnService.kt # Per-app local VpnService & live status notification
        │   │   │   ├── ScaleGuardJobService.kt      # Persistent animation scale guard
        │   │   │   ├── AutoRevertJobService.kt      # Auto-return to Pocket Safe timer
        │   │   │   ├── BootReceiver.kt              # Direct-boot state/scale restoration
        │   │   │   ├── UsbDisconnectReceiver.kt     # Auto-shield on USB unplug
        │   │   │   ├── DevModeTileService.kt        # Quick Settings Pocket/Desk toggle tile
        │   │   │   ├── ProfileCycleTileService.kt   # Quick Settings 3-mode cycle tile
        │   │   │   ├── NetworkSimulationTileService.kt # Quick Settings Network QA ON/OFF tile
        │   │   │   └── SurfaceSyncNotifier.kt       # Syncs all Glance widgets & QS tiles
        │   │   └── widget/
        │   │       ├── NetworkWidgetTargetApps.kt   # Memory-safe target app icon resolver for Network QA widget
        │   │       ├── PocketRigAppWidget.kt        # 4x2 Switcher Glance widget
        │   │       ├── PocketRigCircleWidget.kt     # 2x2 Minimal Circle 3-mode Glance widget
        │   │       └── PocketRigNetworkWidget.kt    # 4x3 (responsive to 4x2 & 2x2) Network QA grid Glance widget
        │   └── res/
        │       ├── drawable/                        # Adaptive icon layers, AVD splash, shortcuts & widget BGs
        │       ├── font/                            # Gabarito, Geist & Geist Mono variable TTFs
        │       ├── layout/                          # RemoteViews widget previews & custom VPN notifications
        │       ├── mipmap-anydpi-v26/               # 9 theme-matched adaptive launcher icons
        │       ├── values/                          # XML strings, plurals & 9 splash screen themes
        │       ├── values-v31/                      # Android 12+ AVD splash screen styles
        │       └── xml/                             # App shortcuts, FileProvider paths & Glance widget XMLs
        └── test/java/com/arrazyfathan/pocketrig/
            ├── presentation/
            │   └── adaptive/
            │       └── RigAdaptiveLayoutTest.kt     # Breakpoint, Book/Tabletop posture & hinge split tests
            ├── AppUpdateTest.kt                     # SemVer comparison & updater state tests
            ├── DeviceTelemetryTest.kt               # Breakpoints, density buckets & Markdown formatter tests
            ├── KoinModulesVerificationTest.kt       # Koin 4 DI graph verification
            ├── NetworkQaTest.kt                     # Network QA profiles, consent & auto-reset tests
            ├── NetworkSimulationTileTest.kt         # Network QA Quick Settings tile & deep-link tests
            ├── NetworkSimulationWidgetTest.kt       # Network QA Glance widget state, actions & resize tests
            ├── NetworkThrottlerTest.kt              # TokenBucket, NetworkShaper & IpPacketCodec tests
            ├── PocketRigMviTest.kt                  # Unit tests for MVI state, profiles & scales
            ├── RigColorVisionModeTest.kt            # Color Vision Simulator daltonizer mapping tests
            └── RigSurfaceEffectsConfigTest.kt       # Surface effect presets & hazeSource gating tests
```

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](./LICENSE) file for details.
