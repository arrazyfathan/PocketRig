package com.arrazyfathan.pocketrig.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigSectionTab
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import com.arrazyfathan.pocketrig.presentation.util.labelRes
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.ChromaticAberrationMode
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.GlassStyleScope
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.SurfaceProfile
import dev.chrisbanes.haze.glass.hazeGlass
import kotlin.math.roundToInt

internal val LiquidGlassDarkInk = Color(0xFF141624)

private fun GlassStyleScope.applyFrostedLiquidGlassOptics(tintAlpha: Float, isDark: Boolean) {
    surfaceProfile(SurfaceProfile.Squircle)
    lightPosition(Alignment.TopStart)
    optics {
        copy(
            blurRadius = OpticalSizeValue.Fixed(18.dp),
            refractionStrength = 0.28f,
            refractionDetailIntensity = 0.20f
        )
    }
    chromaticAberrationMode(ChromaticAberrationMode.Simple)
    chromaticAberrationStrength(0.06f)
    specularIntensity(if (isDark) 0.58f else 0.72f)
    ambientResponse(if (isDark) 0.62f else 0.75f)
    chromaMultiplier(1.06f)
    whitePoint(if (isDark) -0.04f else 0.10f)
    contrast(if (isDark) 0.06f else 0.03f)
    rimHighlight(
        intensity = if (isDark) 0.48f else 0.85f,
        width = 1.dp,
        sides = if (isDark) 0.20f else 0.22f
    )
    edgeOutline(
        color = Color.White.copy(alpha = if (isDark) 0.28f else 0.88f),
        width = 0.75.dp,
        topAndBottomStrength = if (isDark) 0.90f else 1.0f
    )
    tint(
        if (isDark) {
            Color(0xFF141826).copy(alpha = tintAlpha)
        } else {
            Color.White.copy(alpha = tintAlpha)
        }
    )
    fallbackColor(if (isDark) Color(0xEB141826) else Color(0xECF7F8FC))
    pressed {
        lightingIntensity(0.32f)
        refractionMultiplier(1.08f)
        whitePointDelta(0.05f)
    }
}

@Composable
internal fun rememberFrostedLiquidGlassStyle(
    shape: RoundedCornerShape,
    tintAlpha: Float = 0.62f,
    isDark: Boolean = false
): GlassStyle = remember(shape, tintAlpha, isDark) {
    GlassStyle.regular.then {
        shape(shape)
        applyFrostedLiquidGlassOptics(tintAlpha = tintAlpha, isDark = isDark)
    }
}

@Composable
internal fun rememberFrostedLiquidGlassStyle(
    shape: ContinuousRoundedCornerShape,
    tintAlpha: Float = 0.62f,
    isDark: Boolean = false
): GlassStyle = remember(shape, tintAlpha, isDark) {
    GlassStyle.regular.then {
        shape(shape)
        applyFrostedLiquidGlassOptics(tintAlpha = tintAlpha, isDark = isDark)
    }
}

@Composable
internal fun rememberFrostedLiquidGlassStrokeBrush(): Brush = remember {
    Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.92f),
            Color(0x240E1018)
        )
    )
}

@Composable
internal fun rememberFrostedLensFillBrush(accent: Color): Brush = remember(accent) {
    Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.94f),
            accent.copy(alpha = 0.10f)
        )
    )
}

@Composable
internal fun rememberFrostedLensRimBrush(accent: Color): Brush = remember(accent) {
    Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 1f),
            accent.copy(alpha = 0.22f),
            Color(0x1A0E1018),
            Color.White.copy(alpha = 0.85f)
        )
    )
}

/**
 * iOS-inspired Frosted Liquid Glass Floating Bottom Navigation Capsule (`haze-glass`)
 * with live optical refraction, prismatic specular rim, spring-gliding glass lens indicator,
 * and interactive horizontal drag scrubbing across tabs.
 */
