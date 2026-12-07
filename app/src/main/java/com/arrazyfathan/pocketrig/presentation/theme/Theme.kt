package com.arrazyfathan.pocketrig.presentation.theme

import android.app.Activity
import android.os.Build
import androidx.annotation.StyleRes
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffectsConfig
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape

@StyleRes
fun RigColorTheme.splashThemeRes(): Int = when (this) {
    RigColorTheme.COBALT -> R.style.Theme_PocketRig_Splash_Cobalt
    RigColorTheme.MIDNIGHT_BLUE -> R.style.Theme_PocketRig_Splash_Midnight
    RigColorTheme.SKY_BLUE -> R.style.Theme_PocketRig_Splash_Sky
    RigColorTheme.OBSIDIAN -> R.style.Theme_PocketRig_Splash_Obsidian
    RigColorTheme.CERAMIC -> R.style.Theme_PocketRig_Splash_Ceramic
    RigColorTheme.EMERALD -> R.style.Theme_PocketRig_Splash_Emerald
    RigColorTheme.SUNSET -> R.style.Theme_PocketRig_Splash_Sunset
    RigColorTheme.VIOLET -> R.style.Theme_PocketRig_Splash_Violet
    RigColorTheme.CYBER_CYAN -> R.style.Theme_PocketRig_Splash_Cyan
}

@Immutable
data class RigCobaltPalette(
    val isDark: Boolean,
    val isLightCanvas: Boolean,
    val canvasTop: Color,
    val canvasMid: Color,
    val canvasBottom: Color,
    val primaryAccent: Color,
    val onPrimaryAccent: Color,
    val onCanvasPrimary: Color,
    val onCanvasSecondary: Color,
    val sheetBg: Color,
    val sheetPillBg: Color,
    val sheetInk: Color,
    val sheetInkMuted: Color,
    val sheetTrack: Color,
    val glassCardTop: Color,
    val glassCardBottom: Color,
    val glassCardBorderTop: Color,
    val glassCardBorderBottom: Color,
    val controlIconBg: Color,
    val controlIconBgActive: Color,
    val dividerColor: Color,
    val topBarGlassTint: Color,
    val switchActiveTrack: Color,
    val switchInactiveTrack: Color,
    val tangerine: Color,
    val acidLime: Color,
    val iceCyan: Color,
    val warmYellow: Color,
    val swatchTop: Color,
    val swatchBottom: Color,
    val swatchAaColor: Color
)

fun paletteForTheme(theme: RigColorTheme): RigCobaltPalette = when (theme) {
    RigColorTheme.COBALT -> CobaltPalette
    RigColorTheme.MIDNIGHT_BLUE -> MidnightBluePalette
    RigColorTheme.SKY_BLUE -> SkyBluePalette
    RigColorTheme.OBSIDIAN -> ObsidianPalette
    RigColorTheme.CERAMIC -> CeramicPalette
    RigColorTheme.EMERALD -> EmeraldPalette
    RigColorTheme.SUNSET -> SunsetPalette
    RigColorTheme.VIOLET -> VioletPalette
    RigColorTheme.CYBER_CYAN -> CyberCyanPalette
}

private val CobaltPalette = RigCobaltPalette(
    isDark = false,
    isLightCanvas = false,
    canvasTop = CobaltCanvasTop,
    canvasMid = CobaltCanvasMid,
    canvasBottom = CobaltCanvasBottom,
    primaryAccent = CobaltPrimaryAccent,
    onPrimaryAccent = Color.White,
    onCanvasPrimary = Color.White,
    onCanvasSecondary = CobaltOnCanvasSecondary,
    sheetBg = CobaltSheetBg,
    sheetPillBg = Color.White,
    sheetInk = RigInkBase,
    sheetInkMuted = CobaltSheetInkMuted,
    sheetTrack = CobaltSheetTrack,
    glassCardTop = CobaltGlassCardTop,
    glassCardBottom = CobaltGlassCardBottom,
    glassCardBorderTop = CobaltGlassBorderTop,
    glassCardBorderBottom = CobaltGlassBorderBottom,
    controlIconBg = CobaltControlIconBg,
    controlIconBgActive = CobaltControlIconBgActive,
    dividerColor = CobaltDivider,
    topBarGlassTint = CobaltTopBarGlassTint,
    switchActiveTrack = RigStatusSuccess,
    switchInactiveTrack = CobaltSwitchInactiveTrack,
    tangerine = GoTangerine,
    acidLime = GoAcidLime,
    iceCyan = GoIceCyan,
    warmYellow = GoWarmYellow,
    swatchTop = CobaltSwatchTop,
    swatchBottom = CobaltSwatchBottom,
    swatchAaColor = Color.White
)

