package com.arrazyfathan.pocketrig.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffect
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffectsConfig
import com.arrazyfathan.pocketrig.domain.model.RigSurfacePreset
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigSurfaceEffects
import com.arrazyfathan.pocketrig.presentation.theme.RigBrandMarkDarkInk
import com.arrazyfathan.pocketrig.presentation.theme.RigInkBase
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.glass.ChromaticAberrationMode
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.SurfaceProfile
import dev.chrisbanes.haze.glass.hazeGlass

/**
 * Edge-to-edge theme-tinted Frosted Liquid Glass top app bar (`dev.chrisbanes.haze:haze-glass`).
 * Extends cleanly behind the status bar using `palette.canvasTop` frosted tint so white
 * status bar icons and header typography stay legible across all 9 themes.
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
    val surfaceEffect = LocalRigSurfaceEffects.current.topBar
    val statusDotColor by animateColorAsState(
        targetValue = when (activeProfile) {
            RigProfile.POCKET_SAFE -> palette.acidLime
            RigProfile.DESK_RIG -> palette.iceCyan
            RigProfile.QA_INSPECTOR -> palette.tangerine
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "topBarStatusDot"
    )
    val glassProgress by animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "topBarEdgeGlassProgress"
    )

    val edgeShape = remember { RoundedCornerShape(0.dp) }
    val canvasTop = palette.canvasTop
    val isLightCanvas = palette.isLightCanvas
    val topBarGlassStyle = remember(edgeShape, canvasTop, isLightCanvas) {
        GlassStyle.regular.then {
            shape(edgeShape)
            surfaceProfile(SurfaceProfile.Squircle)
            lightPosition(Alignment.TopStart)
            optics {
                copy(
                    blurRadius = OpticalSizeValue.Fixed(18.dp),
                    refractionStrength = 0.20f,
                    refractionDetailIntensity = 0.16f
                )
            }
            chromaticAberrationMode(ChromaticAberrationMode.Simple)
            chromaticAberrationStrength(0.03f)
            specularIntensity(0f)
            ambientResponse(0.55f)
            chromaMultiplier(1.06f)
            whitePoint(if (isLightCanvas) 0.08f else 0.02f)
            contrast(0.03f)
            edgeShadow(Color.Transparent)
            rimHighlight(
                intensity = 0f,
                width = 0.dp,
                sides = 0f
            )
            edgeOutline(
                color = Color.Transparent,
                width = 0.dp,
                topAndBottomStrength = 0f
            )
            tint(canvasTop.copy(alpha = if (isLightCanvas) 0.68f else 0.64f))
            fallbackColor(canvasTop.copy(alpha = 0.92f))
        }
    }
    val topBarBlurTint = canvasTop.copy(alpha = if (isLightCanvas) 0.66f else 0.60f)
    val topBarBlurStyle = remember(canvasTop, topBarBlurTint) {
        HazeBlurStyle {
            blurRadius(18.dp)
            backgroundColor(canvasTop)
            colorEffects(listOf(HazeColorEffect.tint(topBarBlurTint)))
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        if (glassProgress > 0.01f) {
            val backdropModifier = when (surfaceEffect) {
                RigSurfaceEffect.LIQUID_GLASS -> Modifier.hazeGlass(
                    input = HazeInput.Sources(hazeState),
                    style = topBarGlassStyle
                )

                RigSurfaceEffect.BLUR -> Modifier.hazeBlur(
                    input = HazeInput.Sources(hazeState),
                    style = topBarBlurStyle
                )

                RigSurfaceEffect.MATERIAL -> Modifier.background(canvasTop)
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = glassProgress }
                    .then(backdropModifier)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 10.dp, top = 10.dp, bottom = 16.dp),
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
                        color = palette.onCanvasPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                            .clip(ContinuousRoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenThemePicker),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(ContinuousRoundedCornerShape(7.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(palette.swatchTop, palette.swatchBottom)
                                    )
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = palette.onCanvasPrimary.copy(alpha = 0.85f),
                                    shape = ContinuousRoundedCornerShape(7.dp)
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

            if (glassProgress > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .graphicsLayer { alpha = glassProgress }
                        .background(
                            if (palette.isLightCanvas) {
                                RigInkBase.copy(alpha = 0.08f)
                            } else {
                                Color.White.copy(alpha = 0.10f)
                            }
                        )
                )
            }
        }
    }
}

/**
 * Miniature Pocket Rig app icon badge for the top bar, using the active theme gradient,
 * the stadium-cusp brand mark, and the live active-profile core status dot.
 */
