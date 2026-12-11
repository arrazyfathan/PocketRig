package com.arrazyfathan.pocketrig.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffect
import com.arrazyfathan.pocketrig.presentation.adaptive.LocalRigAdaptiveInfo
import com.arrazyfathan.pocketrig.presentation.adaptive.RigAdaptiveInfo
import com.arrazyfathan.pocketrig.presentation.adaptive.RigLayoutMode
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigSurfaceEffects
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import com.arrazyfathan.pocketrig.presentation.theme.RigInkBase
import com.arrazyfathan.pocketrig.presentation.util.shortLabelRes
import com.arrazyfathan.pocketrig.presentation.util.titleRes
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import kotlin.math.roundToInt

/**
 * Thumb-friendly Pocket Rig Mode Control Deck with clear, plain-English descriptions.
 */
@Composable
fun MinimalHeroCard(
    rig: RigState,
    autoRevertOptions: List<Int>,
    onSelectProfile: (RigProfile) -> Unit,
    onSafeExitToHome: () -> Unit,
    onToggleUsbAdb: (Boolean) -> Unit,
    onOpenMotionTab: () -> Unit,
    onOpenInspectorTab: () -> Unit,
    onCopyWirelessIp: () -> Unit,
    onSelectAutoRevertMinutes: (Int) -> Unit,
    onOpenCustomAutoRevert: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val cardEffect = LocalRigSurfaceEffects.current.cards
    val adaptiveInfo = LocalRigAdaptiveInfo.current
    val isBento = adaptiveInfo.layoutMode == RigLayoutMode.BENTO
    val isTwoPane = adaptiveInfo.layoutMode == RigLayoutMode.TWO_PANE
    val isTabletop = adaptiveInfo.isTabletopPosture
    val horizontalPad = if (isTwoPane) 16.dp else 20.dp
    val verticalPad = when {
        isTabletop -> 13.dp
        isBento -> 16.dp
        else -> 20.dp
    }
    val sectionSpacing = when {
        isTabletop -> 10.dp
        isBento -> 14.dp
        else -> 16.dp
    }
    val activeProfile = rig.activeProfile
    val cardShape = remember { ContinuousRoundedCornerShape(32.dp) }
    val heroSheenBrush = remember(palette.primaryAccent, palette.isLightCanvas) {
        Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = if (palette.isLightCanvas) 0.55f else 0.78f),
            0.42f to Color.Transparent,
            1.0f to palette.primaryAccent.copy(alpha = if (palette.isLightCanvas) 0.04f else 0.06f)
        )
    }
    val heroRimBrush = remember(palette.primaryAccent, palette.isLightCanvas) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.96f),
                palette.primaryAccent.copy(alpha = if (palette.isLightCanvas) 0.14f else 0.22f),
                RigInkBase.copy(alpha = if (palette.isLightCanvas) 0.15f else 0.11f),
                Color.White.copy(alpha = 0.76f)
            )
        )
    }
    val heroOverlayModifier = when (cardEffect) {
        RigSurfaceEffect.LIQUID_GLASS ->
            Modifier
                .background(heroSheenBrush)
                .border(width = 1.dp, brush = heroRimBrush, shape = cardShape)

        RigSurfaceEffect.BLUR -> Modifier.background(
            Brush.verticalGradient(
                0.0f to Color.White.copy(alpha = if (palette.isLightCanvas) 0.30f else 0.45f),
                0.35f to Color.Transparent
            )
        )

        RigSurfaceEffect.MATERIAL -> Modifier
    }

    GoOffWhiteDeckCard(
        modifier = modifier.fillMaxWidth(),
        shape = cardShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(heroOverlayModifier)
                .padding(horizontal = horizontalPad, vertical = verticalPad),
            verticalArrangement = Arrangement.spacedBy(sectionSpacing)
        ) {
            // 1. Active Profile Header + 1-Tap Lock & Go Home Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                AnimatedContent(
                    targetState = activeProfile,
                    transitionSpec = { fadeIn(effectsSpec) togetherWith fadeOut(effectsSpec) },
                    modifier = Modifier.weight(1f),
                    label = "heroProfileTitle"
                ) { profile ->
                    Column(verticalArrangement = Arrangement.spacedBy(if (isTabletop) 2.dp else 4.dp)) {
                        Text(
                            text = stringResource(profile.titleRes()),
                            style = if (isTwoPane || isTabletop) {
                                MaterialTheme.typography.headlineMediumEmphasized
                            } else {
                                MaterialTheme.typography.headlineLargeEmphasized
                            },
                            color = palette.sheetInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when (profile) {
                                RigProfile.POCKET_SAFE -> stringResource(R.string.hero_desc_pocket_safe)

                                RigProfile.DESK_RIG -> stringResource(R.string.hero_desc_desk_rig)

                                RigProfile.QA_INSPECTOR -> stringResource(
                                    R.string.hero_desc_qa_inspector,
                                    rig.targetScale.toString()
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.sheetInkMuted,
                            maxLines = if (isTabletop) 1 else Int.MAX_VALUE,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                GoWhitePillButton(onClick = onSafeExitToHome) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = RigIcons.ShieldCheck,
                            contentDescription = stringResource(R.string.cd_safe_exit_home),
                            tint = palette.sheetInk,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.hero_safe_home_button),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = palette.sheetInk
                        )
                    }
                }
            }

            if (isBento) {
                // Wide Horizontal Row 2: 3-Mode Switcher + Live Quick-Status Chips side by side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(0.47f)) {
                        LiquidGlassProfileSwitcher(
                            activeProfile = activeProfile,
                            onSelectProfile = onSelectProfile
                        )
                    }

                    Row(
                        modifier = Modifier.weight(0.53f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeroQuickStatusChips(
                            rig = rig,
                            onToggleUsbAdb = onToggleUsbAdb,
                            onOpenMotionTab = onOpenMotionTab,
                            onOpenInspectorTab = onOpenInspectorTab,
                            onCopyWirelessIp = onCopyWirelessIp
                        )
                    }
                }

                // Wide Horizontal Row 3: Single-line Auto-Return Timer Bar
                val isCustomActive = rig.autoRevertMinutes > 0 && rig.autoRevertMinutes !in autoRevertOptions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.hero_auto_return_label),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = palette.sheetInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        autoRevertOptions.forEach { mins ->
                            val selected = rig.autoRevertMinutes == mins
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        if (selected) palette.sheetInk else palette.sheetTrack.copy(alpha = 0.65f)
                                    )
                                    .clickable { onSelectAutoRevertMinutes(mins) }
                                    .padding(horizontal = 13.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (mins == 0) {
                                        stringResource(R.string.common_off)
                                    } else {
                                        stringResource(R.string.common_minutes_short, mins)
                                    },
                                    style = MonoTelemetryStyle,
                                    color = if (selected) palette.sheetPillBg else palette.sheetInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (isCustomActive) {
                                        palette.primaryAccent
                                    } else {
                                        palette.sheetPillBg
                                    }
                                )
                                .clickable(onClick = onOpenCustomAutoRevert)
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isCustomActive) {
                                    stringResource(
                                        R.string.hero_auto_return_custom_active,
                                        formatDurationLabel(rig.autoRevertMinutes)
                                    )
                                } else {
                                    stringResource(R.string.common_custom)
                                },
                                style = if (isCustomActive) {
                                    MonoTelemetryStyle
                                } else {
                                    MaterialTheme.typography.labelMediumEmphasized
                                },
                                color = if (isCustomActive) palette.onPrimaryAccent else palette.sheetInk,
                                maxLines = 1
                            )
                        }
                    }
                }
            } else {
                // 2. Full-Width Thumb-Reachable 3-Mode Switcher (Pocket | Desk | QA)
                LiquidGlassProfileSwitcher(
                    activeProfile = activeProfile,
                    onSelectProfile = onSelectProfile
                )

                // 3. Tappable Live Quick-Status Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroQuickStatusChips(
                        rig = rig,
                        onToggleUsbAdb = onToggleUsbAdb,
                        onOpenMotionTab = onOpenMotionTab,
                        onOpenInspectorTab = onOpenInspectorTab,
                        onCopyWirelessIp = onCopyWirelessIp
                    )
                }

                // 4. Plain-English Auto-Return Timer Strip (Label + Custom trigger above full-width equal chips)
                val isCustomActive = rig.autoRevertMinutes > 0 && rig.autoRevertMinutes !in autoRevertOptions
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.hero_auto_return_label),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = palette.sheetInkMuted,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (isCustomActive) {
                                        palette.primaryAccent
                                    } else {
                                        palette.sheetPillBg
                                    }
                                )
                                .clickable(onClick = onOpenCustomAutoRevert)
                                .padding(horizontal = 11.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isCustomActive) {
                                    stringResource(
                                        R.string.hero_auto_return_custom_active,
                                        formatDurationLabel(rig.autoRevertMinutes)
                                    )
                                } else {
                                    stringResource(R.string.common_custom)
                                },
                                style = if (isCustomActive) {
                                    MonoTelemetryStyle
                                } else {
                                    MaterialTheme.typography.labelMediumEmphasized
                                },
                                color = if (isCustomActive) palette.onPrimaryAccent else palette.sheetInk,
                                maxLines = 1
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        autoRevertOptions.forEach { mins ->
                            val selected = rig.autoRevertMinutes == mins
                            val chipShape = RoundedCornerShape(999.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(chipShape)
                                    .background(
                                        if (selected) palette.sheetInk else palette.sheetTrack.copy(alpha = 0.65f)
                                    )
                                    .clickable { onSelectAutoRevertMinutes(mins) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (mins == 0) {
                                        stringResource(R.string.common_off)
                                    } else {
                                        stringResource(R.string.common_minutes_short, mins)
                                    },
                                    style = MonoTelemetryStyle,
                                    color = if (selected) palette.sheetPillBg else palette.sheetInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassProfileSwitcher(
    activeProfile: RigProfile,
    onSelectProfile: (RigProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val cardEffect = LocalRigSurfaceEffects.current.cards
    val profiles = RigProfile.entries
    val selectedIndex = profiles.indexOf(activeProfile).coerceAtLeast(0)
    val latestOnSelectProfile by rememberUpdatedState(onSelectProfile)
    val latestSelectedIndex by rememberUpdatedState(selectedIndex)

    val trackShape = remember { RoundedCornerShape(999.dp) }
    val pillShape = remember { RoundedCornerShape(999.dp) }
    val accent = palette.primaryAccent

    val pillSheenBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.22f),
                Color.Transparent
            )
        )
    }
    val pillRimBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.52f),
                Color.White.copy(alpha = 0.12f),
                Color.Black.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.32f)
            )
        )
    }

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(selectedIndex.toFloat()) }

    val targetFraction = if (isScrubbing) scrubFraction else selectedIndex.toFloat()
    val animatedIndex by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(
            dampingRatio = 0.76f,
            stiffness = 420f
        ),
        label = "profileLensPosition"
    )
    val indicatorScaleX by animateFloatAsState(
        targetValue = if (isScrubbing) 1.04f else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 480f
        ),
        label = "profileLensScaleX"
    )
    val indicatorScaleY by animateFloatAsState(
        targetValue = if (isScrubbing) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 480f
        ),
        label = "profileLensScaleY"
    )

    val density = LocalDensity.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(trackShape)
            .background(palette.sheetTrack.copy(alpha = 0.65f))
            .padding(4.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(profiles.size) {
                    var lastEmittedIndex = latestSelectedIndex
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isScrubbing = true
                            lastEmittedIndex = latestSelectedIndex
                            val slotW = (size.width.toFloat() / profiles.size).coerceAtLeast(1f)
                            scrubFraction = ((offset.x / slotW) - 0.5f)
                                .coerceIn(0f, (profiles.size - 1).toFloat())
                        },
                        onDragCancel = {
                            isScrubbing = false
                        },
                        onDragEnd = {
                            val snapped = scrubFraction.roundToInt().coerceIn(0, profiles.lastIndex)
                            isScrubbing = false
                            if (snapped != lastEmittedIndex) {
                                lastEmittedIndex = snapped
                                latestOnSelectProfile(profiles[snapped])
                            }
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val slotW = (size.width.toFloat() / profiles.size).coerceAtLeast(1f)
                            val nextFraction = ((change.position.x / slotW) - 0.5f)
                                .coerceIn(0f, (profiles.size - 1).toFloat())
                            scrubFraction = nextFraction
                            val hoveredIndex = nextFraction.roundToInt().coerceIn(0, profiles.lastIndex)
                            if (hoveredIndex != lastEmittedIndex) {
                                lastEmittedIndex = hoveredIndex
                                latestOnSelectProfile(profiles[hoveredIndex])
                            }
                        }
                    )
                }
        ) {
            val slotWidthDp = maxWidth / profiles.size
            val slotWidthPx = with(density) { slotWidthDp.toPx() }
            val indicatorOffsetPx = (animatedIndex * slotWidthPx).roundToInt()

            // Gliding Pill Indicator (adapts gloss/rim to Liquid Glass, Blur, or clean Material Solid)
            val pillGlossModifier = when (cardEffect) {
                RigSurfaceEffect.LIQUID_GLASS ->
                    Modifier
                        .background(pillSheenBrush)
                        .border(width = 0.75.dp, brush = pillRimBrush, shape = pillShape)

                RigSurfaceEffect.BLUR -> Modifier.background(pillSheenBrush)

                RigSurfaceEffect.MATERIAL -> Modifier
            }
            Box(
                modifier = Modifier
                    .offset { IntOffset(x = indicatorOffsetPx, y = 0) }
                    .width(slotWidthDp)
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = indicatorScaleX
                        scaleY = indicatorScaleY
                    }
                    .shadow(
                        elevation = if (cardEffect == RigSurfaceEffect.MATERIAL) 2.dp else 4.dp,
                        shape = pillShape,
                        ambientColor = accent.copy(alpha = 0.35f),
                        spotColor = accent.copy(alpha = 0.45f)
                    )
                    .clip(pillShape)
                    .background(accent)
                    .then(pillGlossModifier)
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                profiles.forEach { profile ->
                    val selected = profile == activeProfile
                    val dotColor = when (profile) {
                        RigProfile.POCKET_SAFE -> palette.acidLime
                        RigProfile.DESK_RIG -> palette.iceCyan
                        RigProfile.QA_INSPECTOR -> palette.tangerine
                    }
                    val textColor by animateColorAsState(
                        targetValue = if (selected) palette.onPrimaryAccent else palette.sheetInk,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "profileSwitchText"
                    )
                    val itemScale by animateFloatAsState(
                        targetValue = if (selected) 1.03f else 0.97f,
                        animationSpec = spring(
                            dampingRatio = 0.78f,
                            stiffness = 440f
                        ),
                        label = "profileSwitchScale"
                    )

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(pillShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectProfile(profile) }
                            )
                            .graphicsLayer {
                                scaleX = itemScale
                                scaleY = itemScale
                            }
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileStatusDot(
                            selected = selected,
                            activeColor = dotColor,
                            inactiveColor = palette.sheetInkMuted.copy(alpha = 0.4f)
                        )
                        Text(
                            text = stringResource(profile.shortLabelRes()),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatusDot(
    selected: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(14.dp),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            val pulseTransition = rememberInfiniteTransition(label = "activeProfileDotPulse")
            val haloScale by pulseTransition.animateFloat(
                initialValue = 1f,
                targetValue = 2.15f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "activeDotHaloScale"
            )
            val haloAlpha by pulseTransition.animateFloat(
                initialValue = 0.65f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "activeDotHaloAlpha"
            )
            val coreScale by pulseTransition.animateFloat(
                initialValue = 0.94f,
                targetValue = 1.12f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "activeDotCoreScale"
            )

            Box(
                modifier = Modifier
                    .size(7.dp)
                    .graphicsLayer {
                        scaleX = haloScale
                        scaleY = haloScale
                        alpha = haloAlpha
                    }
                    .clip(CircleShape)
                    .background(activeColor)
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .graphicsLayer {
                        scaleX = coreScale
                        scaleY = coreScale
                    }
                    .clip(CircleShape)
                    .background(activeColor)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(inactiveColor)
            )
        }
    }
}

