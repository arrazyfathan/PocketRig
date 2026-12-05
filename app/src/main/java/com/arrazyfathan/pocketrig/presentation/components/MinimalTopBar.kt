package com.arrazyfathan.pocketrig.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

/**
 * Edge-to-edge top app bar with real Haze Gaussian blur (`dev.chrisbanes.haze:haze-blur`).
 * Extends cleanly behind the status bar and frosted-blurs content scrolling underneath.
 */
@Composable
fun MinimalTopBar(
    hazeState: HazeState,
    isScrolled: Boolean,
    activeProfile: RigProfile,
    isDarkTheme: Boolean,
    onOpenThemePicker: () -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val statusDotColor by animateColorAsState(
        targetValue = when (activeProfile) {
            RigProfile.POCKET_SAFE -> palette.acidLime
            RigProfile.DESK_RIG -> palette.iceCyan
            RigProfile.QA_INSPECTOR -> palette.tangerine
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "topBarStatusDot"
    )

    val blurBase = palette.canvasTop
    val blurTint = palette.canvasTop.copy(alpha = if (palette.isLightCanvas) 0.62f else 0.56f)
    val blurStyle = remember(blurBase, blurTint) {
        HazeBlurStyle {
            blurRadius(22.dp)
            backgroundColor(blurBase)
            colorEffects(listOf(HazeColorEffect.tint(blurTint)))
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isScrolled) {
                    Modifier.hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = blurStyle
                    )
                } else {
                    Modifier
                }
            )
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PocketRigAppIconBadge(
                    statusDotColor = statusDotColor,
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                    color = palette.onCanvasPrimary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Appearance swatch button (opens App Theme & App Icon sheet)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenThemePicker),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(palette.swatchTop, palette.swatchBottom)
                                )
                            )
                            .border(
                                width = 1.5.dp,
                                color = palette.onCanvasPrimary.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(7.dp)
                            )
                    )
                }

                IconButton(
                    onClick = { onToggleDarkTheme(!isDarkTheme) }
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) RigIcons.Sun else RigIcons.Moon,
                        contentDescription = stringResource(
                            if (isDarkTheme) R.string.cd_switch_light_theme else R.string.cd_switch_dark_theme
                        ),
                        tint = palette.onCanvasPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (isScrolled) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.dividerColor)
            )
        }
    }
}

/**
 * Miniature Pocket Rig app icon badge for the top bar, using the active theme gradient,
 * the stadium-cusp brand mark, and the live active-profile core status dot.
 */
@Composable
fun PocketRigAppIconBadge(statusDotColor: Color, modifier: Modifier = Modifier) {
    val palette = LocalRigPalette.current
    val isDarkMark = palette.isLightCanvas
    val markColor = if (isDarkMark) Color(0xFF16181F) else Color.White
    val badgeShape = RoundedCornerShape(9.dp)

    Box(
        modifier = modifier
            .clip(badgeShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.swatchTop, palette.swatchBottom)
                )
            )
            .border(
                width = 1.dp,
                color = palette.onCanvasPrimary.copy(alpha = 0.24f),
                shape = badgeShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(26.dp)) {
            val sx = size.width / 108f
            val sy = size.height / 108f

            val stadiumPath = Path().apply {
                fillType = PathFillType.EvenOdd
                addRoundRect(
                    RoundRect(
                        left = 14f * sx,
                        top = 29f * sy,
                        right = 94f * sx,
                        bottom = 79f * sy,
                        cornerRadius = CornerRadius(25f * sx, 25f * sy)
                    )
                )
                moveTo(39f * sx, 43f * sy)
                lineTo(69f * sx, 43f * sy)
                cubicTo(79f * sx, 43f * sy, 79f * sx, 62f * sy, 69f * sx, 62f * sy)
                cubicTo(61f * sx, 62f * sy, 56.5f * sx, 65.8f * sy, 54f * sx, 72f * sy)
                cubicTo(51.5f * sx, 65.8f * sy, 47f * sx, 62f * sy, 39f * sx, 62f * sy)
                cubicTo(29f * sx, 62f * sy, 29f * sx, 43f * sy, 39f * sx, 43f * sy)
                close()
            }

            drawPath(path = stadiumPath, color = markColor)
            drawCircle(
                color = statusDotColor,
                radius = 5.2f * sx,
                center = Offset(67.5f * sx, 52.5f * sy)
            )
        }
    }
}
