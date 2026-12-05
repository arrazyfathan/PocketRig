package com.arrazyfathan.pocketrig.presentation.screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.glance.layout.Spacer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arrazyfathan.pocketrig.BuildConfig
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigSectionTab
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.model.RigToastPosition
import com.arrazyfathan.pocketrig.presentation.components.CustomAutoRevertBottomSheet
import com.arrazyfathan.pocketrig.presentation.components.GoCobaltGlassCard
import com.arrazyfathan.pocketrig.presentation.components.GoDashedDivider
import com.arrazyfathan.pocketrig.presentation.components.GoFloatingWhiteNavBar
import com.arrazyfathan.pocketrig.presentation.components.GoGlassActionRow
import com.arrazyfathan.pocketrig.presentation.components.GoGlassControlRow
import com.arrazyfathan.pocketrig.presentation.components.GoOffWhiteDeckCard
import com.arrazyfathan.pocketrig.presentation.components.GoSteppedBarGauge
import com.arrazyfathan.pocketrig.presentation.components.GoWhitePillButton
import com.arrazyfathan.pocketrig.presentation.components.MinimalHeroCard
import com.arrazyfathan.pocketrig.presentation.components.MinimalPermissionBanner
import com.arrazyfathan.pocketrig.presentation.components.MinimalTopBar
import com.arrazyfathan.pocketrig.presentation.components.RigIcons
import com.arrazyfathan.pocketrig.presentation.components.RigToastController
import com.arrazyfathan.pocketrig.presentation.components.RigToastStackHost
import com.arrazyfathan.pocketrig.presentation.components.ThemePickerBottomSheet
import com.arrazyfathan.pocketrig.presentation.components.rememberRigToastController
import com.arrazyfathan.pocketrig.presentation.mvi.PocketRigEffect
import com.arrazyfathan.pocketrig.presentation.mvi.PocketRigIntent
import com.arrazyfathan.pocketrig.presentation.mvi.PocketRigUiState
import com.arrazyfathan.pocketrig.presentation.mvi.PocketRigViewModel
import com.arrazyfathan.pocketrig.presentation.mvi.QuickTileType
import com.arrazyfathan.pocketrig.presentation.mvi.WidgetPinType
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import com.arrazyfathan.pocketrig.presentation.theme.PocketRigTheme
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun PocketRigRoute(
    viewModel: PocketRigViewModel,
    onRequestQuickTile: (QuickTileType) -> Unit,
    onRequestPinWidget: (WidgetPinType) -> Unit,
    onOpenWriteSettings: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val toastController = rememberRigToastController()
    val context = LocalContext.current
    val latestOnRequestQuickTile by rememberUpdatedState(onRequestQuickTile)
    val latestOnRequestPinWidget by rememberUpdatedState(onRequestPinWidget)
    val latestOnOpenWriteSettings by rememberUpdatedState(onOpenWriteSettings)
    val latestOnOpenDeveloperOptions by rememberUpdatedState(onOpenDeveloperOptions)
    val latestOnNavigateToHome by rememberUpdatedState(onNavigateToHome)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is PocketRigEffect.ShowToast -> {
                    toastController.show(
                        title = effect.title,
                        description = effect.description,
                        tone = effect.tone
                    )
                }

                is PocketRigEffect.CopyToClipboard -> {
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    clipboard?.setPrimaryClip(ClipData.newPlainText(effect.label, effect.text))
                }

                PocketRigEffect.NavigateToHome -> {
                    latestOnNavigateToHome()
                }

                is PocketRigEffect.PromptAddQuickTile -> {
                    latestOnRequestQuickTile(effect.type)
                }

                is PocketRigEffect.PromptPinWidget -> {
                    latestOnRequestPinWidget(effect.type)
                }

                PocketRigEffect.LaunchWriteSettingsScreen -> {
                    latestOnOpenWriteSettings()
                }

                PocketRigEffect.LaunchDeveloperOptions -> {
                    latestOnOpenDeveloperOptions()
                }
            }
        }
    }

    PocketRigScreen(
        state = state,
        onIntent = viewModel::onIntent,
        toastController = toastController,
        modifier = modifier
    )
}