@Composable
fun GoFloatingWhiteNavBar(
    hazeState: HazeState,
    selectedTab: RigSectionTab,
    onSelectTab: (RigSectionTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val tabs = RigSectionTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
    val latestOnSelectTab by rememberUpdatedState(onSelectTab)
    val barInteractionSource = remember { MutableInteractionSource() }
    val isBarPressed by barInteractionSource.collectIsPressedAsState()

    val navShape = remember { RoundedCornerShape(999.dp) }
    val pillShape = remember { RoundedCornerShape(999.dp) }
    val accent = palette.primaryAccent

    val barGlassStyle = rememberFrostedLiquidGlassStyle(navShape)

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(selectedIndex.toFloat()) }

    val targetFraction = if (isScrubbing) scrubFraction else selectedIndex.toFloat()
    val animatedIndex by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(
            dampingRatio = 0.76f,
            stiffness = 420f
        ),
        label = "liquidGlassTabPosition"
    )
    val indicatorScaleX by animateFloatAsState(
        targetValue = if (isScrubbing || isBarPressed) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 480f
        ),
        label = "liquidGlassLensScaleX"
    )
    val indicatorScaleY by animateFloatAsState(
        targetValue = if (isScrubbing || isBarPressed) 1.07f else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 480f
        ),
        label = "liquidGlassLensScaleY"
    )

    val outerStrokeBrush = rememberFrostedLiquidGlassStrokeBrush()
    val lensFillBrush = rememberFrostedLensFillBrush(accent)
    val lensRimBrush = rememberFrostedLensRimBrush(accent)

    val density = LocalDensity.current

    Box(
        modifier = modifier
            .padding(horizontal = 28.dp)
            .widthIn(max = 316.dp)
            .fillMaxWidth()
            .height(64.dp)
            .shadow(
                elevation = 12.dp,
                shape = navShape,
                ambientColor = Color.Black.copy(alpha = 0.14f),
                spotColor = Color.Black.copy(alpha = 0.18f)
            )
            .clip(navShape)
            .hazeGlass(
                input = HazeInput.Sources(hazeState),
                style = barGlassStyle,
                interactionSource = barInteractionSource
            )
            .border(
                width = 0.75.dp,
                brush = outerStrokeBrush,
                shape = navShape
            )
            .padding(5.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(tabs.size) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isScrubbing = true
                            val slotW = (size.width.toFloat() / tabs.size).coerceAtLeast(1f)
                            scrubFraction = ((offset.x / slotW) - 0.5f).coerceIn(0f, (tabs.size - 1).toFloat())
                        },
                        onDragCancel = {
                            isScrubbing = false
                        },
                        onDragEnd = {
                            val snapped = scrubFraction.roundToInt().coerceIn(0, tabs.lastIndex)
                            isScrubbing = false
                            latestOnSelectTab(tabs[snapped])
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val slotW = (size.width.toFloat() / tabs.size).coerceAtLeast(1f)
                            val nextFraction = ((change.position.x / slotW) - 0.5f)
                                .coerceIn(0f, (tabs.size - 1).toFloat())
                            scrubFraction = nextFraction
                            val hoveredIndex = nextFraction.roundToInt().coerceIn(0, tabs.lastIndex)
                            latestOnSelectTab(tabs[hoveredIndex])
                        }
                    )
                }
        ) {
            val slotWidthDp = maxWidth / tabs.size
            val slotWidthPx = with(density) { slotWidthDp.toPx() }
            val indicatorOffsetPx = (animatedIndex * slotWidthPx).roundToInt()

            // Gliding Frosted Liquid Glass Lens Indicator Pill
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
                        elevation = 4.dp,
                        shape = pillShape,
                        ambientColor = Color.Black.copy(alpha = 0.10f),
                        spotColor = Color.Black.copy(alpha = 0.14f)
                    )
                    .clip(pillShape)
                    .background(Color.White.copy(alpha = 0.86f))
                    .background(lensFillBrush)
                    .border(
                        width = 0.75.dp,
                        brush = lensRimBrush,
                        shape = pillShape
                    )
            )

            // Tab Icons & Labels
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = tab == selectedTab
                    val icon: ImageVector = when (tab) {
                        RigSectionTab.WORKSTATION -> RigIcons.Terminal
                        RigSectionTab.INSPECTOR -> RigIcons.Layers
                        RigSectionTab.MOTION -> RigIcons.SpeedGauge
                    }
                    val activeTint = palette.primaryAccent
                    val inactiveTint = LiquidGlassDarkInk.copy(alpha = 0.72f)
                    val contentTint by animateColorAsState(
                        targetValue = if (selected) activeTint else inactiveTint,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "liquidGlassTabTint"
                    )
                    val itemScale by animateFloatAsState(
                        targetValue = if (selected) 1.03f else 0.96f,
                        animationSpec = spring(
                            dampingRatio = 0.78f,
                            stiffness = 440f
                        ),
                        label = "liquidGlassTabScale"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(pillShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectTab(tab) }
                            )
                            .graphicsLayer {
                                scaleX = itemScale
                                scaleY = itemScale
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
                    ) {
                        val tabLabel = stringResource(tab.labelRes())
                        Icon(
                            imageVector = icon,
                            contentDescription = tabLabel,
                            tint = contentTint,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = tabLabel,
                            style = MaterialTheme.typography.labelMediumEmphasized.copy(
                                fontSize = 10.5.sp,
                                letterSpacing = 0.15.sp
                            ),
                            color = contentTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Crisp off-white floating control deck squircle card.
 */
@Composable
fun GoOffWhiteDeckCard(
    modifier: Modifier = Modifier,
    shape: Shape = ContinuousRoundedCornerShape(32.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalRigPalette.current
    Box(
        modifier = modifier
            .shadow(
                elevation = if (palette.isLightCanvas) 6.dp else 10.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (palette.isLightCanvas) 0.08f else 0.18f),
                spotColor = Color.Black.copy(alpha = if (palette.isLightCanvas) 0.12f else 0.24f)
            )
            .clip(shape)
            .background(palette.sheetBg)
            .then(
                if (palette.isLightCanvas) {
                    Modifier.border(1.dp, Color(0xFFE2E4EE), shape)
                } else {
                    Modifier
                }
            ),
        content = content
    )
}

/**
 * Translucent theme-adapted squircle card directly on the canvas (adapts cleanly to all 9 themes).
 */
@Composable
fun GoCobaltGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = ContinuousRoundedCornerShape(26.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalRigPalette.current
    val borderBrush = Brush.verticalGradient(
        colors = listOf(palette.glassCardBorderTop, palette.glassCardBorderBottom)
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.glassCardTop, palette.glassCardBottom)
                )
            )
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

/**
 * Crisp white floating action pill button.
 */
@Composable
fun GoWhitePillButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val palette = LocalRigPalette.current
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.12f),
                spotColor = Color.Black.copy(alpha = 0.16f)
            )
            .clip(shape)
            .background(palette.sheetPillBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Subtle horizontal dashed separator line matching the active theme.
 */
@Composable
fun GoDashedDivider(modifier: Modifier = Modifier, color: Color = LocalRigPalette.current.dividerColor) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
    ) {
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f), 0f)
        )
    }
}

