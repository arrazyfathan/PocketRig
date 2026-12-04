# PocketRig (`com.arrazyfathan.pocketrig`)

**PocketRig** is a minimal **Material 3 Expressive** Android utility built with **Kotlin**, **Jetpack Compose**, **Clean Architecture**, and **MVI** for **Android developers who use their personal daily-driver phone as their primary test device**.

When your personal phone is also your Android Studio test device, you constantly context-switch between coding at your desk (**USB/Wireless ADB on, Stay Awake on, UI/Motion QA overlays**) and living your daily life (**banking apps, e-wallets, and QR/NFC payments that block access if `Developer Options` or `ADB` is enabled, plus bedside charging where you don't want your screen staying awake all night**). **PocketRig** shifts your phone between **Pocket Safe**, **Desk Rig**, and **QA Inspector** in a single tap.

---

## ✨ Core Features

### 1. Three-Profile Rig Switcher
- **Pocket Safe (Daily Driver & Banking Ready)**:
  - Disables `Developer Options`, `USB Debugging (ADB)`, and `Wireless Debugging` so banking, payment, and enterprise apps run with zero warnings.
  - Automatically resets all test overrides (`Stay Awake While Charging OFF`, `Show Taps OFF`, `Pointer Coordinates OFF`, `Force RTL OFF`, `Font Scale 1.0x`) while keeping your preferred daily animation speed (e.g., `0.5x`) locked.
  - Includes a 1-tap **"Pocket Safe & Exit"** chip that locks Pocket Safe Mode and jumps straight to your home screen to open banking apps.
- **Desk Rig (Android Studio Workstation)**:
  - Enables `Developer Options`, `USB Debugging (ADB)`, and **`Stay Awake While Charging`** (`STAY_ON_WHILE_PLUGGED_IN`) so your screen never sleeps while coding at your desk.
  - Displays your phone's **live Wi-Fi IPv4 address** inside the Wireless Debugging toggle for instant `adb connect <ip>:<port>`.
- **QA Inspector (UI, Accessibility & Motion Testing)**:
  - Enables visual touch indicators (`Show Taps`) for PR demos/bug recordings and switches animations to `2.0x` Slow-Mo to inspect Jetpack Compose transitions.

### 2. Minimal 3-Tab Material 3 Expressive Interface
- **Top Bar**: Clean status badge (`Pocket`, `Desk`, `QA`) with an animated indicator dot and compact shape-morphing icon toggles for **Dark / Light Theme** and **Android 12+ Wallpaper Dynamic Color (Material You)**.
- **Hero Profile Card**: Features a `56.dp` physics-driven morphing emblem (`MaterialShapes.Cookie9Sided` ↔ `MaterialShapes.Sunny`), the 3-mode connected pill switcher (`Pocket` | `Desk` | `QA`), **`Pocket Safe & Exit`**, and **`Auto-Revert Timer` (`Off`, `15m`, `30m`, `60m`)** chips.
- **Three Focused Category Tabs**:
  1. **`Workstation`**: `Developer Options`, `USB Debugging (ADB)`, `Wireless Debugging` (with live Wi-Fi IP), `Stay Awake While Charging`, `Auto-Shield on USB Unplug`, `Auto-Enable ADB & Stay Awake`, and 1-tap Quick Settings Tile pinning buttons.
  2. **`Inspector`**: `Show Taps (Touch Indicators)`, `Pointer Coordinates Overlay`, `Force RTL Layout Direction`, and an **Accessibility Font Scale Stress-Tester** (`0.85x`, `1.0x`, `1.15x`, `1.3x`, `1.5x`).
  3. **`Motion`**: Daily & Slow-Mo animation scale presets (`0.0x`, `0.25x`, `0.5x`, `1.0x`, `2.0x`, `5.0x`) with a `LinearWavyProgressIndicator`, an interactive **Motion Preview Bar**, **Persist Speed When Dev Options OFF** (`ScaleGuardJobService`), and **Per-Channel Custom Scales** (`Window`, `Transition`, `Animator` sliders).

### 3. Smart Guards & System Integration
- **Auto-Shield on USB Unplug (`UsbDisconnectReceiver`)**: Automatically shifts back to **Pocket Safe Mode** when you unplug your phone from your computer's USB cable.
- **Auto-Revert Timer (`AutoRevertJobService`)**: Automatically returns to **Pocket Safe Mode** after `15m`, `30m`, or `60m`.
- **Background Scale Lock Guard (`ScaleGuardJobService`)**: Uses `JobScheduler` `TriggerContentUri` observers and direct-boot storage (`BootReceiver`) to prevent Android Settings from resetting `0.5x` animations back to `1.0x` when Developer Options is turned off.
- **Jetpack Glance Home Screen Widget (`PocketRigAppWidget`)**: Minimal home screen widget showing active profile & speed with 1-tap **Pocket Safe / Desk Rig** and **QA** toggle buttons.
- **Dual Quick Settings Tiles**:
  - **PocketRig Mode** (`DevModeTileService`): 1-tap toggle between **Pocket Safe** and **Desk Rig**.
  - **PocketRig QA** (`ProfileCycleTileService`): Cycles through `Pocket → Desk → QA`.
- **Launcher App Shortcuts (`shortcuts.xml`)**: Long-press the app icon on your launcher for **Pocket Safe**, **Desk Rig**, or **QA Rig**.

---

## 🏗 Architecture & Tech Stack

- **Pattern**: **Clean Architecture** (`domain`, `data`, `presentation`, `service`, `widget`, `di`) + **MVI (Model-View-Intent)**
  - **Single State**: `StateFlow<PocketRigUiState>`
  - **Single Intent Entrypoint**: `PocketRigViewModel.onIntent(PocketRigIntent)`
  - **Single-Consumer Side Effects**: `Channel<PocketRigEffect>(Channel.BUFFERED).receiveAsFlow()`
- **UI & Design**: Jetpack Compose (`Compose BOM 2026.09.00`) + Material 3 Expressive (`androidx.compose.material3:material3:1.5.0-alpha22`) + Jetpack Glance (`1.2.0`)
- **Build & Tooling**: Kotlin `2.4.21`, Coroutines `1.11.0`, Gradle `9.9.1`, Android Gradle Plugin `9.5.1` (`minSdk = 26`, `targetSdk = 37`), R8 Full Mode (`1.4 MB` signed release APK)

```mermaid
flowchart LR
    UI["PocketRigScreen (Compose)"] -- "PocketRigIntent" --> VM["PocketRigViewModel (MVI)"]
    VM -- "StateFlow<PocketRigUiState>" --> UI
    VM -- "Flow<PocketRigEffect>" --> UI
    VM --> UC["Domain UseCases"]
    UC --> REPO["PocketRigRepository"]
    REPO --> PREFS["RigPreferencesDataSource (Direct-Boot)"]
    REPO --> SYS["SystemSettingsDataSource (Settings.Global / System)"]
    REPO --> GRANT["PermissionGranterDataSource (Root / Shizuku)"]
    REPO --> SYNC["SurfaceSyncNotifier (QS Tiles & Glance Widget)"]
```

---

## 🚀 Build, Release Signing & Installation

### 1. Build Signed Release APK (Recommended for Daily Use)

A release keystore is configured at `keystore/pocketrig-release.jks` via `keystore.properties` (or CI environment variables `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`).

Building the **Release APK** enables R8 minification, resource shrinking, and non-debuggable Compose compilation (**1.4 MB APK**) for maximum smoothness:

```bash
# Build R8-optimized signed release APK
./gradlew assembleRelease

# Install onto your connected Android device
adb install -r app/build/outputs/apk/release/app-release.apk
```

### 2. Build Debug APK & Run Unit Tests

```bash
./gradlew assembleDebug testDebugUnitTest
```

### 3. Grant One-Time `WRITE_SECURE_SETTINGS` Permission

- **Rooted Devices**: Tap **"Auto-Grant (Root)"** directly inside the permission banner in the app.
- **Non-Rooted Devices (ADB / Wireless ADB / Shizuku)**: Run this command once from your computer (or inside Shizuku / aShell):

```bash
adb shell pm grant com.arrazyfathan.pocketrig android.permission.WRITE_SECURE_SETTINGS
```

> **Note:** This permission is permanent across reboots and app updates as long as you do not uninstall the app. The permission banner automatically disappears once granted.

---

## 📂 Project Structure

```text
pocket-rig/
├── app/
│   ├── build.gradle.kts                         # AGP 9.5.1, Compose, Glance & Release Signing config
│   ├── proguard-rules.pro                       # R8 keep rules for Glance ActionCallbacks
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/dev/pocketrig/
│       │   │   ├── PocketRigApp.kt              # Application entrypoint initializing AppContainer
│       │   │   ├── MainActivity.kt              # Edge-to-edge ComponentActivity & shortcut host
│       │   │   ├── di/
│       │   │   │   └── AppContainer.kt          # Clean DI container & ViewModelProvider.Factory
│       │   │   ├── domain/
│       │   │   │   ├── model/
│       │   │   │   │   ├── RigProfile.kt        # POCKET_SAFE, DESK_RIG, QA_INSPECTOR
│       │   │   │   │   ├── RigSectionTab.kt     # WORKSTATION, INSPECTOR, MOTION
│       │   │   │   │   └── RigState.kt          # Immutable domain state & scale logic
│       │   │   │   ├── repository/
│       │   │   │   │   └── PocketRigRepository.kt
│       │   │   │   └── usecase/
│       │   │   │       ├── ObserveRigStateUseCase.kt
│       │   │   │       ├── SwitchRigProfileUseCase.kt
│       │   │   │       ├── UpdateWorkstationUseCase.kt
│       │   │   │       ├── UpdateQaInspectorUseCase.kt
│       │   │   │       ├── UpdateMotionScaleUseCase.kt
│       │   │   │       └── GrantPermissionUseCase.kt
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   │   └── RigPreferencesDataSource.kt
│       │   │   │   ├── system/
│       │   │   │   │   ├── SystemSettingsDataSource.kt
│       │   │   │   │   └── PermissionGranterDataSource.kt
│       │   │   │   └── repository/
│       │   │   │       └── PocketRigRepositoryImpl.kt
│       │   │   ├── presentation/
│       │   │   │   ├── mvi/
│       │   │   │   │   ├── PocketRigContract.kt # PocketRigUiState, PocketRigIntent, PocketRigEffect
│       │   │   │   │   └── PocketRigViewModel.kt
│       │   │   │   ├── components/
│       │   │   │   │   ├── MinimalTopBar.kt
│       │   │   │   │   ├── MinimalHeroCard.kt
│       │   │   │   │   └── MinimalControlRows.kt
│       │   │   │   ├── screen/
│       │   │   │   │   └── PocketRigScreen.kt
│       │   │   │   └── theme/
│       │   │   │       ├── Color.kt
│       │   │   │       ├── Type.kt
│       │   │   │       └── Theme.kt
│       │   │   ├── service/
│       │   │   │   ├── ScaleGuardJobService.kt
│       │   │   │   ├── AutoRevertJobService.kt
│       │   │   │   ├── BootReceiver.kt
│       │   │   │   ├── UsbDisconnectReceiver.kt
│       │   │   │   ├── DevModeTileService.kt
│       │   │   │   ├── ProfileCycleTileService.kt
│       │   │   │   └── SurfaceSyncNotifier.kt
│       │   │   └── widget/
│       │   │       └── PocketRigAppWidget.kt
│       │   └── res/
│       │       ├── drawable/                    # Minimal Adaptive Icon layers & Quick Settings tile icon
│       │       ├── mipmap-anydpi-v26/           # Adaptive launcher icon XMLs
│       │       ├── values/                      # Strings & widget dimensions
│       │       └── xml/                         # Launcher shortcuts & Glance widget provider metadata
│       └── test/java/dev/pocketrig/
│           └── PocketRigMviTest.kt              # Unit tests for MVI contract, profiles & scale logic
├── gradle/
│   └── libs.versions.toml                       # Gradle Version Catalog
├── keystore/
│   └── pocketrig-release.jks                    # Release signing keystore
├── keystore.properties                          # Local release signing credentials (gitignored)
├── build.gradle.kts
└── settings.gradle.kts
```