private val MidnightBluePalette = RigCobaltPalette(
    isDark = true,
    isLightCanvas = false,
    canvasTop = MidnightCanvasTop,
    canvasMid = MidnightCanvasMid,
    canvasBottom = MidnightCanvasBottom,
    primaryAccent = MidnightPrimaryAccent,
    onPrimaryAccent = Color.White,
    onCanvasPrimary = Color.White,
    onCanvasSecondary = MidnightOnCanvasSecondary,
    sheetBg = MidnightSheetBg,
    sheetPillBg = Color.White,
    sheetInk = RigInkBase,
    sheetInkMuted = MidnightSheetInkMuted,
    sheetTrack = MidnightSheetTrack,
    glassCardTop = MidnightGlassCardTop,
    glassCardBottom = MidnightGlassCardBottom,
    glassCardBorderTop = MidnightGlassBorderTop,
    glassCardBorderBottom = MidnightGlassBorderBottom,
    controlIconBg = CobaltControlIconBg,
    controlIconBgActive = MidnightControlIconBgActive,
    dividerColor = CobaltDivider,
    topBarGlassTint = MidnightTopBarGlassTint,
    switchActiveTrack = MidnightSwitchActiveTrack,
    switchInactiveTrack = MidnightSwitchInactiveTrack,
    tangerine = GoTangerineBright,
    acidLime = GoAcidLime,
    iceCyan = MidnightIceCyan,
    warmYellow = GoWarmYellow,
    swatchTop = MidnightCanvasTop,
    swatchBottom = MidnightSwatchBottom,
    swatchAaColor = MidnightSwatchAa
)

private val SkyBluePalette = RigCobaltPalette(
    isDark = false,
    isLightCanvas = false,
    canvasTop = SkyCanvasTop,
    canvasMid = SkyCanvasMid,
    canvasBottom = SkyCanvasBottom,
    primaryAccent = SkyPrimaryAccent,
    onPrimaryAccent = Color.White,
    onCanvasPrimary = Color.White,
    onCanvasSecondary = SkyOnCanvasSecondary,
    sheetBg = MidnightSheetBg,
    sheetPillBg = Color.White,
    sheetInk = RigInkBase,
    sheetInkMuted = SkySheetInkMuted,
    sheetTrack = SkySheetTrack,
    glassCardTop = SkyGlassCardTop,
    glassCardBottom = SkyGlassCardBottom,
    glassCardBorderTop = SkyGlassBorderTop,
    glassCardBorderBottom = SkyGlassBorderBottom,
    controlIconBg = SkyControlIconBg,
    controlIconBgActive = SkyControlIconBgActive,
    dividerColor = SkyDivider,
    topBarGlassTint = SkyTopBarGlassTint,
    switchActiveTrack = SkySwitchActiveTrack,
    switchInactiveTrack = SkySwitchInactiveTrack,
    tangerine = GoTangerine,
    acidLime = GoAcidLime,
    iceCyan = SkyIceCyan,
    warmYellow = GoWarmYellow,
    swatchTop = SkySwatchTop,
    swatchBottom = SkySwatchBottom,
    swatchAaColor = Color.White
)

