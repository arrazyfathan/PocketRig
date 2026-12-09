# AGENTS.md — Pocket Rig Development Guidelines

This document defines the architecture, design system, platform invariants, and code quality standards for **Pocket Rig** (`com.arrazyfathan.pocketrig`). All automated agents and contributors working in this repository must follow these rules.

---

## 1. Project Identity & Toolchain

- **App Name:** Pocket Rig
- **Package / `applicationId` / Namespace:** `com.arrazyfathan.pocketrig`
- **Core Stack:** Kotlin `2.5.0` · Coroutines `1.11.0` · Jetpack Compose (`Compose BOM 2026.12.00`) · Material 3 Expressive (`1.5.0`) · Haze `2.2.0` · Jetpack Glance `1.2.0` · Koin `4.2.2`
- **Build Tooling:** Gradle `9.9.3` · AGP `9.5.3` · `minSdk = 26` · `compileSdk = 37.2` · `targetSdk = 37` · Java 17 bytecode (`JDK 21` on CI)
- **Privacy & Network Scope (Single APK):** Pocket Rig has **zero analytics SDKs, zero crash telemetry, zero third-party tracking, and zero remote VPN servers**. `android.permission.INTERNET` is used **strictly** for (1) optional GitHub Releases update checks (`arrazyfathan/PocketRig`, paired with `REQUEST_INSTALL_PACKAGES` for SHA-256-verified APK downloads) and (2) local on-device `VpnService` loopback socket forwarding via Pocket Rig's pure Kotlin/JVM user-space TUN engine (`service/network/`) when the per-app Network Throttler is active. All other device-control features (including the Offline / Timeout blackhole simulator) remain 100% offline.

---

## 2. Architecture & MVI Rules

Pocket Rig follows **Clean Architecture + MVI**:

```text
domain/        -> Pure models, repository interfaces, and use cases (zero Compose/UI imports)
data/          -> SharedPreferences (direct-boot), SystemSettings, PermissionGranter, RepositoryImpl
di/            -> Koin 4 Kotlin DSL modules (KoinModules.kt)
presentation/  -> MVI Contract, ViewModel, Compose screens, components, and theme tokens
service/       -> Quick Settings TileServices, JobServices, BroadcastReceivers, AppIconManager, SurfaceSyncNotifier
widget/        -> Jetpack Glance AppWidgets & ActionCallbacks
```

### MVI Contract Invariants
- **Single UI State:** `StateFlow<PocketRigUiState>` exposed from `PocketRigViewModel`.
- **Single Intent Entrypoint:** `PocketRigViewModel.onIntent(PocketRigIntent)`. Decompose intent handling into focused private methods (`handleWorkstationAndMotionIntent`, `handleAppearanceAndSystemIntent`, etc.) to keep cyclomatic complexity below Detekt's threshold (`18`).
- **One-Shot Effects:** Use `Channel<PocketRigEffect>(Channel.BUFFERED).receiveAsFlow()` for toasts, clipboard copies, permission intents, and widget/tile pin requests.
- **Compose Effect Safety:** Always wrap lambda parameters referenced inside `LaunchedEffect` / `DisposableEffect` with `rememberUpdatedState(...)` (enforced by Compose Detekt rule `LambdaParameterInRestartableEffect`).

---

## 3. Dependency Injection (Koin 4 Kotlin DSL)

- **Use Koin 4 Kotlin DSL only** (`app/src/main/java/com/arrazyfathan/pocketrig/di/KoinModules.kt`). Do **not** introduce Hilt, KAPT, KSP DI processors, or manual singleton containers.
- Organize definitions by layer:
  - `dataModule`: data sources and `single<PocketRigRepository>`
  - `domainModule`: use cases (`factoryOf(...)`)
  - `presentationModule`: ViewModels (`viewModelOf(...)`)
  - `pocketRigAppModule`: aggregates all modules via `includes(...)`