@Composable
private fun RowScope.HeroQuickStatusChips(
    rig: RigState,
    onToggleUsbAdb: (Boolean) -> Unit,
    onOpenMotionTab: () -> Unit,
    onOpenInspectorTab: () -> Unit,
    onCopyWirelessIp: () -> Unit
) {
    QuickActionChip(
        label = stringResource(R.string.hero_chip_usb_adb),
        value = stringResource(
            if (rig.isUsbDebuggingEnabled) R.string.common_on else R.string.common_off
        ),
        highlighted = rig.isUsbDebuggingEnabled,
        onClick = { onToggleUsbAdb(!rig.isUsbDebuggingEnabled) },
        modifier = Modifier.weight(1f)
    )

    QuickActionChip(
        label = stringResource(R.string.hero_chip_animation),
        value = stringResource(R.string.common_scale_format, rig.targetScale.toString()),
        highlighted = rig.targetScale != 1.0f,
        onClick = onOpenMotionTab,
        modifier = Modifier.weight(1f)
    )

    if (rig.localIpAddress != null) {
        QuickActionChip(
            label = stringResource(R.string.hero_chip_copy_wifi_ip),
            value = rig.localIpAddress.substringAfterLast('.').let { ".$it" },
            highlighted = rig.isWirelessDebuggingEnabled,
            onClick = onCopyWirelessIp,
            modifier = Modifier.weight(1f)
        )
    } else {
        QuickActionChip(
            label = stringResource(R.string.hero_chip_text_size),
            value = stringResource(R.string.common_scale_format, rig.fontScale.toString()),
            highlighted = rig.fontScale != 1.0f,
            onClick = onOpenInspectorTab,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    value: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val adaptiveInfo = LocalRigAdaptiveInfo.current
    val isCompactChip = adaptiveInfo.layoutMode == RigLayoutMode.TWO_PANE ||
        adaptiveInfo.layoutMode == RigLayoutMode.BENTO
    val isTabletop = adaptiveInfo.isTabletopPosture
    val shape = remember { ContinuousRoundedCornerShape(18.dp) }
    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.sheetPillBg)
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (isCompactChip) 6.dp else 10.dp,
                vertical = if (isTabletop || adaptiveInfo.layoutMode == RigLayoutMode.BENTO) 7.dp else 10.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = if (highlighted) palette.primaryAccent else palette.sheetInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = if (isCompactChip) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodyMedium,
            color = palette.sheetInkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true, name = "Hero Card · Pocket Safe (Cobalt)")
@Composable
private fun MinimalHeroCardPocketSafePreview() {
    ComponentPreviewCanvas(colorTheme = RigColorTheme.COBALT) {
        MinimalHeroCard(
            rig = RigState(
                hasPermission = true,
                activeProfile = RigProfile.POCKET_SAFE,
                targetScale = 0.5f,
                fontScale = 1.0f,
                autoRevertMinutes = 0
            ),
            autoRevertOptions = RigState.AUTO_REVERT_OPTIONS_MINUTES,
            onSelectProfile = {},
            onSafeExitToHome = {},
            onToggleUsbAdb = {},
            onOpenMotionTab = {},
            onOpenInspectorTab = {},
            onCopyWirelessIp = {},
            onSelectAutoRevertMinutes = {},
            onOpenCustomAutoRevert = {}
        )
    }
}

@Preview(showBackground = true, name = "Hero Card · Desk Rig (Obsidian)")
@Composable
private fun MinimalHeroCardDeskRigPreview() {
    ComponentPreviewCanvas(colorTheme = RigColorTheme.OBSIDIAN) {
        MinimalHeroCard(
            rig = RigState(
                hasPermission = true,
                activeProfile = RigProfile.DESK_RIG,
                isDevOptionsEnabled = true,
                isUsbDebuggingEnabled = true,
                isWirelessDebuggingEnabled = true,
                isStayAwakeEnabled = true,
                localIpAddress = "192.168.1.42",
                targetScale = 0.5f,
                autoRevertMinutes = 30
            ),
            autoRevertOptions = RigState.AUTO_REVERT_OPTIONS_MINUTES,
            onSelectProfile = {},
            onSafeExitToHome = {},
            onToggleUsbAdb = {},
            onOpenMotionTab = {},
            onOpenInspectorTab = {},
            onCopyWirelessIp = {},
            onSelectAutoRevertMinutes = {},
            onOpenCustomAutoRevert = {}
        )
    }
}

@Preview(showBackground = true, name = "Hero Card · QA Inspector & Custom Timer (Ceramic)")
@Composable
private fun MinimalHeroCardQaInspectorPreview() {
    ComponentPreviewCanvas(colorTheme = RigColorTheme.CERAMIC) {
        MinimalHeroCard(
            rig = RigState(
                hasPermission = true,
                activeProfile = RigProfile.QA_INSPECTOR,
                isDevOptionsEnabled = true,
                isShowTapsEnabled = true,
                targetScale = 2.0f,
                fontScale = 1.3f,
                autoRevertMinutes = 45
            ),
            autoRevertOptions = RigState.AUTO_REVERT_OPTIONS_MINUTES,
            onSelectProfile = {},
            onSafeExitToHome = {},
            onToggleUsbAdb = {},
            onOpenMotionTab = {},
            onOpenInspectorTab = {},
            onCopyWirelessIp = {},
            onSelectAutoRevertMinutes = {},
            onOpenCustomAutoRevert = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 720, name = "Hero Card · Bento Wide (Emerald)")
@Composable
private fun MinimalHeroCardBentoWidePreview() {
    ComponentPreviewCanvas(
        colorTheme = RigColorTheme.EMERALD,
        adaptiveInfo = RigAdaptiveInfo(
            layoutMode = RigLayoutMode.BENTO,
            windowWidthDp = 720,
            windowHeightDp = 840,
            isWideSheetLayout = true
        )
    ) {
        MinimalHeroCard(
            rig = RigState(
                hasPermission = true,
                activeProfile = RigProfile.DESK_RIG,
                isDevOptionsEnabled = true,
                isUsbDebuggingEnabled = true,
                localIpAddress = "10.0.0.18",
                targetScale = 0.5f,
                autoRevertMinutes = 15
            ),
            autoRevertOptions = RigState.AUTO_REVERT_OPTIONS_MINUTES,
            onSelectProfile = {},
            onSafeExitToHome = {},
            onToggleUsbAdb = {},
            onOpenMotionTab = {},
            onOpenInspectorTab = {},
            onCopyWirelessIp = {},
            onSelectAutoRevertMinutes = {},
            onOpenCustomAutoRevert = {}
        )
    }
}
