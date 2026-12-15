package com.arrazyfathan.pocketrig.presentation.screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arrazyfathan.pocketrig.BuildConfig
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.DeviceTelemetry
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigColorVisionMode
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigSectionTab
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.model.RigToastPosition
import com.arrazyfathan.pocketrig.presentation.adaptive.LocalRigAdaptiveInfo
import com.arrazyfathan.pocketrig.presentation.adaptive.PreviewFormFactors
import com.arrazyfathan.pocketrig.presentation.adaptive.RigAdaptiveInfo
import com.arrazyfathan.pocketrig.presentation.adaptive.RigAdaptiveMaxContentWidth
import com.arrazyfathan.pocketrig.presentation.adaptive.RigHingeOrientation
import com.arrazyfathan.pocketrig.presentation.adaptive.RigLayoutMode
import com.arrazyfathan.pocketrig.presentation.adaptive.RigVerticalNavRailWidth
import com.arrazyfathan.pocketrig.presentation.adaptive.computeHorizontalHingeSplit
import com.arrazyfathan.pocketrig.presentation.adaptive.computeVerticalHingeSplit
import com.arrazyfathan.pocketrig.presentation.adaptive.rememberRigAdaptiveInfo
import com.arrazyfathan.pocketrig.presentation.components.AppUpdateBottomSheet
import com.arrazyfathan.pocketrig.presentation.components.CustomAutoRevertBottomSheet
import com.arrazyfathan.pocketrig.presentation.components.CustomNetworkThrottleBottomSheet
import com.arrazyfathan.pocketrig.presentation.components.DeviceTelemetryCard
import com.arrazyfathan.pocketrig.presentation.components.GoCobaltGlassCard
import com.arrazyfathan.pocketrig.presentation.components.GoDashedDivider
import com.arrazyfathan.pocketrig.presentation.components.GoFloatingVerticalNavRail
import com.arrazyfathan.pocketrig.presentation.components.GoFloatingWhiteNavBar
import com.arrazyfathan.pocketrig.presentation.components.GoGlassActionRow
import com.arrazyfathan.pocketrig.presentation.components.GoGlassControlRow
import com.arrazyfathan.pocketrig.presentation.components.GoOffWhiteDeckCard
import com.arrazyfathan.pocketrig.presentation.components.GoSteppedBarGauge
import com.arrazyfathan.pocketrig.presentation.components.GoWhitePillButton
import com.arrazyfathan.pocketrig.presentation.components.MinimalHeroCard
import com.arrazyfathan.pocketrig.presentation.components.MinimalPermissionBanner
import com.arrazyfathan.pocketrig.presentation.components.MinimalTopBar
import com.arrazyfathan.pocketrig.presentation.components.MinimalUpdateBanner
import com.arrazyfathan.pocketrig.presentation.components.NetworkQaSection
import com.arrazyfathan.pocketrig.presentation.components.RigIcons
import com.arrazyfathan.pocketrig.presentation.components.RigToastController
import com.arrazyfathan.pocketrig.presentation.components.RigToastStackHost
import com.arrazyfathan.pocketrig.presentation.components.TargetAppPickerBottomSheet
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
import com.arrazyfathan.pocketrig.presentation.util.descRes
import com.arrazyfathan.pocketrig.presentation.util.labelRes
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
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
    onRequestVpnConsent: () -> Unit,
    onRequestNotificationPermission: (Boolean) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onNavigateToHome: () -> Unit,
    onInstallApk: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val toastController = rememberRigToastController()
    val context = LocalContext.current
    val latestOnRequestQuickTile by rememberUpdatedState(onRequestQuickTile)
    val latestOnRequestPinWidget by rememberUpdatedState(onRequestPinWidget)
    val latestOnOpenWriteSettings by rememberUpdatedState(onOpenWriteSettings)
    val latestOnOpenDeveloperOptions by rememberUpdatedState(onOpenDeveloperOptions)
    val latestOnRequestVpnConsent by rememberUpdatedState(onRequestVpnConsent)
    val latestOnRequestNotificationPermission by rememberUpdatedState(onRequestNotificationPermission)
    val latestOnOpenNotificationSettings by rememberUpdatedState(onOpenNotificationSettings)
    val latestOnNavigateToHome by rememberUpdatedState(onNavigateToHome)
    val latestOnInstallApk by rememberUpdatedState(onInstallApk)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is PocketRigEffect.ShowToast -> {
                    toastController.show(
                        title = effect.title.resolve(context),
                        description = effect.description.resolve(context),
                        tone = effect.tone
                    )
                }

                is PocketRigEffect.CopyToClipboard -> {
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    clipboard?.setPrimaryClip(
                        ClipData.newPlainText(effect.label.resolve(context), effect.text.resolve(context))
                    )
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

                PocketRigEffect.RequestVpnConsent -> {
                    latestOnRequestVpnConsent()
                }

                is PocketRigEffect.RequestNotificationPermission -> {
                    latestOnRequestNotificationPermission(effect.continueOfflineStart)
                }

                PocketRigEffect.LaunchNotificationSettings -> {
                    latestOnOpenNotificationSettings()
                }

                is PocketRigEffect.InstallApk -> {
                    latestOnInstallApk(effect.apkFilePath)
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
    val adaptiveInfo = rememberRigAdaptiveInfo()
    val compactListState = rememberLazyListState()
    val leftPaneListState = rememberLazyListState()
    val rightPaneListState = rememberLazyListState()
    var showThemePicker by rememberSaveable { mutableStateOf(false) }
    var showCustomAutoRevertSheet by rememberSaveable { mutableStateOf(false) }
    var motionPreviewToggled by rememberSaveable { mutableStateOf(false) }
    val rig = state.rig

    val isScrolled by remember(adaptiveInfo.layoutMode) {
        derivedStateOf {
            when (adaptiveInfo.layoutMode) {
                RigLayoutMode.COMPACT, RigLayoutMode.BENTO ->
                    compactListState.firstVisibleItemIndex > 0 ||
                        compactListState.firstVisibleItemScrollOffset > 10

                RigLayoutMode.TWO_PANE ->
                    leftPaneListState.firstVisibleItemIndex > 0 ||
                        leftPaneListState.firstVisibleItemScrollOffset > 10 ||
                        rightPaneListState.firstVisibleItemIndex > 0 ||
                        rightPaneListState.firstVisibleItemScrollOffset > 10

                RigLayoutMode.TABLETOP ->
                    leftPaneListState.firstVisibleItemIndex > 0 ||
                        leftPaneListState.firstVisibleItemScrollOffset > 10
            }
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
    val requiresFeedHaze = rig.surfaceEffects.requiresFeedHazeSource

    CompositionLocalProvider(LocalRigAdaptiveInfo provides adaptiveInfo) {
        Box(modifier = modifier.fillMaxSize()) {
            // 1. Edge-to-Edge Live Haze Source Layer (bypassed completely when all overlays use Material Solid)
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .then(if (requiresFeedHaze) Modifier.hazeSource(hazeState) else Modifier)
                        .background(canvasBrush)
            ) {
                when (adaptiveInfo.layoutMode) {
                    RigLayoutMode.COMPACT -> {
                        CompactPocketRigBody(
                            state = state,
                            listState = compactListState,
                            statusBarTop = statusBarTop,
                            navBarBottom = navBarBottom,
                            motionPreviewToggled = motionPreviewToggled,
                            onToggleMotionPreview = { motionPreviewToggled = !motionPreviewToggled },
                            onOpenCustomAutoRevert = { showCustomAutoRevertSheet = true },
                            onDispatch = ::dispatch
                        )
                    }

                    RigLayoutMode.BENTO -> {
                        BentoExpandedPocketRigBody(
                            state = state,
                            listState = compactListState,
                            statusBarTop = statusBarTop,
                            navBarBottom = navBarBottom,
                            motionPreviewToggled = motionPreviewToggled,
                            onToggleMotionPreview = { motionPreviewToggled = !motionPreviewToggled },
                            onOpenCustomAutoRevert = { showCustomAutoRevertSheet = true },
                            onDispatch = ::dispatch
                        )
                    }

                    RigLayoutMode.TWO_PANE -> {
                        TwoPanePocketRigBody(
                            state = state,
                            adaptiveInfo = adaptiveInfo,
                            leftListState = leftPaneListState,
                            rightListState = rightPaneListState,
                            statusBarTop = statusBarTop,
                            navBarBottom = navBarBottom,
                            motionPreviewToggled = motionPreviewToggled,
                            onToggleMotionPreview = { motionPreviewToggled = !motionPreviewToggled },
                            onOpenCustomAutoRevert = { showCustomAutoRevertSheet = true },
                            onDispatch = ::dispatch
                        )
                    }

                    RigLayoutMode.TABLETOP -> {
                        TabletopPocketRigBody(
                            state = state,
                            adaptiveInfo = adaptiveInfo,
                            topListState = leftPaneListState,
                            bottomListState = rightPaneListState,
                            statusBarTop = statusBarTop,
                            navBarBottom = navBarBottom,
                            motionPreviewToggled = motionPreviewToggled,
                            onToggleMotionPreview = { motionPreviewToggled = !motionPreviewToggled },
                            onOpenCustomAutoRevert = { showCustomAutoRevertSheet = true },
                            onDispatch = ::dispatch
                        )
                    }
                }
            }

            // 2. Edge-to-Edge Theme-Tinted Frosted Liquid Glass Top App Bar
            MinimalTopBar(
                hazeState = hazeState,
                isScrolled = isScrolled,
                activeProfile = rig.activeProfile,
                isDarkTheme = rig.isDarkTheme,
                onOpenThemePicker = { showThemePicker = true },
                onToggleDarkTheme = { dispatch(PocketRigIntent.SetDarkTheme(it), true) },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // 3. Adaptive Navigation Chrome: Floating Vertical Rail on Bento/Book, Floating Bottom Capsule otherwise
            if (adaptiveInfo.usesVerticalNavRail) {
                GoFloatingVerticalNavRail(
                    hazeState = hazeState,
                    selectedTab = state.selectedTab,
                    onSelectTab = { dispatch(PocketRigIntent.SelectTab(it)) },
                    modifier =
                        Modifier
                            .align(Alignment.CenterStart)
                            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Start))
                            .navigationBarsPadding()
                            .padding(start = 14.dp)
                )
            } else {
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
            }

            // 4. Custom Stacked Swipe-to-Dismiss Toast Notifications (Top or Bottom)
            val toastStartPadding = if (adaptiveInfo.usesVerticalNavRail) {
                RigVerticalNavRailWidth + 24.dp
            } else {
                18.dp
            }
            val toastBottomPadding = if (adaptiveInfo.usesVerticalNavRail) {
                24.dp
            } else {
                96.dp
            }
            val toastModifier = when (rig.toastPosition) {
                RigToastPosition.TOP ->
                    Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 24.dp, start = toastStartPadding, end = 18.dp)

                RigToastPosition.BOTTOM ->
                    Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = toastBottomPadding, start = toastStartPadding, end = 18.dp)
            }
            RigToastStackHost(
                hazeState = hazeState,
                controller = toastController,
                position = rig.toastPosition,
                modifier = toastModifier
            )

            // 5. Appearance Sheet (App Theme, Surface Effects & App Icon)
            if (showThemePicker) {
                ThemePickerBottomSheet(
                    selectedColorTheme = rig.colorTheme,
                    selectedAppIconTheme = rig.appIconTheme,
                    selectedToastPosition = rig.toastPosition,
                    surfaceEffects = rig.surfaceEffects,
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
                    onSelectSurfacePreset = { preset ->
                        dispatch(PocketRigIntent.SelectSurfacePreset(preset), true)
                    },
                    onSetSurfaceEffect = { target, effect ->
                        dispatch(PocketRigIntent.SetSurfaceEffect(target, effect))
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

            // 7. In-App Update Bottom Sheet (direct APK download + auto-install)
            val sheetUpdate = state.update.availableUpdate
            if (sheetUpdate != null && state.update.isSheetVisible) {
                AppUpdateBottomSheet(
                    currentVersionName = BuildConfig.VERSION_NAME,
                    update = sheetUpdate,
                    downloadState = state.update.downloadState,
                    onStartDownload = { dispatch(PocketRigIntent.StartUpdateDownload, true) },
                    onCancelDownload = { dispatch(PocketRigIntent.CancelUpdateDownload) },
                    onInstallNow = { dispatch(PocketRigIntent.InstallDownloadedUpdate, true) },
                    onDismiss = { dispatch(PocketRigIntent.DismissUpdateSheet) }
                )
            }

            // 8. Target App Picker Bottom Sheet (Per-App Offline / Timeout Simulator)
            if (state.networkQa.isAppPickerVisible) {
                TargetAppPickerBottomSheet(
                    installedApps = state.networkQa.installedApps,
                    selectedPackages = rig.targetNetworkPackages,
                    recentPackages = rig.recentNetworkPackages,
                    isLoading = state.networkQa.isLoadingApps,
                    onTogglePackage = { pkg ->
                        dispatch(PocketRigIntent.ToggleTargetNetworkPackage(pkg))
                    },
                    onClearAll = { dispatch(PocketRigIntent.ClearTargetNetworkPackages) },
                    onDismiss = { dispatch(PocketRigIntent.DismissTargetAppPicker) }
                )
            }

            // 9. Custom Network Throttler Bottom Sheet
            if (state.networkQa.isCustomThrottleSheetVisible) {
                CustomNetworkThrottleBottomSheet(
                    currentConfig = rig.customNetworkThrottle,
                    onApply = { config ->
                        dispatch(PocketRigIntent.SaveCustomNetworkThrottle(config = config, activate = false), true)
                    },
                    onDismiss = { dispatch(PocketRigIntent.DismissCustomNetworkThrottle) }
                )
            }
        }
    }
}

@Composable
private fun CompactPocketRigBody(
    state: PocketRigUiState,
    listState: LazyListState,
    statusBarTop: Dp,
    navBarBottom: Dp,
    motionPreviewToggled: Boolean,
    onToggleMotionPreview: () -> Unit,
    onOpenCustomAutoRevert: () -> Unit,
    onDispatch: (PocketRigIntent, Boolean) -> Unit
) {
    val rig = state.rig
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding =
            PaddingValues(
                start = 18.dp,
                top = statusBarTop + 80.dp,
                end = 18.dp,
                bottom = navBarBottom + 116.dp
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!rig.hasPermission) {
            item(key = "permission_banner") {
                MinimalPermissionBanner(
                    isShizukuInstalled = rig.isShizukuInstalled,
                    onAttemptAutoGrant = { onDispatch(PocketRigIntent.AttemptAutoGrant, true) },
                    onCopyAdbCommand = { onDispatch(PocketRigIntent.CopyAdbCommand, false) }
                )
            }
        }

        val bannerUpdate = state.update.availableUpdate
        if (bannerUpdate != null && state.update.isBannerVisible) {
            item(key = "update_banner") {
                MinimalUpdateBanner(
                    update = bannerUpdate,
                    downloadState = state.update.downloadState,
                    onOpenSheet = { onDispatch(PocketRigIntent.OpenUpdateSheet, false) },
                    onInstallNow = { onDispatch(PocketRigIntent.InstallDownloadedUpdate, true) }
                )
            }
        }

        item(key = "hero_card") {
            PocketRigHeroSection(
                state = state,
                onOpenCustomAutoRevert = onOpenCustomAutoRevert,
                onDispatch = onDispatch
            )
        }

        item(key = "active_section_content") {
            ActiveTabSectionContent(
                state = state,
                motionPreviewToggled = motionPreviewToggled,
                onToggleMotionPreview = onToggleMotionPreview,
                onDispatch = onDispatch
            )
        }

        item(key = "home_attribution_footer") {
            Spacer(modifier = Modifier.height(54.dp))
            HomeAttributionFooter(
                versionName = BuildConfig.VERSION_NAME,
                isCheckingUpdates = state.update.isChecking,
                onCheckUpdates = { onDispatch(PocketRigIntent.CheckForUpdates(userInitiated = true), false) },
                modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
            )
        }
    }
}

@Composable
private fun BentoExpandedPocketRigBody(
    state: PocketRigUiState,
    listState: LazyListState,
    statusBarTop: Dp,
    navBarBottom: Dp,
    motionPreviewToggled: Boolean,
    onToggleMotionPreview: () -> Unit,
    onOpenCustomAutoRevert: () -> Unit,
    onDispatch: (PocketRigIntent, Boolean) -> Unit
) {
    val rig = state.rig
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
            .padding(start = RigVerticalNavRailWidth + 24.dp, end = 18.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = RigAdaptiveMaxContentWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                top = statusBarTop + 76.dp,
                bottom = navBarBottom + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (!rig.hasPermission) {
                item(key = "bento_permission_banner") {
                    MinimalPermissionBanner(
                        isShizukuInstalled = rig.isShizukuInstalled,
                        onAttemptAutoGrant = { onDispatch(PocketRigIntent.AttemptAutoGrant, true) },
                        onCopyAdbCommand = { onDispatch(PocketRigIntent.CopyAdbCommand, false) }
                    )
                }
            }

            val bannerUpdate = state.update.availableUpdate
            if (bannerUpdate != null && state.update.isBannerVisible) {
                item(key = "bento_update_banner") {
                    MinimalUpdateBanner(
                        update = bannerUpdate,
                        downloadState = state.update.downloadState,
                        onOpenSheet = { onDispatch(PocketRigIntent.OpenUpdateSheet, false) },
                        onInstallNow = { onDispatch(PocketRigIntent.InstallDownloadedUpdate, true) }
                    )
                }
            }

            item(key = "bento_hero_card") {
                PocketRigHeroSection(
                    state = state,
                    onOpenCustomAutoRevert = onOpenCustomAutoRevert,
                    onDispatch = onDispatch
                )
            }

            item(key = "bento_active_section_content") {
                ActiveTabSectionContent(
                    state = state,
                    motionPreviewToggled = motionPreviewToggled,
                    onToggleMotionPreview = onToggleMotionPreview,
                    onDispatch = onDispatch,
                    isTwoColumn = true
                )
            }

            item(key = "bento_attribution_footer") {
                Spacer(modifier = Modifier.height(24.dp))
                HomeAttributionFooter(
                    versionName = BuildConfig.VERSION_NAME,
                    isCheckingUpdates = state.update.isChecking,
                    onCheckUpdates = {
                        onDispatch(PocketRigIntent.CheckForUpdates(userInitiated = true), false)
                    },
                    modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun TwoPanePocketRigBody(
    state: PocketRigUiState,
    adaptiveInfo: RigAdaptiveInfo,
    leftListState: LazyListState,
    rightListState: LazyListState,
    statusBarTop: Dp,
    navBarBottom: Dp,
    motionPreviewToggled: Boolean,
    onToggleMotionPreview: () -> Unit,
    onOpenCustomAutoRevert: () -> Unit,
    onDispatch: (PocketRigIntent, Boolean) -> Unit
) {
    val rig = state.rig
    val density = LocalDensity.current
    var containerWidthPx by remember { mutableIntStateOf(0) }
    var localHingeLeftPx by remember { mutableStateOf<Float?>(null) }
    var localHingeRightPx by remember { mutableStateOf<Float?>(null) }
    val verticalHinge = adaptiveInfo.hingeBounds?.takeIf {
        it.orientation == RigHingeOrientation.VERTICAL && (it.isHalfOpened || it.isSeparating)
    }

    val minPaneWidthPx = with(density) { 236.dp.roundToPx() }
    val hingeClearancePx = with(density) { 10.dp.roundToPx() }
    val defaultGutterPx = with(density) { 18.dp.roundToPx() }

    val split = remember(
        containerWidthPx,
        localHingeLeftPx,
        localHingeRightPx,
        minPaneWidthPx,
        hingeClearancePx,
        defaultGutterPx
    ) {
        computeVerticalHingeSplit(
            containerWidthPx = containerWidthPx,
            localHingeLeftPx = localHingeLeftPx,
            localHingeRightPx = localHingeRightPx,
            minPaneWidthPx = minPaneWidthPx,
            hingeClearancePx = hingeClearancePx,
            defaultGutterPx = defaultGutterPx,
            defaultLeftFraction = 0.46f
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
            .padding(start = RigVerticalNavRailWidth + 24.dp, end = 18.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = RigAdaptiveMaxContentWidth)
                .fillMaxSize()
                .onGloballyPositioned { coordinates ->
                    containerWidthPx = coordinates.size.width
                    if (verticalHinge != null) {
                        localHingeLeftPx = coordinates.windowToLocal(
                            Offset(verticalHinge.leftPx.toFloat(), 0f)
                        ).x
                        localHingeRightPx = coordinates.windowToLocal(
                            Offset(verticalHinge.rightPx.toFloat(), 0f)
                        ).x
                    } else {
                        localHingeLeftPx = null
                        localHingeRightPx = null
                    }
                }
        ) {
            val leftWidthModifier = if (split.leftWidthPx > 0) {
                Modifier.width(with(density) { split.leftWidthPx.toDp() })
            } else {
                Modifier.weight(0.45f)
            }
            val rightWidthModifier = if (split.rightWidthPx > 0) {
                Modifier.width(with(density) { split.rightWidthPx.toDp() })
            } else {
                Modifier.weight(0.55f)
            }
            val gutterDp = if (split.gutterPx > 0) {
                with(density) { split.gutterPx.toDp() }
            } else {
                18.dp
            }

            // Left Sticky Pane: Banners + Hero Mode Switcher
            LazyColumn(
                state = leftListState,
                modifier = leftWidthModifier.fillMaxHeight(),
                contentPadding = PaddingValues(
                    top = statusBarTop + 80.dp,
                    bottom = navBarBottom + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (!rig.hasPermission) {
                    item(key = "left_permission_banner") {
                        MinimalPermissionBanner(
                            isShizukuInstalled = rig.isShizukuInstalled,
                            onAttemptAutoGrant = { onDispatch(PocketRigIntent.AttemptAutoGrant, true) },
                            onCopyAdbCommand = { onDispatch(PocketRigIntent.CopyAdbCommand, false) }
                        )
                    }
                }

                val bannerUpdate = state.update.availableUpdate
                if (bannerUpdate != null && state.update.isBannerVisible) {
                    item(key = "left_update_banner") {
                        MinimalUpdateBanner(
                            update = bannerUpdate,
                            downloadState = state.update.downloadState,
                            onOpenSheet = { onDispatch(PocketRigIntent.OpenUpdateSheet, false) },
                            onInstallNow = { onDispatch(PocketRigIntent.InstallDownloadedUpdate, true) }
                        )
                    }
                }

                item(key = "left_hero_card") {
                    PocketRigHeroSection(
                        state = state,
                        onOpenCustomAutoRevert = onOpenCustomAutoRevert,
                        onDispatch = onDispatch
                    )
                }
            }

            Spacer(modifier = Modifier.width(gutterDp))

            // Right Scrollable Pane: Active Section Controls + Footer
            LazyColumn(
                state = rightListState,
                modifier = rightWidthModifier.fillMaxHeight(),
                contentPadding = PaddingValues(
                    top = statusBarTop + 80.dp,
                    bottom = navBarBottom + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "right_active_section_content") {
                    ActiveTabSectionContent(
                        state = state,
                        motionPreviewToggled = motionPreviewToggled,
                        onToggleMotionPreview = onToggleMotionPreview,
                        onDispatch = onDispatch
                    )
                }

                item(key = "right_attribution_footer") {
                    Spacer(modifier = Modifier.height(24.dp))
                    HomeAttributionFooter(
                        versionName = BuildConfig.VERSION_NAME,
                        isCheckingUpdates = state.update.isChecking,
                        onCheckUpdates = {
                            onDispatch(PocketRigIntent.CheckForUpdates(userInitiated = true), false)
                        },
                        modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TabletopPocketRigBody(
    state: PocketRigUiState,
    adaptiveInfo: RigAdaptiveInfo,
    topListState: LazyListState,
    bottomListState: LazyListState,
    statusBarTop: Dp,
    navBarBottom: Dp,
    motionPreviewToggled: Boolean,
    onToggleMotionPreview: () -> Unit,
    onOpenCustomAutoRevert: () -> Unit,
    onDispatch: (PocketRigIntent, Boolean) -> Unit
) {
    val rig = state.rig
    val density = LocalDensity.current
    var containerHeightPx by remember { mutableIntStateOf(0) }
    var localHingeTopPx by remember { mutableStateOf<Float?>(null) }
    var localHingeBottomPx by remember { mutableStateOf<Float?>(null) }
    val horizontalHinge = adaptiveInfo.hingeBounds?.takeIf {
        it.orientation == RigHingeOrientation.HORIZONTAL
    }

    val minPaneHeightPx = with(density) { 180.dp.roundToPx() }
    val hingeClearancePx = with(density) { 8.dp.roundToPx() }

    val split = remember(
        containerHeightPx,
        localHingeTopPx,
        localHingeBottomPx,
        minPaneHeightPx,
        hingeClearancePx
    ) {
        computeHorizontalHingeSplit(
            containerHeightPx = containerHeightPx,
            localHingeTopPx = localHingeTopPx,
            localHingeBottomPx = localHingeBottomPx,
            minTopHeightPx = minPaneHeightPx,
            minBottomHeightPx = minPaneHeightPx,
            hingeClearancePx = hingeClearancePx
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
            .onGloballyPositioned { coordinates ->
                containerHeightPx = coordinates.size.height
                if (horizontalHinge != null) {
                    localHingeTopPx = coordinates.windowToLocal(
                        Offset(0f, horizontalHinge.topPx.toFloat())
                    ).y
                    localHingeBottomPx = coordinates.windowToLocal(
                        Offset(0f, horizontalHinge.bottomPx.toFloat())
                    ).y
                } else {
                    localHingeTopPx = null
                    localHingeBottomPx = null
                }
            }
    ) {
        if (split.topHeightPx > 0 && split.bottomHeightPx > 0) {
            val topHeightDp = with(density) { split.topHeightPx.toDp() }
            val bottomHeightDp = with(density) { split.bottomHeightPx.toDp() }

            // Top Upright Screen: Live Hero Mode Status & Motion Preview
            LazyColumn(
                state = topListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topHeightDp),
                contentPadding = PaddingValues(
                    start = 24.dp,
                    top = statusBarTop + 62.dp,
                    end = 24.dp,
                    bottom = 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!rig.hasPermission) {
                    item(key = "tabletop_permission_banner") {
                        MinimalPermissionBanner(
                            isShizukuInstalled = rig.isShizukuInstalled,
                            onAttemptAutoGrant = { onDispatch(PocketRigIntent.AttemptAutoGrant, true) },
                            onCopyAdbCommand = { onDispatch(PocketRigIntent.CopyAdbCommand, false) }
                        )
                    }
                }

                item(key = "tabletop_hero_card") {
                    PocketRigHeroSection(
                        state = state,
                        onOpenCustomAutoRevert = onOpenCustomAutoRevert,
                        onDispatch = onDispatch
                    )
                }

                if (state.selectedTab == RigSectionTab.MOTION) {
                    item(key = "tabletop_motion_preview") {
                        TabletopMotionPreviewStrip(
                            targetScale = rig.targetScale,
                            previewToggled = motionPreviewToggled,
                            onTogglePreview = onToggleMotionPreview
                        )
                    }
                }
            }

            // Bottom Flat Touch Deck: Scrollable Active Tab Controls
            LazyColumn(
                state = bottomListState,
                modifier = Modifier
                    .offset { IntOffset(x = 0, y = split.bottomOffsetPx) }
                    .fillMaxWidth()
                    .height(bottomHeightDp),
                contentPadding = PaddingValues(
                    start = 24.dp,
                    top = 12.dp,
                    end = 24.dp,
                    bottom = navBarBottom + 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "tabletop_active_section") {
                    ActiveTabSectionContent(
                        state = state,
                        motionPreviewToggled = motionPreviewToggled,
                        onToggleMotionPreview = onToggleMotionPreview,
                        onDispatch = onDispatch
                    )
                }

                item(key = "tabletop_attribution_footer") {
                    Spacer(modifier = Modifier.height(16.dp))
                    HomeAttributionFooter(
                        versionName = BuildConfig.VERSION_NAME,
                        isCheckingUpdates = state.update.isChecking,
                        onCheckUpdates = {
                            onDispatch(PocketRigIntent.CheckForUpdates(userInitiated = true), false)
                        },
                        modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PocketRigHeroSection(
    state: PocketRigUiState,
    onOpenCustomAutoRevert: () -> Unit,
    onDispatch: (PocketRigIntent, Boolean) -> Unit
) {
    MinimalHeroCard(
        rig = state.rig,
        autoRevertOptions = state.autoRevertOptions,
        onSelectProfile = { onDispatch(PocketRigIntent.SelectProfile(it), true) },
        onSafeExitToHome = { onDispatch(PocketRigIntent.SafeExitToHome, true) },
        onToggleUsbAdb = { onDispatch(PocketRigIntent.SetUsbDebugging(it), false) },
        onOpenMotionTab = { onDispatch(PocketRigIntent.SelectTab(RigSectionTab.MOTION), false) },
        onOpenInspectorTab = { onDispatch(PocketRigIntent.SelectTab(RigSectionTab.INSPECTOR), false) },
        onCopyWirelessIp = { onDispatch(PocketRigIntent.CopyWirelessAdbCommand, false) },
        onSelectAutoRevertMinutes = { onDispatch(PocketRigIntent.SelectAutoRevertMinutes(it), false) },
        onOpenCustomAutoRevert = onOpenCustomAutoRevert
    )
}

@Composable
private fun ActiveTabSectionContent(
    state: PocketRigUiState,
    motionPreviewToggled: Boolean,
    onToggleMotionPreview: () -> Unit,
    onDispatch: (PocketRigIntent, Boolean) -> Unit,
    isTwoColumn: Boolean = false
) {
    val rig = state.rig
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
                    onIntent = { onDispatch(it, false) },
                    isTwoColumn = isTwoColumn
                )
            }

            RigSectionTab.INSPECTOR -> {
                InspectorTabContent(
                    rig = rig,
                    canRequestTiles = state.canRequestQuickSettingsTile,
                    fontScalePresets = state.fontScalePresets,
                    supportsBoldText = state.supportsBoldText,
                    deviceTelemetry = state.deviceTelemetry,
                    onIntent = { onDispatch(it, false) },
                    isTwoColumn = isTwoColumn
                )
            }

            RigSectionTab.MOTION -> {
                MotionTabContent(
                    rig = rig,
                    availableScales = state.availableScales,
                    previewToggled = motionPreviewToggled,
                    onTogglePreview = onToggleMotionPreview,
                    onIntent = { onDispatch(it, false) },
                    isTwoColumn = isTwoColumn
                )
            }
        }
    }
}

@Composable
private fun BentoTwoColumnLayout(
    isTwoColumn: Boolean,
    leftColumn: @Composable ColumnScope.() -> Unit,
    rightColumn: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier
) {
    if (isTwoColumn) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = leftColumn
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = rightColumn
            )
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            leftColumn()
            rightColumn()
        }
    }
}

@Composable
private fun TabletopMotionPreviewStrip(
    targetScale: Float,
    previewToggled: Boolean,
    onTogglePreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val isSlowMo = targetScale > 1.0f
    val previewDurationMs = (420 * targetScale).roundToInt().coerceIn(1, 3000)
    val previewProgress by animateFloatAsState(
        targetValue = if (previewToggled) 1f else 0f,
        animationSpec = tween(durationMillis = previewDurationMs, easing = FastOutSlowInEasing),
        label = "tabletopMotionPreview"
    )

    GoOffWhiteDeckCard(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.common_scale_format, targetScale.toString()),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = if (isSlowMo) palette.tangerine else palette.sheetInk
                )
                Text(
                    text = stringResource(R.string.motion_test_button, previewDurationMs),
                    style = MonoTelemetryStyle,
                    color = palette.sheetInkMuted
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onTogglePreview)
            ) {
                val h = size.height
                val corner = CornerRadius(h / 2f, h / 2f)
                drawRoundRect(
                    color = palette.sheetTrack,
                    size = Size(size.width, h),
                    cornerRadius = corner
                )
                val knobW = 64.dp.toPx()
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

@Composable
private fun WorkstationTabContent(
    rig: RigState,
    canRequestTiles: Boolean,
    onIntent: (PocketRigIntent) -> Unit,
    modifier: Modifier = Modifier,
    isTwoColumn: Boolean = false
) {
    val palette = LocalRigPalette.current

    BentoTwoColumnLayout(
        isTwoColumn = isTwoColumn,
        modifier = modifier,
        leftColumn = {
            Text(
                text = stringResource(R.string.section_developer_controls),
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = palette.onCanvasPrimary
            )

            GoCobaltGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedCornerShape(26.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    GoGlassControlRow(
                        title = stringResource(R.string.control_dev_options_title),
                        subtitle = stringResource(R.string.control_dev_options_subtitle),
                        checked = rig.isDevOptionsEnabled,
                        onCheckedChange = { onIntent(PocketRigIntent.SetDeveloperOptions(it)) },
                        icon = RigIcons.Code
                    )
                    GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                    GoGlassControlRow(
                        title = stringResource(R.string.control_usb_adb_title),
                        subtitle = stringResource(R.string.control_usb_adb_subtitle),
                        checked = rig.isUsbDebuggingEnabled,
                        onCheckedChange = { onIntent(PocketRigIntent.SetUsbDebugging(it)) },
                        icon = RigIcons.Usb
                    )
                    GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                    GoGlassControlRow(
                        title = stringResource(R.string.control_wireless_adb_title),
                        subtitle =
                            if (rig.localIpAddress != null) {
                                stringResource(R.string.control_wireless_adb_subtitle_connected, rig.localIpAddress)
                            } else {
                                stringResource(R.string.control_wireless_adb_subtitle_default)
                            },
                        checked = rig.isWirelessDebuggingEnabled,
                        onCheckedChange = { onIntent(PocketRigIntent.SetWirelessDebugging(it)) },
                        icon = RigIcons.Wifi,
                        isMonospaceSubtitle = rig.localIpAddress != null,
                        secondaryActionLabel =
                            if (rig.localIpAddress != null) {
                                stringResource(R.string.control_wireless_adb_copy_action)
                            } else {
                                null
                            },
                        onSecondaryActionClick =
                            if (rig.localIpAddress != null) {
                                { onIntent(PocketRigIntent.CopyWirelessAdbCommand) }
                            } else {
                                null
                            }
                    )
                    GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                    GoGlassControlRow(
                        title = stringResource(R.string.control_stay_awake_title),
                        subtitle = stringResource(R.string.control_stay_awake_subtitle),
                        checked = rig.isStayAwakeEnabled,
                        onCheckedChange = { onIntent(PocketRigIntent.SetStayAwake(it)) },
                        icon = RigIcons.Bolt
                    )
                }
            }
        },
        rightColumn = {
            Text(
                text = stringResource(R.string.section_automatic_safeguards),
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = palette.onCanvasPrimary
            )

            GoCobaltGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedCornerShape(26.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    GoGlassControlRow(
                        title = stringResource(R.string.control_usb_unplug_title),
                        subtitle = stringResource(R.string.control_usb_unplug_subtitle),
                        checked = rig.isRevertOnUsbUnplugEnabled,
                        onCheckedChange = { onIntent(PocketRigIntent.SetRevertOnUsbUnplug(it)) },
                        icon = RigIcons.ShieldLock
                    )
                    GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                    GoGlassControlRow(
                        title = stringResource(R.string.control_restore_adb_title),
                        subtitle = stringResource(R.string.control_restore_adb_subtitle),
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
                text = stringResource(R.string.section_home_and_qs),
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = palette.onCanvasPrimary
            )

            GoCobaltGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedCornerShape(26.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    GoGlassActionRow(
                        title = stringResource(R.string.action_switcher_widget_title),
                        subtitle = stringResource(R.string.action_switcher_widget_subtitle),
                        actionLabel = stringResource(R.string.common_add),
                        icon = RigIcons.WidgetGrid,
                        onClick = { onIntent(PocketRigIntent.RequestPinWidget(WidgetPinType.SWITCHER)) }
                    )
                    GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                    GoGlassActionRow(
                        title = stringResource(R.string.action_circle_widget_title),
                        subtitle = stringResource(R.string.action_circle_widget_subtitle),
                        actionLabel = stringResource(R.string.common_add),
                        icon = RigIcons.CircleWidget,
                        onClick = { onIntent(PocketRigIntent.RequestPinWidget(WidgetPinType.CIRCLE)) }
                    )
                    GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                    GoGlassActionRow(
                        title = stringResource(R.string.action_network_widget_title),
                        subtitle = stringResource(R.string.action_network_widget_subtitle),
                        actionLabel = stringResource(R.string.common_add),
                        icon = RigIcons.NetworkWidget,
                        onClick = { onIntent(PocketRigIntent.RequestPinWidget(WidgetPinType.NETWORK_SIMULATION)) }
                    )

                    if (canRequestTiles) {
                        GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                        GoGlassActionRow(
                            title = stringResource(R.string.action_qs_toggle_title),
                            subtitle = stringResource(R.string.action_qs_toggle_subtitle),
                            actionLabel = stringResource(R.string.common_add_tile),
                            icon = RigIcons.QuickTileToggle,
                            onClick = {
                                onIntent(PocketRigIntent.RequestQuickTile(QuickTileType.MODE_SWITCH))
                            }
                        )
                        GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                        GoGlassActionRow(
                            title = stringResource(R.string.action_qs_cycle_title),
                            subtitle = stringResource(R.string.action_qs_cycle_subtitle),
                            actionLabel = stringResource(R.string.common_add_tile),
                            icon = RigIcons.CycleModes,
                            onClick = {
                                onIntent(PocketRigIntent.RequestQuickTile(QuickTileType.PROFILE_CYCLE))
                            }
                        )
                        GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                        GoGlassActionRow(
                            title = stringResource(R.string.action_qs_network_title),
                            subtitle = stringResource(R.string.action_qs_network_subtitle),
                            actionLabel = stringResource(R.string.common_add_tile),
                            icon = RigIcons.NetworkOffline,
                            onClick = {
                                onIntent(PocketRigIntent.RequestQuickTile(QuickTileType.NETWORK_SIMULATION))
                            }
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun InspectorTabContent(
    rig: RigState,
    canRequestTiles: Boolean,
    fontScalePresets: List<Float>,
    supportsBoldText: Boolean,
    deviceTelemetry: DeviceTelemetry?,
    onIntent: (PocketRigIntent) -> Unit,
    modifier: Modifier = Modifier,
    isTwoColumn: Boolean = false
) {
    val palette = LocalRigPalette.current
    val hasActiveQaFlags = rig.hasActiveQaControls

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!rig.hasWriteSettingsPermission) {
            GoCobaltGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = ContinuousRoundedCornerShape(26.dp)
            ) {
                GoGlassActionRow(
                    title = stringResource(R.string.action_write_settings_title),
                    subtitle = stringResource(R.string.action_write_settings_subtitle),
                    actionLabel = stringResource(R.string.common_allow),
                    icon = RigIcons.PermissionKey,
                    onClick = { onIntent(PocketRigIntent.OpenWriteSettingsPermission) }
                )
            }
        }

        BentoTwoColumnLayout(
            isTwoColumn = isTwoColumn,
            leftColumn = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.section_visual_debug_overlays),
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
                                text = stringResource(R.string.common_reset_all),
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = palette.onCanvasPrimary
                            )
                        }
                    }
                }

                GoCobaltGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousRoundedCornerShape(26.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        GoGlassControlRow(
                            title = stringResource(R.string.control_show_taps_title),
                            subtitle = stringResource(R.string.control_show_taps_subtitle),
                            checked = rig.isShowTapsEnabled,
                            onCheckedChange = { onIntent(PocketRigIntent.SetShowTaps(it)) },
                            icon = RigIcons.TouchTap,
                            activeSwitchColor = palette.tangerine
                        )
                        GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                        GoGlassControlRow(
                            title = stringResource(R.string.control_pointer_location_title),
                            subtitle = stringResource(R.string.control_pointer_location_subtitle),
                            checked = rig.isPointerLocationEnabled,
                            onCheckedChange = { onIntent(PocketRigIntent.SetPointerLocation(it)) },
                            icon = RigIcons.Crosshair,
                            activeSwitchColor = palette.tangerine
                        )
                        GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                        GoGlassControlRow(
                            title = stringResource(R.string.control_force_rtl_title),
                            subtitle = stringResource(R.string.control_force_rtl_subtitle),
                            checked = rig.isForceRtlEnabled,
                            onCheckedChange = { onIntent(PocketRigIntent.SetForceRtl(it)) },
                            icon = RigIcons.RtlMirror,
                            activeSwitchColor = palette.tangerine
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.section_lifecycle_anr_stress),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = palette.onCanvasPrimary
                )

                GoCobaltGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousRoundedCornerShape(26.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        GoGlassControlRow(
                            title = stringResource(R.string.control_dont_keep_activities_title),
                            subtitle = stringResource(R.string.control_dont_keep_activities_subtitle),
                            checked = rig.isDontKeepActivitiesEnabled,
                            onCheckedChange = { onIntent(PocketRigIntent.SetDontKeepActivities(it)) },
                            icon = RigIcons.ActivityDestroy,
                            activeSwitchColor = palette.tangerine
                        )
                        GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                        GoGlassControlRow(
                            title = stringResource(R.string.control_background_anrs_title),
                            subtitle = stringResource(R.string.control_background_anrs_subtitle),
                            checked = rig.isShowBackgroundAnrsEnabled,
                            onCheckedChange = { onIntent(PocketRigIntent.SetShowBackgroundAnrs(it)) },
                            icon = RigIcons.AnrAlert,
                            activeSwitchColor = palette.tangerine
                        )
                    }
                }

                if (isTwoColumn) {
                    InspectorFontScaleCard(
                        fontScale = rig.fontScale,
                        fontScalePresets = fontScalePresets,
                        onSelectFontScale = { onIntent(PocketRigIntent.SelectFontScale(it)) }
                    )

                    if (deviceTelemetry != null) {
                        DeviceTelemetryCard(
                            telemetry = deviceTelemetry,
                            rig = rig,
                            onCopy = { onIntent(PocketRigIntent.CopyDeviceTelemetry) }
                        )
                    }
                }
            },
            rightColumn = {
                NetworkQaSection(
                    rig = rig,
                    canRequestTiles = canRequestTiles,
                    onOpenTargetPicker = { onIntent(PocketRigIntent.OpenTargetAppPicker) },
                    onToggleSimulation = { onIntent(PocketRigIntent.SetNetworkSimulationEnabled(it)) },
                    onSelectProfile = { onIntent(PocketRigIntent.SelectNetworkProfile(it)) },
                    onOpenCustomThrottle = { onIntent(PocketRigIntent.OpenCustomNetworkThrottle) },
                    onEnableNotifications = { onIntent(PocketRigIntent.RequestNotificationPermission) },
                    onAddWidget = { onIntent(PocketRigIntent.RequestPinWidget(WidgetPinType.NETWORK_SIMULATION)) },
                    onAddQuickTile = { onIntent(PocketRigIntent.RequestQuickTile(QuickTileType.NETWORK_SIMULATION)) }
                )

                Text(
                    text = stringResource(R.string.section_accessibility_vision_qa),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = palette.onCanvasPrimary
                )

                GoCobaltGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousRoundedCornerShape(26.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ColorVisionSimulatorRow(
                            selectedMode = rig.colorVisionMode,
                            onSelectMode = { onIntent(PocketRigIntent.SelectColorVisionMode(it)) }
                        )

                        if (supportsBoldText) {
                            GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                            GoGlassControlRow(
                                title = stringResource(R.string.control_bold_text_title),
                                subtitle = stringResource(R.string.control_bold_text_subtitle),
                                checked = rig.isBoldTextEnabled,
                                onCheckedChange = { onIntent(PocketRigIntent.SetBoldText(it)) },
                                icon = RigIcons.BoldText,
                                activeSwitchColor = palette.tangerine
                            )
                        }

                        GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                        GoGlassControlRow(
                            title = stringResource(R.string.control_high_contrast_title),
                            subtitle = stringResource(R.string.control_high_contrast_subtitle),
                            checked = rig.isHighContrastTextEnabled,
                            onCheckedChange = { onIntent(PocketRigIntent.SetHighContrastText(it)) },
                            icon = RigIcons.ContrastText,
                            activeSwitchColor = palette.tangerine
                        )
                    }
                }

                if (!isTwoColumn) {
                    InspectorFontScaleCard(
                        fontScale = rig.fontScale,
                        fontScalePresets = fontScalePresets,
                        onSelectFontScale = { onIntent(PocketRigIntent.SelectFontScale(it)) }
                    )

                    if (deviceTelemetry != null) {
                        DeviceTelemetryCard(
                            telemetry = deviceTelemetry,
                            rig = rig,
                            onCopy = { onIntent(PocketRigIntent.CopyDeviceTelemetry) }
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun InspectorFontScaleCard(
    fontScale: Float,
    fontScalePresets: List<Float>,
    onSelectFontScale: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    GoOffWhiteDeckCard(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedCornerShape(30.dp)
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
                        text = stringResource(R.string.common_scale_format, fontScale.toString()),
                        style = MaterialTheme.typography.displayLargeEmphasized,
                        color = palette.sheetInk
                    )
                    Text(
                        text = stringResource(R.string.inspector_font_scale_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.sheetInkMuted
                    )
                }

                GoWhitePillButton(
                    onClick = { onSelectFontScale(1.0f) }
                ) {
                    Text(
                        text = stringResource(R.string.inspector_font_scale_reset),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = palette.sheetInk
                    )
                }
            }

            val selectedIndex =
                fontScalePresets
                    .indexOfFirst { abs(it - fontScale) < 0.03f }
                    .let { if (it >= 0) it else 1 }

            GoSteppedBarGauge(
                items = fontScalePresets,
                selectedIndex = selectedIndex,
                labelOf = { stringResource(R.string.common_scale_format, it.toString()) },
                onSelect = onSelectFontScale,
                activeColor = palette.sheetInk
            )
        }
    }
}

@Composable
private fun ColorVisionSimulatorRow(
    selectedMode: RigColorVisionMode,
    onSelectMode: (RigColorVisionMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val isActive = selectedMode.isEnabled
    val iconTint = if (palette.isLightCanvas && isActive) {
        palette.onPrimaryAccent
    } else {
        palette.onCanvasPrimary
    }
    val selectedPillBg = palette.onCanvasPrimary
    val selectedPillText = if (palette.isLightCanvas) palette.onPrimaryAccent else palette.canvasTop

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isActive) palette.controlIconBgActive else palette.controlIconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = RigIcons.EyeVision,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.control_color_vision_title),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = palette.onCanvasPrimary
                )
                Text(
                    text = stringResource(selectedMode.descRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onCanvasSecondary
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RigColorVisionMode.entries.forEach { mode ->
                val isSelected = mode == selectedMode
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isSelected) selectedPillBg else palette.controlIconBg)
                        .clickable { onSelectMode(mode) }
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(mode.labelRes()),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = if (isSelected) {
                            selectedPillText
                        } else {
                            palette.onCanvasPrimary.copy(alpha = 0.85f)
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MotionTabContent(
    rig: RigState,
    availableScales: List<Float>,
    previewToggled: Boolean,
    onTogglePreview: () -> Unit,
    onIntent: (PocketRigIntent) -> Unit,
    modifier: Modifier = Modifier,
    isTwoColumn: Boolean = false
) {
    val palette = LocalRigPalette.current
    val isSlowMo = rig.targetScale > 1.0f
    val speedTag =
        stringResource(
            when {
                rig.targetScale == 0.0f -> R.string.motion_tag_instant
                rig.targetScale < 1.0f -> R.string.motion_tag_snappy
                rig.targetScale == 1.0f -> R.string.motion_tag_default
                else -> R.string.motion_tag_slow_mo
            }
        )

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
            text = stringResource(R.string.section_system_animation_speed),
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = palette.onCanvasPrimary
        )

        BentoTwoColumnLayout(
            isTwoColumn = isTwoColumn,
            leftColumn = {
                GoOffWhiteDeckCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousRoundedCornerShape(30.dp)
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
                                        text = stringResource(R.string.common_scale_format, rig.targetScale.toString()),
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
                                    text = stringResource(R.string.motion_speed_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.sheetInkMuted
                                )
                            }

                            GoWhitePillButton(
                                onClick = onTogglePreview
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = RigIcons.Play,
                                        contentDescription = stringResource(R.string.cd_test_animation_speed),
                                        tint = palette.sheetInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.motion_test_button, previewDurationMs),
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
                            labelOf = { scale ->
                                when (scale) {
                                    0.0f -> stringResource(R.string.motion_scale_0x)
                                    0.25f -> stringResource(R.string.motion_scale_025x)
                                    0.5f -> stringResource(R.string.motion_scale_05x)
                                    1.0f -> stringResource(R.string.motion_scale_1x)
                                    2.0f -> stringResource(R.string.motion_scale_2x)
                                    5.0f -> stringResource(R.string.motion_scale_5x)
                                    else -> stringResource(R.string.common_scale_format, scale.toString())
                                }
                            },
                            onSelect = { onIntent(PocketRigIntent.SelectAnimationScale(it)) },
                            activeColor = if (isSlowMo) palette.tangerine else palette.sheetInk
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.motion_preview_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.sheetInkMuted
                            )
                            Canvas(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(18.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable(onClick = onTogglePreview)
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
            },
            rightColumn = {
                GoCobaltGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ContinuousRoundedCornerShape(26.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        GoGlassControlRow(
                            title = stringResource(R.string.control_lock_speed_title),
                            subtitle = stringResource(R.string.control_lock_speed_subtitle),
                            checked = rig.isAutoLockEnabled,
                            onCheckedChange = { onIntent(PocketRigIntent.SetAutoLockScale(it)) },
                            icon = RigIcons.Lock
                        )
                        GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                        GoGlassControlRow(
                            title = stringResource(R.string.control_per_channel_title),
                            subtitle = stringResource(R.string.control_per_channel_subtitle),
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
                        shape = ContinuousRoundedCornerShape(26.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MinimalChannelSlider(
                                label = stringResource(R.string.motion_channel_window),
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
                                label = stringResource(R.string.motion_channel_transition),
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
                                label = stringResource(R.string.motion_channel_animator),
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
        )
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
                text = stringResource(R.string.common_scale_format, value.toString()),
                style = MonoTelemetryStyle,
                color = palette.onCanvasPrimary
            )
        }
        val sliderState = rememberSliderState(
            value = value,
            steps = 39,
            trackRange = 0f..2.0f
        )
        LaunchedEffect(value) {
            if (sliderState.value != value) {
                sliderState.value = value
            }
        }
        Slider(
            state = sliderState,
            onValueChange = { raw ->
                sliderState.value = raw
                val snapped = ((raw * 20f).roundToInt() / 20f).coerceIn(0f, 2.0f)
                onValueChange(snapped)
            },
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
private fun HomeAttributionFooter(
    versionName: String,
    isCheckingUpdates: Boolean,
    onCheckUpdates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.footer_version, versionName),
            style = MonoTelemetryStyle,
            color = palette.onCanvasSecondary
        )

        Text(
            text = stringResource(R.string.footer_author),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onCanvasSecondary.copy(alpha = 0.88f)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.controlIconBg)
                        .clickable {
                            try {
                                val intent =
                                    Intent(Intent.ACTION_VIEW, GITHUB_REPO_URL.toUri()).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                // Ignore if no browser handles the repository URL
                            }
                        }.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = RigIcons.GitHub,
                    contentDescription = stringResource(R.string.cd_github_repository),
                    tint = palette.onCanvasPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = stringResource(R.string.common_github),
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

            Row(
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.controlIconBg)
                        .clickable(enabled = !isCheckingUpdates, onClick = onCheckUpdates)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = RigIcons.UpdateRefresh,
                    contentDescription = null,
                    tint = palette.onCanvasPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(
                        if (isCheckingUpdates) R.string.footer_checking_updates else R.string.footer_check_updates
                    ),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    color = palette.onCanvasPrimary
                )
            }
        }
    }
}

@PreviewFormFactors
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

@Preview(showBackground = true, name = "Pocket Rig Inspector (Ceramic)")
@Composable
private fun PocketRigInspectorCeramicPreview() {
    PocketRigTheme(colorTheme = RigColorTheme.CERAMIC) {
        PocketRigScreen(
            state =
                PocketRigUiState(
                    rig =
                        RigState(
                            hasPermission = true,
                            hasWriteSettingsPermission = true,
                            colorTheme = RigColorTheme.CERAMIC,
                            activeProfile = RigProfile.QA_INSPECTOR,
                            isDevOptionsEnabled = true,
                            isShowTapsEnabled = true,
                            fontScale = 1.15f,
                            targetScale = 2.0f
                        ),
                    selectedTab = RigSectionTab.INSPECTOR
                ),
            onIntent = {}
        )
    }
}