- **Android Entrypoints:**
  - In `MainActivity`, use idiomatic Koin delegates (`by viewModel()`, `by inject()`).
  - In framework entrypoints that may execute during Direct Boot or cold background wakes (`BootReceiver`, `UsbDisconnectReceiver`, `DevModeTileService`, `ProfileCycleTileService`, `ScaleGuardJobService`, `AutoRevertJobService`, Glance widgets & `ActionCallback`s), resolve dependencies via `PocketRigKoin.get<T>(context)` so Koin is guaranteed initialized.
- **Verification:** Whenever bindings or constructors change, ensure `KoinModulesVerificationTest` (`pocketRigAppModule.verify(...)`) continues to pass.

---

## 4. Design System & UI Rules

### Color Themes & Palette Tokens
- **Single Source of Truth (`Color.kt`) — Zero Hardcoded Color Hex:** `app/src/main/java/com/arrazyfathan/pocketrig/presentation/theme/Color.kt` is the **only** Kotlin file allowed to contain raw `Color(0x...)` hex literals. Whenever adding a new color, generate a clear, descriptive token name and place it in `Color.kt` (under Shared Surfaces/Chrome, Shared Status/Accents, or Theme Palette Primitives) instead of writing `Color(0x...)` inline in `Theme.kt`, UI components, or Glance widgets. Compose built-ins (`Color.White`, `Color.Black`, `Color.Transparent`) and `.copy(alpha = ...)` on named tokens remain permitted.
- All 9 themes (`Cobalt`, `Midnight`, `Sky`, `Obsidian`, `Ceramic`, `Emerald`, `Sunset`, `Violet`, `Cyber Cyan`) are defined in `RigColorTheme.kt` and mapped in `Theme.kt` (`paletteForTheme`) using named primitives from `Color.kt`.
- **Always read theme-reactive colors from `LocalRigPalette.current`** (`canvasTop/Mid/Bottom`, `primaryAccent`, `onPrimaryAccent`, `onCanvasPrimary`, `onCanvasSecondary`, `sheetBg`, `sheetInk`, `sheetInkMuted`, `switchActiveTrack`, etc.).
- Verify contrast across **both** light canvases (`Ceramic`, `palette.isLightCanvas == true`) and dark canvases (`Obsidian`, `Midnight`, `Emerald`, `Cyber Cyan`, `palette.isDark == true`).
- **App Theme vs. App Icon Separation:** Switching `colorTheme` must apply instantaneously without restarting the app. Only `appIconTheme` triggers `AppIconManager` (`<activity-alias>` toggles), which carries a clear restart notice in `ThemePickerBottomSheet.kt`.

### Typography & String Resources
- Bundled variable TTFs in `app/src/main/res/font/`:
  - **Gabarito** (`gabarito_variable.ttf`): headings, display metrics, emphasized titles/labels.
  - **Geist** (`geist_variable.ttf`): regular/medium UI body copy.
  - **Geist Mono** (`geist_mono_variable.ttf` / `MonoTelemetryStyle`): telemetry chips, animation scales, version labels, ADB commands, and timer chips.
- **No Hardcoded User-Facing Strings:** Put all UI copy, accessibility labels, toast messages, widget/tile labels, and `<plurals>` in `app/src/main/res/values/strings.xml`. Use `stringResource(...)` / `pluralStringResource(...)` in Compose, `UiText` + `RigStringMappers.kt` in `PocketRigViewModel` (keeping `domain/` and ViewModels free of `Context`), and `androidx.glance.LocalContext.current.getString(...)` in Glance widgets.

### Icons
- Add new UI icons to the handcrafted 24dp vector catalog in `presentation/components/RigIcons.kt` (`2f` rounded stroke, `StrokeCap.Round`, `StrokeJoin.Round`).
- Do **not** add `material-icons-extended` (keeps the release APK compact).