@Composable
fun PocketRigScreen(
    state: PocketRigUiState,
    onIntent: (PocketRigIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastController: RigToastController = rememberRigToastController()
) {
    val palette = LocalRigPalette.current
    val haptics = LocalHapticFeedback.current
    val hazeState = rememberHazeState()
    val listState = rememberLazyListState()
    var showThemePicker by remember { mutableStateOf(false) }
    var showCustomAutoRevertSheet by remember { mutableStateOf(false) }
    val rig = state.rig

    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 10
        }
    }

    fun dispatch(intent: PocketRigIntent, strongHaptic: Boolean = false) {
        haptics.performHapticFeedback(
            if (strongHaptic) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
        )
        onIntent(intent)
    }

    val canvasBrush =
        Brush.verticalGradient(
            colorStops =
                arrayOf(
                    0.0f to palette.canvasTop,
                    0.48f to palette.canvasMid,
                    1.0f to palette.canvasBottom
                )
        )

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Edge-to-Edge Live Haze Source Layer
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState)
                    .background(canvasBrush)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        start = 18.dp,
                        top = statusBarTop + 66.dp,
                        end = 18.dp,
                        bottom = navBarBottom + 116.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (!rig.hasPermission) {
                    item(key = "permission_banner") {
                        MinimalPermissionBanner(
                            isShizukuInstalled = rig.isShizukuInstalled,
                            onAttemptAutoGrant = { dispatch(PocketRigIntent.AttemptAutoGrant, true) },
                            onCopyAdbCommand = { dispatch(PocketRigIntent.CopyAdbCommand) }
                        )
                    }
                }

                item(key = "hero_card") {
                    MinimalHeroCard(
                        rig = rig,
                        autoRevertOptions = state.autoRevertOptions,
                        onSelectProfile = { dispatch(PocketRigIntent.SelectProfile(it), true) },
                        onSafeExitToHome = { dispatch(PocketRigIntent.SafeExitToHome, true) },
                        onToggleUsbAdb = { dispatch(PocketRigIntent.SetUsbDebugging(it)) },
                        onOpenMotionTab = { dispatch(PocketRigIntent.SelectTab(RigSectionTab.MOTION)) },
                        onOpenInspectorTab = {
                            dispatch(PocketRigIntent.SelectTab(RigSectionTab.INSPECTOR))
                        },
                        onCopyWirelessIp = { dispatch(PocketRigIntent.CopyWirelessAdbCommand) },
                        onSelectAutoRevertMinutes = {
                            dispatch(PocketRigIntent.SelectAutoRevertMinutes(it))
                        },
                        onOpenCustomAutoRevert = { showCustomAutoRevertSheet = true }
                    )
                }

                item(key = "active_section_content") {
                    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                    AnimatedContent(
                        targetState = state.selectedTab,
                        transitionSpec = {
                            fadeIn(effectsSpec) togetherWith fadeOut(effectsSpec)
                        },
                        label = "sectionContent"
                    ) { tab ->
                        when (tab) {
                            RigSectionTab.WORKSTATION -> {
                                WorkstationTabContent(
                                    rig = rig,
                                    canRequestTiles = state.canRequestQuickSettingsTile,
                                    onIntent = { dispatch(it) }
                                )
                            }

                            RigSectionTab.INSPECTOR -> {
                                InspectorTabContent(
                                    rig = rig,
                                    fontScalePresets = state.fontScalePresets,
                                    onIntent = { dispatch(it) }
                                )
                            }

                            RigSectionTab.MOTION -> {
                                MotionTabContent(
                                    rig = rig,
                                    availableScales = state.availableScales,
                                    onIntent = { dispatch(it) }
                                )
                            }
                        }
                    }
                }

                item(key = "home_attribution_footer") {
                    Spacer(modifier = Modifier.height(54.dp))
                    HomeAttributionFooter(
                        versionName = BuildConfig.VERSION_NAME,
                        modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
                    )
                }
            }
        }

        // 2. Real Haze-Blurred Edge-to-Edge Top App Bar
        MinimalTopBar(
            hazeState = hazeState,
            isScrolled = isScrolled,
            activeProfile = rig.activeProfile,
            isDarkTheme = rig.isDarkTheme,
            onOpenThemePicker = { showThemePicker = true },
            onToggleDarkTheme = { dispatch(PocketRigIntent.SetDarkTheme(it), true) },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // 3. Balanced Solid White Floating Bottom Navigation Bar with Glass Selected Pill
        GoFloatingWhiteNavBar(
            hazeState = hazeState,
            selectedTab = state.selectedTab,
            onSelectTab = { dispatch(PocketRigIntent.SelectTab(it)) },
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp)
        )

        // 4. Custom Stacked Swipe-to-Dismiss Toast Notifications (Top or Bottom)
        val toastModifier = when (rig.toastPosition) {
            RigToastPosition.TOP ->
                Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 24.dp, start = 18.dp, end = 18.dp)

            RigToastPosition.BOTTOM ->
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 96.dp, start = 18.dp, end = 18.dp)
        }
        RigToastStackHost(
            controller = toastController,
            position = rig.toastPosition,
            modifier = toastModifier
        )

        // 5. Appearance Sheet (Separate App Theme, Toast Position & App Icon)
        if (showThemePicker) {
            ThemePickerBottomSheet(
                selectedColorTheme = rig.colorTheme,
                selectedAppIconTheme = rig.appIconTheme,
                selectedToastPosition = rig.toastPosition,
                isDynamicColor = rig.isDynamicColor,
                supportsDynamicColor = state.supportsDynamicColor,
                onSelectColorTheme = { theme ->
                    dispatch(PocketRigIntent.SelectColorTheme(theme), true)
                },
                onSelectAppIconTheme = { theme ->
                    dispatch(PocketRigIntent.SelectAppIconTheme(theme), true)
                },
                onSelectToastPosition = { position ->
                    dispatch(PocketRigIntent.SelectToastPosition(position), true)
                },
                onToggleDynamicColor = { enabled ->
                    dispatch(PocketRigIntent.SetDynamicColor(enabled), true)
                },
                onDismiss = { showThemePicker = false }
            )
        }

        // 6. Custom Auto-Return Timer Bottom Sheet
        if (showCustomAutoRevertSheet) {
            CustomAutoRevertBottomSheet(
                currentMinutes = rig.autoRevertMinutes,
                onConfirmMinutes = { minutes ->
                    dispatch(PocketRigIntent.SelectAutoRevertMinutes(minutes), true)
                    showCustomAutoRevertSheet = false
                },
                onDismiss = { showCustomAutoRevertSheet = false }
            )
        }
    }
}