private val ObsidianPalette = RigCobaltPalette(
    isDark = true,
    isLightCanvas = false,
    canvasTop = ObsidianCanvasTop,
    canvasMid = ObsidianCanvasMid,
    canvasBottom = ObsidianCanvasBottom,
    primaryAccent = ObsidianPrimaryAccent,
    onPrimaryAccent = Color.White,
    onCanvasPrimary = Color.White,
    onCanvasSecondary = ObsidianOnCanvasSecondary,
    sheetBg = ObsidianSheetBg,
    sheetPillBg = Color.White,
    sheetInk = ObsidianSheetInk,
    sheetInkMuted = ObsidianSheetInkMuted,
    sheetTrack = ObsidianSheetTrack,
    glassCardTop = ObsidianGlassCardTop,
    glassCardBottom = ObsidianGlassCardBottom,
    glassCardBorderTop = ObsidianGlassBorderTop,
    glassCardBorderBottom = ObsidianGlassBorderBottom,
    controlIconBg = ObsidianControlIconBg,
    controlIconBgActive = ObsidianControlIconBgActive,
    dividerColor = ObsidianDivider,
    topBarGlassTint = ObsidianTopBarGlassTint,
    switchActiveTrack = ObsidianSwitchActiveTrack,
    switchInactiveTrack = ObsidianSwitchInactiveTrack,
    tangerine = GoTangerineBright,
    acidLime = GoAcidLime,
    iceCyan = GoIceCyan,
    warmYellow = GoWarmYellow,
    swatchTop = ObsidianSwatchTop,
    swatchBottom = ObsidianSwatchBottom,
    swatchAaColor = Color.White
)

private val CeramicPalette = RigCobaltPalette(
    isDark = false,
    isLightCanvas = true,
    canvasTop = CeramicCanvasTop,
    canvasMid = CeramicCanvasMid,
    canvasBottom = CeramicCanvasBottom,
    primaryAccent = CeramicPrimaryAccent,
    onPrimaryAccent = Color.White,
    onCanvasPrimary = CeramicInk,
    onCanvasSecondary = CeramicOnCanvasSecondary,
    sheetBg = Color.White,
    sheetPillBg = CeramicSheetPillBg,
    sheetInk = CeramicInk,
    sheetInkMuted = CeramicSheetInkMuted,
    sheetTrack = CeramicSheetTrack,
    glassCardTop = CeramicGlassCardTop,
    glassCardBottom = CeramicGlassCardBottom,
    glassCardBorderTop = Color.White,
    glassCardBorderBottom = CeramicGlassBorderBottom,
    controlIconBg = CeramicControlIconBg,
    controlIconBgActive = CeramicPrimaryAccent,
    dividerColor = CeramicSheetTrack,
    topBarGlassTint = CeramicTopBarGlassTint,
    switchActiveTrack = CeramicSwitchActiveTrack,
    switchInactiveTrack = CeramicSwitchInactiveTrack,
    tangerine = CeramicTangerine,
    acidLime = CeramicAcidLime,
    iceCyan = CeramicIceCyan,
    warmYellow = CeramicWarmYellow,
    swatchTop = Color.White,
    swatchBottom = CeramicSwatchBottom,
    swatchAaColor = CeramicInk
)

private val EmeraldPalette = RigCobaltPalette(
    isDark = true,
    isLightCanvas = false,
    canvasTop = EmeraldCanvasTop,
    canvasMid = EmeraldCanvasMid,
    canvasBottom = EmeraldCanvasBottom,
    primaryAccent = EmeraldPrimaryAccent,
    onPrimaryAccent = Color.White,
    onCanvasPrimary = Color.White,
    onCanvasSecondary = EmeraldOnCanvasSecondary,
    sheetBg = EmeraldSheetBg,
    sheetPillBg = Color.White,
    sheetInk = EmeraldSheetInk,
    sheetInkMuted = EmeraldSheetInkMuted,
    sheetTrack = EmeraldSheetTrack,
    glassCardTop = EmeraldGlassCardTop,
    glassCardBottom = EmeraldGlassCardBottom,
    glassCardBorderTop = EmeraldGlassBorderTop,
    glassCardBorderBottom = MidnightGlassBorderBottom,
    controlIconBg = CobaltControlIconBg,
    controlIconBgActive = EmeraldControlIconBgActive,
    dividerColor = CobaltDivider,
    topBarGlassTint = EmeraldTopBarGlassTint,
    switchActiveTrack = EmeraldSwitchActiveTrack,
    switchInactiveTrack = CobaltSwitchInactiveTrack,
    tangerine = GoTangerineBright,
    acidLime = EmeraldAcidLime,
    iceCyan = EmeraldIceCyan,
    warmYellow = GoWarmYellow,
    swatchTop = EmeraldCanvasTop,
    swatchBottom = EmeraldSwatchBottom,
    swatchAaColor = EmeraldSwatchAa
)