### Haze 2.2.0 Blur, Liquid Glass & Performance Surface Modes
- **Configurable Surface Effects (`RigSurfaceEffect`, `RigSurfacePreset`, `LocalRigSurfaceEffects`):** Users can pick **Liquid Glass** (`haze-glass`), **Regular Blur** (`haze-blur`), or **Material Solid** (authentic Material 3 Expressive surfaces with zero runtime blur/shader passes) via 1-tap presets (`Performance`, `Balanced`, `All Blur`, `Max Glass`) or independently per surface (`Bottom Nav`, `Toasts`, `Cards`, `Top Bar`) in `ThemePickerBottomSheet.kt`. Fresh installs default to `Balanced` (`Bottom Nav = Liquid Glass`, `Top Bar = Blur`, `Toasts = Blur`, `Cards = Material`).
- **`hazeSource` Gating (`PocketRigScreen.kt`):** Only attach `Modifier.hazeSource(hazeState)` when `rig.surfaceEffects.requiresFeedHazeSource == true`; setting all overlay surfaces to `Material` bypasses offscreen layer capture completely.
- **Shared Frosted Liquid Glass Style (`HazeGlassComponents.kt`):** Both floating bars and glass toasts share `rememberFrostedLiquidGlassStyle` (`GlassStyle.regular`, `18.dp` optical blur, subtle refraction, prismatic rim highlight, dark/light adaptive tint, dark ink `RigLiquidGlassDarkInk` from `Color.kt`) and `rememberFrostedBlurStyle` (`HazeBlurStyle`, `18.dp` Gaussian blur).
- **Top App Bar (`MinimalTopBar.kt`):** Edge-to-edge behind the status bar supporting `haze-glass`, `haze-blur`, and solid Material 3 `palette.canvasTop` fading in smoothly on scroll, preserving white status bar icon contrast and `palette.onCanvasPrimary` legibility on all 9 themes.
- **Bottom Navigation Bar (`HazeGlassComponents.kt`):** Compact (`widthIn(max = 316.dp)`) floating capsule supporting `haze-glass`, `haze-blur`, and elevated Material 3 solid capsule modes with a spring-gliding indicator pill and horizontal drag scrubbing across tabs.

### Interactive Components & Notifications
- **Toggle Switches (`GoClubSwitch`):** Default to `palette.switchActiveTrack` with automatic luminance-aware thumb contrast, crisp 1dp border, and ON `|` indicator.
- **Stacked Toasts (`RigToastStackHost`):** Use `PocketRigEffect.ShowToast(title, description, tone)` instead of Material `SnackbarHost`. Backed by `Modifier.hazeGlassContainer` (`haze-glass 2.2.0`) with shared `rememberFrostedLiquidGlassStyle(ContinuousRoundedCornerShape(22.dp))` so stacked toasts fuse optically and liquid-separate on expand. Supports `RigToastPosition.TOP` / `RigToastPosition.BOTTOM`, stacked depth, tap-to-expand, and momentum-based swipe-to-dismiss.
  - **Compose Safety Rules:**
    - Never pass an underdamped `animateDpAsState` directly into `Modifier.padding(...)` — springs can overshoot below `0.dp` and throw `IllegalArgumentException: Padding must be non-negative`. Use `Spring.DampingRatioNoBouncy` + `.coerceAtLeast(0.dp)` or `heightIn(min = ...)`.
    - Never include `isDismissing` as a restart key in an auto-dismiss `LaunchedEffect`, or setting `isDismissing = true` will cancel its own exit animation and `onDismiss()`.
    - Use `Modifier.offset { ... }` + measured `onSizeChanged` heights for stacked/expanded cards so hit-testing matches visual layout bounds.

### Native Splash Screen
- Every `RigColorTheme` must define a matching `Theme.PocketRig.Splash.<Theme>` style in both `res/values/themes.xml` and `res/values-v31/themes.xml` (setting both `android:windowSplashScreenBackground` and `windowSplashScreenBackground`) and be mapped in `RigColorTheme.splashThemeRes()`.
- `MainActivity.onCreate()` must call `setTheme(initialTheme.splashThemeRes())` **before** `installSplashScreen()` and invoke `splashScreen.setSplashScreenTheme(...)` on API 33+.

---

## 5. Widgets, Quick Settings & Android System Rules

