package com.arrazyfathan.pocketrig.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigSectionTab
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import com.arrazyfathan.pocketrig.presentation.util.labelRes
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass
import dev.chrisbanes.haze.glass.material3.material3

/**
 * Frosted White Liquid Glass Floating Bottom Navigation Capsule (`haze-glass`)
 * with a crisp, theme-colored selected menu pill and subtle glossy rim.
 */
@Composable
fun GoFloatingWhiteNavBar(
    hazeState: HazeState,
    selectedTab: RigSectionTab,
    onSelectTab: (RigSectionTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val navShape = RoundedCornerShape(999.dp)
    val pillShape = RoundedCornerShape(999.dp)
    val barGlassStyle = GlassStyle.regular.material3(
        tint = Color.White.copy(alpha = if (palette.isLightCanvas) 0.82f else 0.74f)
    ).then {
        shape(navShape)
    }

    Box(
        modifier = modifier
            .padding(horizontal = 32.dp)
            .widthIn(max = 312.dp)
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = navShape,
                ambientColor = Color.Black.copy(alpha = if (palette.isLightCanvas) 0.10f else 0.18f),
                spotColor = Color.Black.copy(alpha = if (palette.isLightCanvas) 0.14f else 0.24f)
            )
            .clip(navShape)
            .hazeGlass(
                input = HazeInput.Sources(hazeState),
                style = barGlassStyle
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = if (palette.isLightCanvas) {
                        listOf(
                            Color.White.copy(alpha = 0.95f),
                            Color(0x260E1018)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.78f),
                            Color.White.copy(alpha = 0.26f)
                        )
                    }
                ),
                shape = navShape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RigSectionTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val icon: ImageVector = when (tab) {
                    RigSectionTab.WORKSTATION -> RigIcons.Terminal
                    RigSectionTab.INSPECTOR -> RigIcons.Layers
                    RigSectionTab.MOTION -> RigIcons.SpeedGauge
                }
                val contentTint by animateColorAsState(
                    targetValue = if (selected) {
                        palette.onPrimaryAccent
                    } else {
                        Color(0xFF141624).copy(alpha = 0.74f)
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "whiteNavIconTint"
                )

                val selectedPillModifier = if (selected) {
                    Modifier
                        .shadow(
                            elevation = 6.dp,
                            shape = pillShape,
                            ambientColor = palette.primaryAccent.copy(alpha = 0.30f),
                            spotColor = palette.primaryAccent.copy(alpha = 0.42f)
                        )
                        .clip(pillShape)
                        .background(palette.primaryAccent)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.18f),
                                    Color.Transparent
                                )
                            )
                        )
                        .border(
                            width = 1.25.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.52f),
                                    Color.White.copy(alpha = 0.14f)
                                )
                            ),
                            shape = pillShape
                        )
                } else {
                    Modifier.clip(pillShape)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .then(selectedPillModifier)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 11.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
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

/**
 * Crisp off-white floating control deck card.
 */
@Composable
fun GoOffWhiteDeckCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(32.dp),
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
 * Translucent theme-adapted card directly on the canvas (adapts cleanly to all 9 themes).
 */
@Composable
fun GoCobaltGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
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
                        .clip(RoundedCornerShape(8.dp))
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