private val SunsetPalette = RigCobaltPalette(
    isDark = false,
    isLightCanvas = false,
    canvasTop = SunsetCanvasTop,
    canvasMid = SunsetCanvasMid,
    canvasBottom = SunsetCanvasBottom,
    primaryAccent = SunsetPrimaryAccent,
    onPrimaryAccent = Color.White,
    onCanvasPrimary = Color.White,
    onCanvasSecondary = SunsetOnCanvasSecondary,
    sheetBg = SunsetSheetBg,
    sheetPillBg = Color.White,
    sheetInk = SunsetSheetInk,
    sheetInkMuted = SunsetSheetInkMuted,
    sheetTrack = SunsetSheetTrack,
    glassCardTop = SkyGlassCardTop,
    glassCardBottom = SunsetGlassCardBottom,
    glassCardBorderTop = SunsetGlassBorderTop,
    glassCardBorderBottom = SkyGlassBorderBottom,
    controlIconBg = SkyControlIconBg,
    controlIconBgActive = SkyControlIconBgActive,
    dividerColor = SunsetDivider,
    topBarGlassTint = SunsetTopBarGlassTint,
    switchActiveTrack = RigStatusSuccess,
    switchInactiveTrack = SkySwitchInactiveTrack,
    tangerine = SunsetTangerine,
    acidLime = SunsetAcidLime,
    iceCyan = SunsetIceCyan,
    warmYellow = SunsetWarmYellow,
    swatchTop = SunsetSwatchTop,
    swatchBottom = SunsetSwatchBottom,
    swatchAaColor = SunsetSwatchAa
)

private val VioletPalette = RigCobaltPalette(
    isDark = false,
    isLightCanvas = false,
    canvasTop = VioletCanvasTop,
    canvasMid = VioletCanvasMid,
    canvasBottom = VioletCanvasBottom,
    primaryAccent = VioletPrimaryAccent,
    onPrimaryAccent = Color.White,
    onCanvasPrimary = Color.White,
    onCanvasSecondary = SkyOnCanvasSecondary,
    sheetBg = VioletSheetBg,
    sheetPillBg = Color.White,
    sheetInk = VioletSheetInk,
    sheetInkMuted = VioletSheetInkMuted,
    sheetTrack = VioletSheetTrack,
    glassCardTop = SkyGlassCardTop,
    glassCardBottom = SunsetGlassCardBottom,
    glassCardBorderTop = CobaltGlassBorderTop,
    glassCardBorderBottom = CobaltGlassBorderBottom,
    controlIconBg = SkyControlIconBg,
    controlIconBgActive = SkyControlIconBgActive,
    dividerColor = VioletDivider,
    topBarGlassTint = VioletTopBarGlassTint,
    switchActiveTrack = VioletSwitchActiveTrack,
    switchInactiveTrack = CobaltSwitchInactiveTrack,
    tangerine = GoTangerineBright,
    acidLime = GoAcidLime,
    iceCyan = VioletIceCyan,
    warmYellow = GoWarmYellow,
    swatchTop = VioletSwatchTop,
    swatchBottom = VioletSwatchBottom,
    swatchAaColor = VioletSwatchAa
)