- **Jetpack Glance Widgets (`PocketRigAppWidget.kt`, `PocketRigCircleWidget.kt`):**
  - Always collect `repository.stateFlow.collectAsState(initial = ...)` **inside** `provideContent { ... }` so `updateAll()` recomposes with fresh state.
  - Always use `goAsync()` in `GlanceAppWidgetReceiver.onReceive(...)` for asynchronous widget updates and register `com.arrazyfathan.pocketrig.action.REFRESH_WIDGET` in `AndroidManifest.xml`.
- **Widget Picker Previews (`res/layout/widget_preview_*.xml`):**
  - `android:previewLayout` inflates via `RemoteViews`. **Never use plain `<View>` elements** (Android rejects them and displays `"Couldn't add widget."`). Use `<ImageView android:src="@drawable/..." android:contentDescription="@null" />` and standard `@RemoteView` layouts only.
- **Quick Settings Tiles (`DevModeTileService.kt`, `ProfileCycleTileService.kt`):**
  - Override both `onTileAdded()` and `onStartListening()`, keep `label` & `subtitle` concise (zero truncation on 2×1 tiles), set `stateDescription` (API 30+) and `contentDescription`, and retain `android.service.quicksettings.TOGGLEABLE_TILE` metadata in `AndroidManifest.xml`.
- **System Settings Writes (`SystemSettingsDataSource.kt`):**
  - `Settings.Global` flags (`development_settings_enabled`, `adb_enabled`, `adb_wifi_enabled`, animation scales, `debug.force_rtl`) require `WRITE_SECURE_SETTINGS`.
  - `Settings.System` flags (`show_touches`, `pointer_location`, `font_scale`) require `WRITE_SETTINGS` (`Settings.System.canWrite(context)`), with `su -c` root fallback and graceful Developer Options fallback when OEM Android 10+ builds restrict writes.
- **Cross-Surface Sync:** Any state mutation in `PocketRigRepositoryImpl` must call `SurfaceSyncNotifier.notifyAll(context)` so both Glance widgets and both Quick Settings tiles stay synchronized.

---

## 6. Code Quality, Versioning & CI/CD

### Local Commands
```bash
# Auto-format all Kotlin & Gradle (.kts) files via Spotless (ktlint + .editorconfig)
./gradlew formatCode

# Full verification: Spotless check + Detekt (with Compose rules) + Android Lint + Unit Tests
./gradlew qualityCheck
```

### Static Analysis Version Alignment
- Keep `dev.detekt` (`2.0.0-alpha.6`) binary-aligned with `io.nlopez.compose.rules:detekt` (`0.6.8`) in `gradle/libs.versions.toml` — upgrading one without checking the other's `detekt-api` version via `./gradlew :app:dependencies --configuration detektPlugins` can break Detekt at runtime.
- Do not introduce a `detekt-baseline.xml`; fix violations cleanly or tune pragmatic rules in `config/detekt/detekt.yml`.

### Semantic Versioning & Releases
- `version.properties` is the single source of truth (`VERSION_MAJOR`, `VERSION_MINOR`, `VERSION_PATCH`, optional `VERSION_PRERELEASE`).
- `versionCode` is deterministically derived in `app/build.gradle.kts` as `MAJOR * 10000 + MINOR * 100 + PATCH`.
- **Mandatory Release Notes on Every Release:** Whenever creating a new release (`vMAJOR.MINOR.PATCH[-prerelease]`), you **MUST** always generate a handcrafted markdown release notes file at `release-notes/vX.Y.Z.md` summarizing highlights, new features, fixes, and quality/test updates from the commits since the previous tag, include it in the `build(release): bump version to X.Y.Z` commit alongside `version.properties` (and `README.md`), and only then create and push the `vX.Y.Z` tag. `.github/workflows/release.yml` automatically uses `release-notes/vX.Y.Z.md` as the GitHub Release description alongside the signed `PocketRig-vX.Y.Z.apk` and `.sha256` checksum.
- `.github/workflows/ci.yml` runs `./gradlew qualityCheck` on every push and pull request to `main`.

---

## 7. Conventional Commit Messages