@Composable
fun PocketRigAppIconBadge(
    statusDotColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color = LocalRigPalette.current.onCanvasPrimary.copy(alpha = 0.24f)
) {
    val palette = LocalRigPalette.current
    val isDarkMark = palette.isLightCanvas
    val markColor = if (isDarkMark) RigBrandMarkDarkInk else Color.White
    val badgeShape = ContinuousRoundedCornerShape(9.dp)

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
                color = borderColor,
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

@Preview(showBackground = true, name = "Top Bar · Cobalt Unscrolled")
@Composable
private fun MinimalTopBarUnscrolledPreview() {
    ComponentPreviewCanvas(
        colorTheme = RigColorTheme.COBALT,
        contentPadding = 0.dp
    ) { hazeState ->
        MinimalTopBar(
            hazeState = hazeState,
            isScrolled = false,
            activeProfile = RigProfile.POCKET_SAFE,
            isDarkTheme = false,
            onOpenThemePicker = {},
            onToggleDarkTheme = {}
        )
    }
}

@Preview(showBackground = true, name = "Top Bar · Cobalt Scrolled Glass")
@Composable
private fun MinimalTopBarScrolledGlassPreview() {
    ComponentPreviewCanvas(
        colorTheme = RigColorTheme.COBALT,
        surfaceEffects = RigSurfaceEffectsConfig.forPreset(RigSurfacePreset.MAX_GLASS),
        contentPadding = 0.dp
    ) { hazeState ->
        MinimalTopBar(
            hazeState = hazeState,
            isScrolled = true,
            activeProfile = RigProfile.DESK_RIG,
            isDarkTheme = false,
            onOpenThemePicker = {},
            onToggleDarkTheme = {}
        )
    }
}

@Preview(showBackground = true, name = "Top Bar · Ceramic Light")
@Composable
private fun MinimalTopBarCeramicPreview() {
    ComponentPreviewCanvas(
        colorTheme = RigColorTheme.CERAMIC,
        contentPadding = 0.dp
    ) { hazeState ->
        MinimalTopBar(
            hazeState = hazeState,
            isScrolled = true,
            activeProfile = RigProfile.QA_INSPECTOR,
            isDarkTheme = false,
            onOpenThemePicker = {},
            onToggleDarkTheme = {}
        )
    }
}

@Preview(showBackground = true, name = "Top Bar · Obsidian Dark")
@Composable
private fun MinimalTopBarObsidianPreview() {
    ComponentPreviewCanvas(
        colorTheme = RigColorTheme.OBSIDIAN,
        contentPadding = 0.dp
    ) { hazeState ->
        MinimalTopBar(
            hazeState = hazeState,
            isScrolled = true,
            activeProfile = RigProfile.DESK_RIG,
            isDarkTheme = true,
            onOpenThemePicker = {},
            onToggleDarkTheme = {}
        )
    }
}

@Preview(showBackground = true, name = "App Icon Badge · Status Dots")
@Composable
private fun PocketRigAppIconBadgePreview() {
    Column {
        listOf(RigColorTheme.COBALT, RigColorTheme.OBSIDIAN, RigColorTheme.CERAMIC).forEach { theme ->
            ComponentPreviewCanvas(colorTheme = theme) {
                val palette = LocalRigPalette.current
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PocketRigAppIconBadge(
                        statusDotColor = palette.acidLime,
                        modifier = Modifier.size(36.dp)
                    )
                    PocketRigAppIconBadge(
                        statusDotColor = palette.iceCyan,
                        modifier = Modifier.size(36.dp)
                    )
                    PocketRigAppIconBadge(
                        statusDotColor = palette.tangerine,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}