@Composable
private fun WorkstationTabContent(
    rig: RigState,
    canRequestTiles: Boolean,
    onIntent: (PocketRigIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Developer & USB Controls",
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = palette.onCanvasPrimary
        )

        GoCobaltGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                GoGlassControlRow(
                    title = "Developer Options",
                    subtitle = "Turn this off before opening banking, payment, or work apps",
                    checked = rig.isDevOptionsEnabled,
                    onCheckedChange = { onIntent(PocketRigIntent.SetDeveloperOptions(it)) },
                    icon = RigIcons.Code
                )
                GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                GoGlassControlRow(
                    title = "USB Debugging (ADB)",
                    subtitle = "Allow Android Studio to install builds and read Logcat over USB",
                    checked = rig.isUsbDebuggingEnabled,
                    onCheckedChange = { onIntent(PocketRigIntent.SetUsbDebugging(it)) },
                    icon = RigIcons.Usb
                )
                GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                GoGlassControlRow(
                    title = "Wireless Debugging",
                    subtitle =
                        if (rig.localIpAddress != null) {
                            "Connected on Wi-Fi: adb connect ${rig.localIpAddress}:<port>"
                        } else {
                            "Deploy and debug over Wi-Fi without plugging in a USB cable"
                        },
                    checked = rig.isWirelessDebuggingEnabled,
                    onCheckedChange = { onIntent(PocketRigIntent.SetWirelessDebugging(it)) },
                    icon = RigIcons.Wifi,
                    isMonospaceSubtitle = rig.localIpAddress != null,
                    secondaryActionLabel = if (rig.localIpAddress != null) "Copy ADB IP" else null,
                    onSecondaryActionClick =
                        if (rig.localIpAddress != null) {
                            { onIntent(PocketRigIntent.CopyWirelessAdbCommand) }
                        } else {
                            null
                        }
                )
                GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                GoGlassControlRow(
                    title = "Keep Screen Awake While Charging",
                    subtitle = "Stops your screen from sleeping at your desk. Turns off in Pocket Safe.",
                    checked = rig.isStayAwakeEnabled,
                    onCheckedChange = { onIntent(PocketRigIntent.SetStayAwake(it)) },
                    icon = RigIcons.Bolt
                )
            }
        }

        Text(
            text = "Automatic Safeguards",
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = palette.onCanvasPrimary
        )

        GoCobaltGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                GoGlassControlRow(
                    title = "Return to Pocket Safe on USB Unplug",
                    subtitle = "Automatically hides Developer Options when you unplug your phone",
                    checked = rig.isRevertOnUsbUnplugEnabled,
                    onCheckedChange = { onIntent(PocketRigIntent.SetRevertOnUsbUnplug(it)) },
                    icon = RigIcons.ShieldLock
                )
                GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                GoGlassControlRow(
                    title = "Restore ADB & Stay Awake in Desk Rig",
                    subtitle = "Automatically re-enables USB Debugging and Stay Awake when switching to Desk Rig",
                    checked = rig.isRestoreAdbEnabled && rig.isAutoStayAwakeEnabled,
                    onCheckedChange = {
                        onIntent(PocketRigIntent.SetRestoreAdb(it))
                        onIntent(PocketRigIntent.SetAutoStayAwake(it))
                    },
                    icon = RigIcons.AutoRestore
                )
            }
        }

        // Dedicated Shortcuts Section: Home Screen Widget + Quick Settings Tiles
        Text(
            text = "Home Screen & Quick Settings",
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = palette.onCanvasPrimary
        )

        GoCobaltGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                GoGlassActionRow(
                    title = "Add Switcher Widget (4×2)",
                    subtitle = "3-mode pill switcher and animation speed button on your home screen",
                    actionLabel = "Add",
                    icon = RigIcons.WidgetGrid,
                    onClick = { onIntent(PocketRigIntent.RequestPinWidget(WidgetPinType.SWITCHER)) }
                )
                GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                GoGlassActionRow(
                    title = "Add Minimal Circle Widget (2×2)",
                    subtitle = "Compact circular button — tap to cycle Pocket Safe, Desk Rig & QA",
                    actionLabel = "Add",
                    icon = RigIcons.CircleWidget,
                    onClick = { onIntent(PocketRigIntent.RequestPinWidget(WidgetPinType.CIRCLE)) }
                )

                if (canRequestTiles) {
                    GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                    GoGlassActionRow(
                        title = "Quick Settings: Pocket / Desk Toggle",
                        subtitle = "Switch between Pocket Safe and Desk Rig from your notification shade",
                        actionLabel = "Add Tile",
                        icon = RigIcons.QuickTileToggle,
                        onClick = {
                            onIntent(PocketRigIntent.RequestQuickTile(QuickTileType.MODE_SWITCH))
                        }
                    )
                    GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                    GoGlassActionRow(
                        title = "Quick Settings: Profile Cycle Tile",
                        subtitle = "Tap to cycle Pocket Safe → Desk Rig → QA Inspector from Quick Settings",
                        actionLabel = "Add Tile",
                        icon = RigIcons.CycleModes,
                        onClick = {
                            onIntent(PocketRigIntent.RequestQuickTile(QuickTileType.PROFILE_CYCLE))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun InspectorTabContent(
    rig: RigState,
    fontScalePresets: List<Float>,
    onIntent: (PocketRigIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val hasActiveQaFlags =
        rig.isShowTapsEnabled ||
            rig.isPointerLocationEnabled ||
            rig.isForceRtlEnabled ||
            abs(rig.fontScale - 1.0f) >= 0.03f

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!rig.hasWriteSettingsPermission) {
            GoCobaltGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                GoGlassActionRow(
                    title = "Allow Modify System Settings",
                    subtitle = "Required once by Android for Touch Taps, Pointer Coordinates " +
                        "& Text Size (no PC needed)",
                    actionLabel = "Allow",
                    icon = RigIcons.PermissionKey,
                    onClick = { onIntent(PocketRigIntent.OpenWriteSettingsPermission) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Visual Debug Overlays",
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = palette.onCanvasPrimary
            )

            if (hasActiveQaFlags) {
                Box(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.controlIconBg)
                            .clickable { onIntent(PocketRigIntent.ResetQaOverlays) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Reset All",
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = palette.onCanvasPrimary
                    )
                }
            }
        }

        GoCobaltGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                GoGlassControlRow(
                    title = "Show Touch Taps",
                    subtitle = "Displays a dot wherever you tap — ideal for demo videos and bug reports",
                    checked = rig.isShowTapsEnabled,
                    onCheckedChange = { onIntent(PocketRigIntent.SetShowTaps(it)) },
                    icon = RigIcons.TouchTap,
                    activeSwitchColor = palette.tangerine
                )
                GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                GoGlassControlRow(
                    title = "Pointer Coordinates Overlay",
                    subtitle = "Shows live X/Y touch coordinates, crosshairs, and swipe paths on screen",
                    checked = rig.isPointerLocationEnabled,
                    onCheckedChange = { onIntent(PocketRigIntent.SetPointerLocation(it)) },
                    icon = RigIcons.Crosshair,
                    activeSwitchColor = palette.tangerine
                )
                GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                GoGlassControlRow(
                    title = "Force Right-to-Left (RTL) Layout",
                    subtitle = "Mirrors every screen layout to test Arabic, Hebrew, and RTL localization",
                    checked = rig.isForceRtlEnabled,
                    onCheckedChange = { onIntent(PocketRigIntent.SetForceRtl(it)) },
                    icon = RigIcons.RtlMirror,
                    activeSwitchColor = palette.tangerine
                )
            }
        }

        GoOffWhiteDeckCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp)
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${rig.fontScale}x",
                            style = MaterialTheme.typography.displayLargeEmphasized,
                            color = palette.sheetInk
                        )
                        Text(
                            text = "Test how apps adapt to larger or smaller system text sizes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.sheetInkMuted
                        )
                    }

                    GoWhitePillButton(
                        onClick = { onIntent(PocketRigIntent.SelectFontScale(1.0f)) }
                    ) {
                        Text(
                            text = "Reset 1.0x",
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = palette.sheetInk
                        )
                    }
                }

                val selectedIndex =
                    fontScalePresets
                        .indexOfFirst { abs(it - rig.fontScale) < 0.03f }
                        .let { if (it >= 0) it else 1 }

                GoSteppedBarGauge(
                    items = fontScalePresets,
                    selectedIndex = selectedIndex,
                    labelOf = { "${it}x" },
                    onSelect = { onIntent(PocketRigIntent.SelectFontScale(it)) },
                    activeColor = palette.sheetInk
                )
            }
        }
    }
}