The following rules adapt the [Conventional Commit Messages cheatsheet by Bengt Brodersen](https://gist.github.com/qoomon/5dfcdf8eec66a051ecd85625518cfd13) (MIT licensed) and follow the [Conventional Commits specification](https://www.conventionalcommits.org/).

### Format

```text
<type>(<optional scope>)<optional !>: <description> (#<optional issue>)

<optional body>

<optional footer>
```

```sh
git commit -m "<type>(<optional scope>): <description> (#<issue>)" \
    -m "<optional body>" \
    -m "<optional footer>"
```

Separate subject, body, and footer with blank lines. Initial commit: `chore: init`. Preserve default Git merge subjects (`Merge branch '<branch name>'`) and revert subjects (`Revert "<reverted commit subject line>"`).

### Types

| Type | Use for |
| --- | --- |
| `feat` | Add, adjust, or remove API/UI features. |
| `fix` | Fix an API/UI bug introduced by a preceding feature. |
| `refactor` | Rewrite or restructure code without changing API/UI behavior. |
| `perf` | A refactor specifically improving performance. |
| `style` | Whitespace, formatting, or other code-style changes without behavior changes. |
| `test` | Add missing tests or correct existing tests. |
| `docs` | Documentation-only changes. |
| `build` | Build tools, dependencies, project versions, or other build components. |
| `ops` | Infrastructure, deployment, CI/CD, backups, monitoring, or recovery. |
| `chore` | Maintenance such as initialization or `.gitignore` changes. |

### Scope, Description, and Body

- **Scope** is optional and provides context. Prefer the affected layer or feature: `workstation`, `inspector`, `motion`, `widgets`, `tiles`, `theme`, `di`, `i18n`, `ci`, or `release`. These are examples, not an enforced allowlist. Do not use issue identifiers as scopes.
- **Description** is mandatory. Use imperative present tense: `add`, `change`, or `fix`; not `added` or `changes`. Think "this commit will …". Start with a lowercase letter and do not end with a period.
- **Issue Reference (`(#<issue>)`)**: Whenever a commit is related to a GitHub issue, append `(#<issue>)` at the end of the subject line (for example, `feat(inspector): add lifecycle and ANR stress controls (#1)`).
- **Body** is optional. Explain the motivation and how behavior changes from the previous implementation. Use imperative present tense for change instructions.
- **Footer** is optional except for breaking changes. Closing keywords belong here when a commit completes an issue, for example `Closes #1` or `Fixes #456`.

### Breaking Changes

A breaking change must include `!` immediately before the subject colon, for example `feat(prefs)!: replace legacy preference schema`. Include a footer beginning with `BREAKING CHANGE:` and explain the impact and required migration. For one line, put a space after the marker; for a multiline explanation, put two newlines after it.

```text
feat(prefs)!: replace saved theme key format

Store canonical RigColorTheme keys instead of legacy integer indices

BREAKING CHANGE: reset saved theme preferences or migrate existing keys on startup
```

Apply the major/minor/patch release rules in the Semantic Versioning section above.

### Examples

```text
feat(inspector): add lifecycle and ANR stress controls (#1)
feat(widgets): add minimal circular profile cycle widget
feat(motion): add custom auto-return duration sheet
fix(toasts): prevent negative padding during stack spring animation
fix(tiles): update quick settings state description on tile added (#12)
perf(theme): avoid redundant haze blur style allocations
build: update Gradle and Kotlin dependencies
build(release): bump version to 1.2.0
refactor(i18n): migrate hardcoded strings to XML resources
style: format Kotlin sources with Spotless
test(di): verify Koin application module graph
docs: add Pocket Rig development guidelines
ops(ci): run qualityCheck workflow on main pull requests
chore: update gitignore
```

### Optional Hook Enforcement

[git-conventional-commits](https://github.com/qoomon/git-conventional-commits) can validate messages through a local `commit-msg` hook and help determine versions/changelogs. A server-side `pre-receive` hook can reject invalid incoming commits on a server you control; it does not enforce local commits merely by being placed in this checkout.

Hooks are not installed by this document. Any validator added later must accept every type listed above, optional scopes, the `!` breaking-change marker, and the default merge/revert formats. The abbreviated regex in the cheatsheet omits some of those valid cases and should not be copied unchanged.