private val CyberCyanPalette = RigCobaltPalette(
    isDark = true,
    isLightCanvas = false,
    canvasTop = CyberCyanCanvasTop,
    canvasMid = CyberCyanCanvasMid,
    canvasBottom = CyberCyanCanvasBottom,
    primaryAccent = CyberCyanPrimaryAccent,
    onPrimaryAccent = Color.White,
    onCanvasPrimary = Color.White,
    onCanvasSecondary = CyberCyanOnCanvasSecondary,
    sheetBg = CyberCyanSheetBg,
    sheetPillBg = Color.White,
    sheetInk = CyberCyanSheetInk,
    sheetInkMuted = CyberCyanSheetInkMuted,
    sheetTrack = CyberCyanSheetTrack,
    glassCardTop = CyberCyanGlassCardTop,
    glassCardBottom = CyberCyanGlassCardBottom,
    glassCardBorderTop = CyberCyanGlassBorderTop,
    glassCardBorderBottom = MidnightGlassBorderBottom,
    controlIconBg = CyberCyanControlIconBg,
    controlIconBgActive = CyberCyanControlIconBgActive,
    dividerColor = CyberCyanDivider,
    topBarGlassTint = CyberCyanTopBarGlassTint,
    switchActiveTrack = CyberCyanSwitchActiveTrack,
    switchInactiveTrack = CyberCyanSwitchInactiveTrack,
    tangerine = GoTangerineBright,
    acidLime = CyberCyanAccentBright,
    iceCyan = CyberCyanAccentBright,
    warmYellow = GoWarmYellow,
    swatchTop = CyberCyanSwatchTop,
    swatchBottom = CyberCyanSwatchBottom,
    swatchAaColor = CyberCyanAccentBright
)

val LocalRigPalette = staticCompositionLocalOf { paletteForTheme(RigColorTheme.COBALT) }
val LocalRigSurfaceEffects = staticCompositionLocalOf { RigSurfaceEffectsConfig.DEFAULT }

val PocketRigShapes = Shapes(
    extraSmall = ContinuousRoundedCornerShape(12.dp),
    small = ContinuousRoundedCornerShape(16.dp),
    medium = ContinuousRoundedCornerShape(22.dp),
    large = ContinuousRoundedCornerShape(28.dp),
    extraLarge = ContinuousRoundedCornerShape(32.dp)
)

@Composable
fun PocketRigTheme(
    colorTheme: RigColorTheme = RigColorTheme.COBALT,
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    surfaceEffects: RigSurfaceEffectsConfig = RigSurfaceEffectsConfig.DEFAULT,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val basePalette = paletteForTheme(colorTheme)

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        basePalette.isDark -> darkColorScheme(
            primary = basePalette.primaryAccent,
            onPrimary = basePalette.onPrimaryAccent,
            background = basePalette.canvasTop,
            onBackground = basePalette.onCanvasPrimary,
            surface = basePalette.sheetBg,
            onSurface = basePalette.sheetInk
        )

        else -> lightColorScheme(
            primary = basePalette.primaryAccent,
            onPrimary = basePalette.onPrimaryAccent,
            background = basePalette.canvasMid,
            onBackground = basePalette.onCanvasPrimary,
            surface = basePalette.sheetBg,
            onSurface = basePalette.sheetInk
        )
    }

    val palette = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        basePalette.copy(
            canvasTop = colorScheme.primary,
            canvasMid = colorScheme.primary,
            canvasBottom = colorScheme.primaryContainer,
            primaryAccent = colorScheme.primary,
            topBarGlassTint = colorScheme.primary.copy(alpha = 0.82f)
        )
    } else {
        basePalette
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = palette.isLightCanvas
            insetsController.isAppearanceLightNavigationBars = palette.isLightCanvas
        }
    }

    CompositionLocalProvider(
        LocalRigPalette provides palette,
        LocalRigSurfaceEffects provides surfaceEffects
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = PocketRigShapes,
            typography = PocketRigTypography,
            content = content
        )
    }
}