/**
 * Clean high-contrast pill toggle switch with adaptive thumb contrast, crisp track border,
 * and an active ON state indicator.
 */
@Composable
fun GoClubSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    activeTrackColor: Color = LocalRigPalette.current.switchActiveTrack,
    inactiveTrackColor: Color = LocalRigPalette.current.switchInactiveTrack
) {
    val palette = LocalRigPalette.current
    val useDarkThumbWhenActive = activeTrackColor.luminance() > 0.52f
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f),
        label = "goSwitchProgress"
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) activeTrackColor else inactiveTrackColor,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "goSwitchTrack"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked && useDarkThumbWhenActive) Color(0xFF11131D) else Color.White,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "goSwitchThumb"
    )
    val trackBorderColor by animateColorAsState(
        targetValue = when {
            checked -> Color.White.copy(alpha = 0.42f)
            palette.isLightCanvas -> Color(0x220E1018)
            else -> Color.White.copy(alpha = 0.28f)
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "goSwitchBorder"
    )

    val switchStateDesc = stringResource(if (checked) R.string.common_on else R.string.common_off)
    val clickMod = if (onCheckedChange != null) {
        modifier
            .semantics {
                role = Role.Switch
                stateDescription = switchStateDesc
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onCheckedChange(!checked) }
            )
    } else {
        modifier
    }

    Canvas(modifier = clickMod.size(width = 54.dp, height = 31.dp)) {
        val w = size.width
        val h = size.height
        val corner = CornerRadius(h / 2f, h / 2f)
        val strokeW = 1.dp.toPx()

        drawRoundRect(
            color = trackColor,
            size = Size(w, h),
            cornerRadius = corner
        )
        drawRoundRect(
            color = trackBorderColor,
            topLeft = Offset(strokeW / 2f, strokeW / 2f),
            size = Size(w - strokeW, h - strokeW),
            cornerRadius = corner,
            style = Stroke(width = strokeW)
        )

        // Crisp ON "|" indicator on left side of track as switch activates
        if (progress > 0.25f) {
            val indicatorAlpha = ((progress - 0.25f) / 0.75f).coerceIn(0f, 1f) * 0.92f
            val indicatorColor = (if (useDarkThumbWhenActive) Color(0xFF11131D) else Color.White)
                .copy(alpha = indicatorAlpha)
            val ix = 11.dp.toPx()
            drawLine(
                color = indicatorColor,
                start = Offset(ix, h * 0.34f),
                end = Offset(ix, h * 0.66f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        val thumbW = h * 0.90f
        val thumbH = h - 5.dp.toPx()
        val pad = 2.5.dp.toPx()
        val leftX = pad + (w - thumbW - pad * 2f) * progress
        val thumbCorner = CornerRadius(thumbH / 2f, thumbH / 2f)

        drawRoundRect(
            color = Color.Black.copy(alpha = 0.26f),
            topLeft = Offset(leftX, pad + 1.2.dp.toPx()),
            size = Size(thumbW, thumbH),
            cornerRadius = thumbCorner
        )
        drawRoundRect(
            color = thumbColor,
            topLeft = Offset(leftX, pad),
            size = Size(thumbW, thumbH),
            cornerRadius = thumbCorner
        )
    }
}

/**
 * Ascending Graduated Stepped Bar Selector for numeric scale presets (Motion Scale & Font Scale).
 */
@Composable
fun <T> GoSteppedBarGauge(
    items: List<T>,
    selectedIndex: Int,
    labelOf: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = LocalRigPalette.current.sheetInk
) {
    val palette = LocalRigPalette.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            items.forEachIndexed { index, item ->
                val isFilled = selectedIndex >= 0 && index <= selectedIndex
                val isCurrent = index == selectedIndex
                val heightFraction = 0.34f + 0.66f * ((index + 1).toFloat() / items.size.toFloat())
                val barColor by animateColorAsState(
                    targetValue = when {
                        isCurrent -> activeColor
                        isFilled -> activeColor.copy(alpha = 0.78f)
                        else -> palette.sheetTrack
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "stepBarColor_$index"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(ContinuousRoundedCornerShape(8.dp))
                        .clickable { onSelect(item) },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.74f)
                            .fillMaxHeight(heightFraction)
                            .clip(RoundedCornerShape(999.dp))
                            .background(barColor)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEachIndexed { index, item ->
                val isCurrent = index == selectedIndex
                Text(
                    text = labelOf(item),
                    style = MonoTelemetryStyle.copy(
                        fontSize = 11.sp,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isCurrent) activeColor else palette.sheetInkMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(item) }
                )
            }
        }
    }
}