@Composable
private fun MotionTabContent(
    rig: RigState,
    availableScales: List<Float>,
    onIntent: (PocketRigIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val isSlowMo = rig.targetScale > 1.0f
    val speedTag =
        when {
            rig.targetScale == 0.0f -> "Instant"
            rig.targetScale < 1.0f -> "Snappy"
            rig.targetScale == 1.0f -> "Default"
            else -> "Slow-Mo"
        }

    var previewToggled by remember { mutableStateOf(false) }
    val previewDurationMs = (420 * rig.targetScale).roundToInt().coerceIn(1, 3000)
    val previewProgress by animateFloatAsState(
        targetValue = if (previewToggled) 1f else 0f,
        animationSpec = tween(durationMillis = previewDurationMs, easing = FastOutSlowInEasing),
        label = "goMotionPreview"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "System Animation Speed",
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = palette.onCanvasPrimary
        )

        GoOffWhiteDeckCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp)
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${rig.targetScale}x",
                                style = MaterialTheme.typography.displayLargeEmphasized,
                                color = if (isSlowMo) palette.tangerine else palette.sheetInk
                            )
                            Box(
                                modifier =
                                    Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(
                                            if (isSlowMo) {
                                                palette.tangerine.copy(alpha = 0.16f)
                                            } else {
                                                palette.sheetTrack.copy(alpha = 0.7f)
                                            }
                                        ).padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = speedTag,
                                    style = MaterialTheme.typography.labelMediumEmphasized,
                                    color = if (isSlowMo) palette.tangerine else palette.sheetInk
                                )
                            }
                        }
                        Text(
                            text = "Tap any bar below: 0.5x feels snappier, 2x–5x slows transitions down for QA",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.sheetInkMuted
                        )
                    }

                    GoWhitePillButton(
                        onClick = { previewToggled = !previewToggled }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = RigIcons.Play,
                                contentDescription = "Test animation speed",
                                tint = palette.sheetInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Test (${previewDurationMs}ms)",
                                style = MonoTelemetryStyle,
                                color = palette.sheetInk
                            )
                        }
                    }
                }

                val selectedIdx =
                    if (rig.isPerChannelScaleEnabled) {
                        -1
                    } else {
                        availableScales.indexOfFirst { abs(it - rig.targetScale) < 0.001f }
                    }

                GoSteppedBarGauge(
                    items = availableScales,
                    selectedIndex = selectedIdx,
                    labelOf = {
                        when (it) {
                            0.0f -> "0x"
                            0.25f -> ".25"
                            0.5f -> ".5x"
                            1.0f -> "1x"
                            2.0f -> "2x"
                            5.0f -> "5x"
                            else -> "${it}x"
                        }
                    },
                    onSelect = { onIntent(PocketRigIntent.SelectAnimationScale(it)) },
                    activeColor = if (isSlowMo) palette.tangerine else palette.sheetInk
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Tap the bar below to preview current speed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.sheetInkMuted
                    )
                    Canvas(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(18.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { previewToggled = !previewToggled }
                    ) {
                        val h = size.height
                        val corner = CornerRadius(h / 2f, h / 2f)
                        drawRoundRect(
                            color = palette.sheetTrack,
                            size = Size(size.width, h),
                            cornerRadius = corner
                        )
                        val knobW = 54.dp.toPx()
                        val leftX = (size.width - knobW) * previewProgress
                        drawRoundRect(
                            color = if (isSlowMo) palette.tangerine else palette.primaryAccent,
                            topLeft = Offset(leftX, 0f),
                            size = Size(knobW, h),
                            cornerRadius = corner
                        )
                    }
                }
            }
        }

        GoCobaltGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                GoGlassControlRow(
                    title = "Keep Speed Locked in Pocket Safe",
                    subtitle = "Prevents Android from resetting your preferred animation speed " +
                        "back to 1.0x when Developer Options turns off",
                    checked = rig.isAutoLockEnabled,
                    onCheckedChange = { onIntent(PocketRigIntent.SetAutoLockScale(it)) },
                    icon = RigIcons.Lock
                )
                GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                GoGlassControlRow(
                    title = "Adjust Channels Independently",
                    subtitle = "Set Window, Transition, and Animator animation speeds separately",
                    checked = rig.isPerChannelScaleEnabled,
                    onCheckedChange = { onIntent(PocketRigIntent.SetPerChannelScaleEnabled(it)) },
                    icon = RigIcons.Sliders
                )
            }
        }

        val fastSpatial = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
        AnimatedVisibility(
            visible = rig.isPerChannelScaleEnabled,
            enter = expandVertically(fastSpatial),
            exit = shrinkVertically(fastSpatial)
        ) {
            GoCobaltGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MinimalChannelSlider(
                        label = "Window Animation Scale",
                        value = rig.targetWindowScale,
                        onValueChange = { win ->
                            onIntent(
                                PocketRigIntent.UpdateChannelScales(
                                    windowScale = win,
                                    transitionScale = rig.targetTransitionScale,
                                    animatorScale = rig.targetAnimatorScale
                                )
                            )
                        }
                    )
                    MinimalChannelSlider(
                        label = "Transition Animation Scale",
                        value = rig.targetTransitionScale,
                        onValueChange = { trans ->
                            onIntent(
                                PocketRigIntent.UpdateChannelScales(
                                    windowScale = rig.targetWindowScale,
                                    transitionScale = trans,
                                    animatorScale = rig.targetAnimatorScale
                                )
                            )
                        }
                    )
                    MinimalChannelSlider(
                        label = "Animator Duration Scale",
                        value = rig.targetAnimatorScale,
                        onValueChange = { anim ->
                            onIntent(
                                PocketRigIntent.UpdateChannelScales(
                                    windowScale = rig.targetWindowScale,
                                    transitionScale = rig.targetTransitionScale,
                                    animatorScale = anim
                                )
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MinimalChannelSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = palette.onCanvasSecondary
            )
            Text(
                text = "${value}x",
                style = MonoTelemetryStyle,
                color = palette.onCanvasPrimary
            )
        }
        Slider(
            value = value,
            onValueChange = { raw ->
                val snapped = ((raw * 20f).roundToInt() / 20f).coerceIn(0f, 2.0f)
                onValueChange(snapped)
            },
            valueRange = 0f..2.0f,
            steps = 39,
            colors =
                SliderDefaults.colors(
                    thumbColor = palette.onCanvasPrimary,
                    activeTrackColor = palette.acidLime,
                    inactiveTrackColor = palette.switchInactiveTrack
                )
        )
    }
}

