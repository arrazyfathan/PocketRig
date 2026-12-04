package dev.pocketrig.presentation.screen

import android.content.ClipData
import android.content.ClipboardManager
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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.pocketrig.domain.model.RigProfile
import dev.pocketrig.domain.model.RigSectionTab
import dev.pocketrig.domain.model.RigState
import dev.pocketrig.presentation.components.MinimalHeroCard
import dev.pocketrig.presentation.components.MinimalPermissionBanner
import dev.pocketrig.presentation.components.MinimalSectionTabBar
import dev.pocketrig.presentation.components.MinimalSegmentedSwitchItem
import dev.pocketrig.presentation.components.MinimalTopBar
import dev.pocketrig.presentation.components.MorphPolygonShape
import dev.pocketrig.presentation.mvi.PocketRigEffect
import dev.pocketrig.presentation.mvi.PocketRigIntent
import dev.pocketrig.presentation.mvi.PocketRigUiState
import dev.pocketrig.presentation.mvi.PocketRigViewModel
import dev.pocketrig.presentation.mvi.QuickTileType
import dev.pocketrig.presentation.theme.PocketRigTheme
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun PocketRigRoute(
    viewModel: PocketRigViewModel,
    onRequestQuickTile: (QuickTileType) -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is PocketRigEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is PocketRigEffect.CopyToClipboard -> {
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    clipboard?.setPrimaryClip(ClipData.newPlainText(effect.label, effect.text))
                }
                PocketRigEffect.NavigateToHome -> {
                    onNavigateToHome()
                }
                is PocketRigEffect.PromptAddQuickTile -> {
                    onRequestQuickTile(effect.type)
                }
            }
        }
    }

    PocketRigScreen(
        state = state,
        onIntent = viewModel::onIntent,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

@Composable
fun PocketRigScreen(
    state: PocketRigUiState,
    onIntent: (PocketRigIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val haptics = LocalHapticFeedback.current
    val rig = state.rig

    fun dispatch(intent: PocketRigIntent, strongHaptic: Boolean = false) {
        haptics.performHapticFeedback(
            if (strongHaptic) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
        )
        onIntent(intent)
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            MinimalTopBar(
                activeProfile = rig.activeProfile,
                isDarkTheme = rig.isDarkTheme,
                isDynamicColor = rig.isDynamicColor,
                supportsDynamicColor = state.supportsDynamicColor,
                onToggleDarkTheme = { dispatch(PocketRigIntent.SetDarkTheme(it), true) },
                onToggleDynamicColor = { dispatch(PocketRigIntent.SetDynamicColor(it), true) },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(
                start = 18.dp,
                top = innerPadding.calculateTopPadding() + 6.dp,
                end = 18.dp,
                bottom = innerPadding.calculateBottomPadding() + 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!rig.hasPermission) {
                item(key = "permission_banner") {
                    MinimalPermissionBanner(
                        isShizukuInstalled = rig.isShizukuInstalled,
                        onAttemptAutoGrant = { dispatch(PocketRigIntent.AttemptAutoGrant, true) },
                        onCopyAdbCommand = { dispatch(PocketRigIntent.CopyAdbCommand) },
                    )
                }
            }

            item(key = "hero_card") {
                MinimalHeroCard(
                    rig = rig,
                    autoRevertOptions = state.autoRevertOptions,
                    onSelectProfile = { dispatch(PocketRigIntent.SelectProfile(it), true) },
                    onSafeExitToHome = { dispatch(PocketRigIntent.SafeExitToHome, true) },
                    onSelectAutoRevertMinutes = {
                        dispatch(PocketRigIntent.SelectAutoRevertMinutes(it))
                    },
                )
            }

            item(key = "section_tabs") {
                MinimalSectionTabBar(
                    selectedTab = state.selectedTab,
                    onSelectTab = { dispatch(PocketRigIntent.SelectTab(it)) },
                )
            }

            item(key = "active_section_content") {
                val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                AnimatedContent(
                    targetState = state.selectedTab,
                    transitionSpec = {
                        fadeIn(effectsSpec) togetherWith fadeOut(effectsSpec)
                    },
                    label = "sectionContent",
                ) { tab ->
                    when (tab) {
                        RigSectionTab.WORKSTATION -> {
                            WorkstationTabContent(
                                rig = rig,
                                canRequestTiles = state.canRequestQuickSettingsTile,
                                onIntent = { dispatch(it) },
                            )
                        }
                        RigSectionTab.INSPECTOR -> {
                            InspectorTabContent(
                                rig = rig,
                                fontScalePresets = state.fontScalePresets,
                                onIntent = { dispatch(it) },
                            )
                        }
                        RigSectionTab.MOTION -> {
                            MotionTabContent(
                                rig = rig,
                                availableScales = state.availableScales,
                                onIntent = { dispatch(it) },
                            )
                        }
                    }
                }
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
) {
    val itemColors = ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        selectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    )
    val count = 6

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            MinimalSegmentedSwitchItem(
                index = 0,
                count = count,
                title = "Developer Options",
                subtitle = "Master switch (Turn OFF for banking & payment apps)",
                checked = rig.isDevOptionsEnabled,
                onCheckedChange = { onIntent(PocketRigIntent.SetDeveloperOptions(it)) },
                icon = Icons.Filled.Build,
                badgeShape = MaterialShapes.Sunny.toShape(),
                colors = itemColors,
            )

            MinimalSegmentedSwitchItem(
                index = 1,
                count = count,
                title = "USB Debugging (ADB)",
                subtitle = "Android Studio deployment & Logcat over USB",
                checked = rig.isUsbDebuggingEnabled,
                onCheckedChange = { onIntent(PocketRigIntent.SetUsbDebugging(it)) },
                icon = Icons.Filled.Settings,
                badgeShape = MaterialShapes.Pentagon.toShape(),
                colors = itemColors,
            )

            MinimalSegmentedSwitchItem(
                index = 2,
                count = count,
                title = "Wireless Debugging",
                subtitle = if (rig.localIpAddress != null) {
                    "Wi-Fi IP: ${rig.localIpAddress} (adb connect ${rig.localIpAddress}:<port>)"
                } else {
                    "Debug over Wi-Fi without a USB cable"
                },
                checked = rig.isWirelessDebuggingEnabled,
                onCheckedChange = { onIntent(PocketRigIntent.SetWirelessDebugging(it)) },
                icon = Icons.Filled.Notifications,
                badgeShape = MaterialShapes.Cookie7Sided.toShape(),
                colors = itemColors,
            )

            MinimalSegmentedSwitchItem(
                index = 3,
                count = count,
                title = "Stay Awake While Charging",
                subtitle = "Keep screen on at your desk; turns OFF in Pocket Safe Mode",
                checked = rig.isStayAwakeEnabled,
                onCheckedChange = { onIntent(PocketRigIntent.SetStayAwake(it)) },
                icon = Icons.Filled.Star,
                badgeShape = MaterialShapes.SoftBurst.toShape(),
                colors = itemColors,
            )

            MinimalSegmentedSwitchItem(
                index = 4,
                count = count,
                title = "Auto-Shield on USB Unplug",
                subtitle = "Shift back to Pocket Safe Mode when unplugged from computer",
                checked = rig.isRevertOnUsbUnplugEnabled,
                onCheckedChange = { onIntent(PocketRigIntent.SetRevertOnUsbUnplug(it)) },
                icon = Icons.Filled.Lock,
                badgeShape = MaterialShapes.Cookie9Sided.toShape(),
                colors = itemColors,
            )

            MinimalSegmentedSwitchItem(
                index = 5,
                count = count,
                title = "Auto-Enable ADB & Stay Awake",
                subtitle = "Restore USB ADB & Stay Awake automatically when entering Desk Rig",
                checked = rig.isRestoreAdbEnabled && rig.isAutoStayAwakeEnabled,
                onCheckedChange = {
                    onIntent(PocketRigIntent.SetRestoreAdb(it))
                    onIntent(PocketRigIntent.SetAutoStayAwake(it))
                },
                icon = Icons.Filled.CheckCircle,
                badgeShape = MaterialShapes.Clover4Leaf.toShape(),
                colors = itemColors,
            )
        }

        if (canRequestTiles) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        onIntent(PocketRigIntent.RequestQuickTile(QuickTileType.MODE_SWITCH))
                    },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "Pin Mode Tile",
                        style = MaterialTheme.typography.labelLargeEmphasized,
                    )
                }
                OutlinedButton(
                    onClick = {
                        onIntent(PocketRigIntent.RequestQuickTile(QuickTileType.PROFILE_CYCLE))
                    },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "Pin Rig Cycle Tile",
                        style = MaterialTheme.typography.labelLargeEmphasized,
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
    modifier: Modifier = Modifier,
) {
    val itemColors = ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        selectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            MinimalSegmentedSwitchItem(
                index = 0,
                count = 3,
                title = "Show Taps (Touch Indicators)",
                subtitle = "Display touch feedback circles for PR demos & bug recordings",
                checked = rig.isShowTapsEnabled,
                onCheckedChange = { onIntent(PocketRigIntent.SetShowTaps(it)) },
                icon = Icons.Filled.Info,
                badgeShape = MaterialShapes.Cookie6Sided.toShape(),
                colors = itemColors,
            )

            MinimalSegmentedSwitchItem(
                index = 1,
                count = 3,
                title = "Pointer Coordinates Overlay",
                subtitle = "Crosshairs, X/Y coordinates & touch velocity path",
                checked = rig.isPointerLocationEnabled,
                onCheckedChange = { onIntent(PocketRigIntent.SetPointerLocation(it)) },
                icon = Icons.Filled.Search,
                badgeShape = MaterialShapes.Pentagon.toShape(),
                colors = itemColors,
            )

            MinimalSegmentedSwitchItem(
                index = 2,
                count = 3,
                title = "Force RTL Layout Direction",
                subtitle = "Mirror all layouts Right-to-Left for localization QA",
                checked = rig.isForceRtlEnabled,
                onCheckedChange = { onIntent(PocketRigIntent.SetForceRtl(it)) },
                icon = Icons.Filled.Refresh,
                badgeShape = MaterialShapes.Flower.toShape(),
                colors = itemColors,
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Font Scale Stress-Tester",
                            style = MaterialTheme.typography.titleMediumEmphasized,
                        )
                        Text(
                            text = "Test accessibility scaling & reset to 1.0x in Pocket Safe",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = MaterialShapes.Pill.toShape(),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ) {
                        Text(
                            text = "${rig.fontScale}x",
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        ButtonGroupDefaults.ConnectedSpaceBetween,
                    ),
                ) {
                    fontScalePresets.forEachIndexed { index, scale ->
                        val selected = abs(rig.fontScale - scale) < 0.03f
                        ToggleButton(
                            checked = selected,
                            onCheckedChange = { onIntent(PocketRigIntent.SelectFontScale(scale)) },
                            shapes = when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                fontScalePresets.lastIndex ->
                                    ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                            colors = ToggleButtonDefaults.toggleButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                checkedContainerColor = MaterialTheme.colorScheme.tertiary,
                                checkedContentColor = MaterialTheme.colorScheme.onTertiary,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = "${scale}x",
                                style = if (selected) {
                                    MaterialTheme.typography.labelLargeEmphasized
                                } else {
                                    MaterialTheme.typography.labelLarge
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MotionTabContent(
    rig: RigState,
    availableScales: List<Float>,
    onIntent: (PocketRigIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemColors = ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        selectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    )
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val wavyProgress by animateFloatAsState(
        targetValue = (rig.targetScale / 2.0f).coerceIn(0.08f, 1.0f),
        animationSpec = spatialSpec,
        label = "wavyScaleProgress",
    )

    var previewToggled by remember { mutableStateOf(false) }
    val previewDurationMs = (400 * rig.targetScale).roundToInt().coerceIn(1, 3000)
    val previewProgress by animateFloatAsState(
        targetValue = if (previewToggled) 1f else 0f,
        animationSpec = tween(durationMillis = previewDurationMs, easing = FastOutSlowInEasing),
        label = "playgroundProgress",
    )
    val playgroundMorph = remember {
        Morph(MaterialShapes.Flower, MaterialShapes.Cookie12Sided)
    }
    val playgroundShape = remember(playgroundMorph, previewProgress) {
        MorphPolygonShape(morph = playgroundMorph, progress = previewProgress)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Animation Scale & Slow-Mo",
                            style = MaterialTheme.typography.titleMediumEmphasized,
                        )
                        Text(
                            text = "Window ${rig.windowAnimationScale}x • Transition ${rig.transitionAnimationScale}x • Animator ${rig.animatorDurationScale}x",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = MaterialShapes.Pill.toShape(),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        Text(
                            text = "${rig.targetScale}x",
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                LinearWavyProgressIndicator(
                    progress = { wavyProgress },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        ButtonGroupDefaults.ConnectedSpaceBetween,
                    ),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    availableScales.forEachIndexed { index, scaleValue ->
                        val isSelected =
                            !rig.isPerChannelScaleEnabled && abs(scaleValue - rig.targetScale) < 0.001f
                        ToggleButton(
                            checked = isSelected,
                            onCheckedChange = {
                                onIntent(PocketRigIntent.SelectAnimationScale(scaleValue))
                            },
                            shapes = when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                availableScales.lastIndex ->
                                    ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                            colors = ToggleButtonDefaults.toggleButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                checkedContainerColor = if (scaleValue > 1.0f) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                checkedContentColor = if (scaleValue > 1.0f) {
                                    MaterialTheme.colorScheme.onTertiary
                                } else {
                                    MaterialTheme.colorScheme.onPrimary
                                },
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = "${scaleValue}x",
                                style = if (isSelected) {
                                    MaterialTheme.typography.labelLargeEmphasized
                                } else {
                                    MaterialTheme.typography.labelLarge
                                },
                            )
                        }
                    }
                }

                // Minimal Single-Line Motion Test Bar
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .offset(x = (previewProgress * 125f).dp)
                                    .size(34.dp)
                                    .graphicsLayer { rotationZ = previewProgress * 180f }
                                    .clip(playgroundShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = { previewToggled = !previewToggled },
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Preview (${previewDurationMs}ms)",
                                style = MaterialTheme.typography.labelLargeEmphasized,
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            MinimalSegmentedSwitchItem(
                index = 0,
                count = 2,
                title = "Persist Speed When Dev Options OFF",
                subtitle = "Background JobScheduler guard prevents Android Settings from resetting 0.5x to 1.0x",
                checked = rig.isAutoLockEnabled,
                onCheckedChange = { onIntent(PocketRigIntent.SetAutoLockScale(it)) },
                icon = Icons.Filled.Lock,
                badgeShape = MaterialShapes.SoftBurst.toShape(),
                colors = itemColors,
            )

            MinimalSegmentedSwitchItem(
                index = 1,
                count = 2,
                title = "Per-Channel Custom Scales",
                subtitle = "Tune Window, Transition & Animator scales independently",
                checked = rig.isPerChannelScaleEnabled,
                onCheckedChange = { onIntent(PocketRigIntent.SetPerChannelScaleEnabled(it)) },
                icon = Icons.Filled.Settings,
                badgeShape = MaterialShapes.Gem.toShape(),
                colors = itemColors,
            )
        }

        val fastSpatial = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
        AnimatedVisibility(
            visible = rig.isPerChannelScaleEnabled,
            enter = expandVertically(fastSpatial),
            exit = shrinkVertically(fastSpatial),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MinimalChannelSlider(
                        label = "Window Scale",
                        value = rig.targetWindowScale,
                        onValueChange = { win ->
                            onIntent(
                                PocketRigIntent.UpdateChannelScales(
                                    windowScale = win,
                                    transitionScale = rig.targetTransitionScale,
                                    animatorScale = rig.targetAnimatorScale,
                                ),
                            )
                        },
                    )
                    MinimalChannelSlider(
                        label = "Transition Scale",
                        value = rig.targetTransitionScale,
                        onValueChange = { trans ->
                            onIntent(
                                PocketRigIntent.UpdateChannelScales(
                                    windowScale = rig.targetWindowScale,
                                    transitionScale = trans,
                                    animatorScale = rig.targetAnimatorScale,
                                ),
                            )
                        },
                    )
                    MinimalChannelSlider(
                        label = "Animator Scale",
                        value = rig.targetAnimatorScale,
                        onValueChange = { anim ->
                            onIntent(
                                PocketRigIntent.UpdateChannelScales(
                                    windowScale = rig.targetWindowScale,
                                    transitionScale = rig.targetTransitionScale,
                                    animatorScale = anim,
                                ),
                            )
                        },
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
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "${value}x",
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = MaterialTheme.colorScheme.primary,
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
        )
    }
}

@Preview(showBackground = true, name = "PocketRig Minimal Dark - Pocket Safe")
@Composable
private fun PocketRigMinimalDarkPreview() {
    PocketRigTheme(darkTheme = true) {
        PocketRigScreen(
            state = PocketRigUiState(
                rig = RigState(
                    hasPermission = true,
                    isDarkTheme = true,
                    activeProfile = RigProfile.POCKET_SAFE,
                ),
                selectedTab = RigSectionTab.WORKSTATION,
            ),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true, name = "PocketRig Minimal Light - Desk Rig")
@Composable
private fun PocketRigMinimalLightPreview() {
    PocketRigTheme(darkTheme = false) {
        PocketRigScreen(
            state = PocketRigUiState(
                rig = RigState(
                    hasPermission = true,
                    isDarkTheme = false,
                    activeProfile = RigProfile.DESK_RIG,
                    isDevOptionsEnabled = true,
                    isUsbDebuggingEnabled = true,
                    isStayAwakeEnabled = true,
                    localIpAddress = "192.168.1.42",
                ),
                selectedTab = RigSectionTab.INSPECTOR,
            ),
            onIntent = {},
        )
    }
}