private const val GITHUB_REPO_URL = "https://github.com/arrazyfathan/PocketRig"

@Composable
private fun HomeAttributionFooter(versionName: String, modifier: Modifier = Modifier) {
    val palette = LocalRigPalette.current
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Pocket Rig v$versionName",
            style = MonoTelemetryStyle,
            color = palette.onCanvasSecondary
        )

        Text(
            text = "Built by Ar Razy Fathan Rabbani",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onCanvasSecondary.copy(alpha = 0.88f)
        )

        Row(
            modifier =
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.controlIconBg)
                    .clickable {
                        runCatching {
                            val intent =
                                Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_REPO_URL)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            context.startActivity(intent)
                        }
                    }.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = RigIcons.GitHub,
                contentDescription = "GitHub repository",
                tint = palette.onCanvasPrimary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "GitHub",
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = palette.onCanvasPrimary
            )
            Icon(
                imageVector = RigIcons.ArrowUpRight,
                contentDescription = null,
                tint = palette.onCanvasSecondary,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "Pocket Rig Cobalt")
@Composable
private fun PocketRigCobaltPreview() {
    PocketRigTheme(colorTheme = RigColorTheme.COBALT) {
        PocketRigScreen(
            state =
                PocketRigUiState(
                    rig =
                        RigState(
                            hasPermission = true,
                            colorTheme = RigColorTheme.COBALT,
                            activeProfile = RigProfile.POCKET_SAFE
                        ),
                    selectedTab = RigSectionTab.WORKSTATION
                ),
            onIntent = {}
        )
    }
}

@Preview(showBackground = true, name = "Pocket Rig Emerald")
@Composable
private fun PocketRigEmeraldPreview() {
    PocketRigTheme(colorTheme = RigColorTheme.EMERALD) {
        PocketRigScreen(
            state =
                PocketRigUiState(
                    rig =
                        RigState(
                            hasPermission = true,
                            colorTheme = RigColorTheme.EMERALD,
                            activeProfile = RigProfile.DESK_RIG,
                            isDevOptionsEnabled = true,
                            isUsbDebuggingEnabled = true,
                            isStayAwakeEnabled = true,
                            localIpAddress = "192.168.1.42"
                        ),
                    selectedTab = RigSectionTab.MOTION
                ),
            onIntent = {}
        )
    }
}
