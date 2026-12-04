package com.arrazyfathan.pocketrig.presentation.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.annotation.StyleRes
import androidx.core.view.WindowCompat
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme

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
    val swatchAaColor: Color,
)

fun paletteForTheme(theme: RigColorTheme): RigCobaltPalette = when (theme) {
    RigColorTheme.COBALT -> RigCobaltPalette(
        isDark = false,
        isLightCanvas = false,
        canvasTop = Color(0xFF2F34FF),
        canvasMid = Color(0xFF272BFF),
        canvasBottom = Color(0xFF1D20E6),
        primaryAccent = Color(0xFF272BFF),
        onPrimaryAccent = Color.White,
        onCanvasPrimary = Color.White,
        onCanvasSecondary = Color(0xBDFFFFFF),
        sheetBg = Color(0xFFF3F4FA),
        sheetPillBg = Color.White,
        sheetInk = Color(0xFF0E1018),
        sheetInkMuted = Color(0xFF7B7E91),
        sheetTrack = Color(0xFFD6D8E5),
        glassCardTop = Color(0x367594FF),
        glassCardBottom = Color(0x1E6584FF),
        glassCardBorderTop = Color(0x52FFFFFF),
        glassCardBorderBottom = Color(0x18FFFFFF),
        controlIconBg = Color(0x20FFFFFF),
        controlIconBgActive = Color(0x38FFFFFF),
        dividerColor = Color(0x28FFFFFF),
        topBarGlassTint = Color(0xCC292EFF),
        switchActiveTrack = Color(0xFF00C86F),
        switchInactiveTrack = Color(0x36FFFFFF),
        tangerine = GoTangerine,
        acidLime = GoAcidLime,
        iceCyan = GoIceCyan,
        warmYellow = GoWarmYellow,
        swatchTop = Color(0xFF3A44FF),
        swatchBottom = Color(0xFF1F22E6),
        swatchAaColor = Color.White,
    )

    RigColorTheme.MIDNIGHT_BLUE -> RigCobaltPalette(
        isDark = true,
        isLightCanvas = false,
        canvasTop = Color(0xFF070A16),
        canvasMid = Color(0xFF102052),
        canvasBottom = Color(0xFF286BFF),
        primaryAccent = Color(0xFF2B6BFF),
        onPrimaryAccent = Color.White,
        onCanvasPrimary = Color.White,
        onCanvasSecondary = Color(0xB3DCE6FF),
        sheetBg = Color(0xFFF4F6FC),
        sheetPillBg = Color.White,
        sheetInk = Color(0xFF0E1018),
        sheetInkMuted = Color(0xFF717A91),
        sheetTrack = Color(0xFFD5DCEF),
        glassCardTop = Color(0x2E3B7BFF),
        glassCardBottom = Color(0x1C2552B8),
        glassCardBorderTop = Color(0x42A3C4FF),
        glassCardBorderBottom = Color(0x14FFFFFF),
        controlIconBg = Color(0x20FFFFFF),
        controlIconBgActive = Color(0x385C9AFF),
        dividerColor = Color(0x28FFFFFF),
        topBarGlassTint = Color(0xCC090E21),
        switchActiveTrack = Color(0xFF00D074),
        switchInactiveTrack = Color(0x33FFFFFF),
        tangerine = GoTangerineBright,
        acidLime = GoAcidLime,
        iceCyan = Color(0xFF56B4FF),
        warmYellow = GoWarmYellow,
        swatchTop = Color(0xFF070A16),
        swatchBottom = Color(0xFF2E72FF),
        swatchAaColor = Color(0xFF56A0FF),
    )

    RigColorTheme.SKY_BLUE -> RigCobaltPalette(
        isDark = false,
        isLightCanvas = false,
        canvasTop = Color(0xFF6B9DFF),
        canvasMid = Color(0xFF3E6EFF),
        canvasBottom = Color(0xFF1E49EB),
        primaryAccent = Color(0xFF285BFF),
        onPrimaryAccent = Color.White,
        onCanvasPrimary = Color.White,
        onCanvasSecondary = Color(0xCCFFFFFF),
        sheetBg = Color(0xFFF4F6FC),
        sheetPillBg = Color.White,
        sheetInk = Color(0xFF0E1018),
        sheetInkMuted = Color(0xFF727A91),
        sheetTrack = Color(0xFFD6DEF2),
        glassCardTop = Color(0x33FFFFFF),
        glassCardBottom = Color(0x1CFFFFFF),
        glassCardBorderTop = Color(0x5CFFFFFF),
        glassCardBorderBottom = Color(0x1EFFFFFF),
        controlIconBg = Color(0x22FFFFFF),
        controlIconBgActive = Color(0x3CFFFFFF),
        dividerColor = Color(0x2BFFFFFF),
        topBarGlassTint = Color(0xCC5C90FF),
        switchActiveTrack = Color(0xFF00C26B),
        switchInactiveTrack = Color(0x38FFFFFF),
        tangerine = GoTangerine,
        acidLime = GoAcidLime,
        iceCyan = Color(0xFFA8E6FF),
        warmYellow = GoWarmYellow,
        swatchTop = Color(0xFF96BAFF),
        swatchBottom = Color(0xFF2554EE),
        swatchAaColor = Color.White,
    )

    RigColorTheme.OBSIDIAN -> RigCobaltPalette(
        isDark = true,
        isLightCanvas = false,
        canvasTop = Color(0xFF16171E),
        canvasMid = Color(0xFF101116),
        canvasBottom = Color(0xFF0A0B0F),
        primaryAccent = Color(0xFF181922),
        onPrimaryAccent = Color.White,
        onCanvasPrimary = Color.White,
        onCanvasSecondary = Color(0xA6FFFFFF),
        sheetBg = Color(0xFFF3F3F7),
        sheetPillBg = Color.White,
        sheetInk = Color(0xFF0F1016),
        sheetInkMuted = Color(0xFF787A88),
        sheetTrack = Color(0xFFD9DAE3),
        glassCardTop = Color(0xFF22242E),
        glassCardBottom = Color(0xFF1A1B24),
        glassCardBorderTop = Color(0x30FFFFFF),
        glassCardBorderBottom = Color(0x10FFFFFF),
        controlIconBg = Color(0x18FFFFFF),
        controlIconBgActive = Color(0x30FFFFFF),
        dividerColor = Color(0x22FFFFFF),
        topBarGlassTint = Color(0xD414151C),
        switchActiveTrack = Color(0xFF00D676),
        switchInactiveTrack = Color(0x2EFFFFFF),
        tangerine = GoTangerineBright,
        acidLime = GoAcidLime,
        iceCyan = GoIceCyan,
        warmYellow = GoWarmYellow,
        swatchTop = Color(0xFF1F2028),
        swatchBottom = Color(0xFF0E0F14),
        swatchAaColor = Color.White,
    )

    RigColorTheme.CERAMIC -> RigCobaltPalette(
        isDark = false,
        isLightCanvas = true,
        canvasTop = Color(0xFFF2F2F7),
        canvasMid = Color(0xFFEAEAF2),
        canvasBottom = Color(0xFFE1E2EC),
        primaryAccent = Color(0xFF12131A),
        onPrimaryAccent = Color.White,
        onCanvasPrimary = Color(0xFF11121A),
        onCanvasSecondary = Color(0xFF66687A),
        sheetBg = Color.White,
        sheetPillBg = Color(0xFFF3F4F8),
        sheetInk = Color(0xFF11121A),
        sheetInkMuted = Color(0xFF6E7082),
        sheetTrack = Color(0xFFE0E2EC),
        glassCardTop = Color(0xF5FFFFFF),
        glassCardBottom = Color(0xE8F8F8FC),
        glassCardBorderTop = Color(0xFFFFFFFF),
        glassCardBorderBottom = Color(0xFFD5D7E4),
        controlIconBg = Color(0xFFEBECF4),
        controlIconBgActive = Color(0xFF12131A),
        dividerColor = Color(0xFFE0E2EC),
        topBarGlassTint = Color(0xDCF0F0F6),
        switchActiveTrack = Color(0xFF0A9F5B),
        switchInactiveTrack = Color(0xFFD1D3E0),
        tangerine = Color(0xFFE85622),
        acidLime = Color(0xFF10B981),
        iceCyan = Color(0xFF0EA5E9),
        warmYellow = Color(0xFFD97706),
        swatchTop = Color(0xFFFFFFFF),
        swatchBottom = Color(0xFFE3E4EC),
        swatchAaColor = Color(0xFF11121A),
    )

    RigColorTheme.EMERALD -> RigCobaltPalette(
        isDark = true,
        isLightCanvas = false,
        canvasTop = Color(0xFF0A1B15),
        canvasMid = Color(0xFF0D523A),
        canvasBottom = Color(0xFF12C984),
        primaryAccent = Color(0xFF0A8A5B),
        onPrimaryAccent = Color.White,
        onCanvasPrimary = Color.White,
        onCanvasSecondary = Color(0xC2DCFFF0),
        sheetBg = Color(0xFFF2FAF6),
        sheetPillBg = Color.White,
        sheetInk = Color(0xFF0B1A14),
        sheetInkMuted = Color(0xFF5D786C),
        sheetTrack = Color(0xFFD1E8DD),
        glassCardTop = Color(0x2E34E89E),
        glassCardBottom = Color(0x1A0F6B49),
        glassCardBorderTop = Color(0x4A98FFD3),
        glassCardBorderBottom = Color(0x14FFFFFF),
        controlIconBg = Color(0x20FFFFFF),
        controlIconBgActive = Color(0x3C47F0AA),
        dividerColor = Color(0x28FFFFFF),
        topBarGlassTint = Color(0xCC0B221A),
        switchActiveTrack = Color(0xFFFFC928),
        switchInactiveTrack = Color(0x36FFFFFF),
        tangerine = GoTangerineBright,
        acidLime = Color(0xFF6EFFB8),
        iceCyan = Color(0xFF67E8F9),
        warmYellow = GoWarmYellow,
        swatchTop = Color(0xFF0A1B15),
        swatchBottom = Color(0xFF15D88F),
        swatchAaColor = Color(0xFF5CFFB8),
    )

    RigColorTheme.SUNSET -> RigCobaltPalette(
        isDark = false,
        isLightCanvas = false,
        canvasTop = Color(0xFFF58A4B),
        canvasMid = Color(0xFFEB5E28),
        canvasBottom = Color(0xFFD13F12),
        primaryAccent = Color(0xFFD94A18),
        onPrimaryAccent = Color.White,
        onCanvasPrimary = Color.White,
        onCanvasSecondary = Color(0xCCFFF3E8),
        sheetBg = Color(0xFFFFF8F4),
        sheetPillBg = Color.White,
        sheetInk = Color(0xFF1C120E),
        sheetInkMuted = Color(0xFF8C6B5E),
        sheetTrack = Color(0xFFF0DDD4),
        glassCardTop = Color(0x33FFFFFF),
        glassCardBottom = Color(0x1BFFFFFF),
        glassCardBorderTop = Color(0x5AFFFFFF),
        glassCardBorderBottom = Color(0x1EFFFFFF),
        controlIconBg = Color(0x22FFFFFF),
        controlIconBgActive = Color(0x3CFFFFFF),
        dividerColor = Color(0x2CFFFFFF),
        topBarGlassTint = Color(0xCCF07B3E),
        switchActiveTrack = Color(0xFF00C86F),
        switchInactiveTrack = Color(0x38FFFFFF),
        tangerine = Color(0xFFFFE184),
        acidLime = Color(0xFFFFF0A6),
        iceCyan = Color(0xFFFFD4B8),
        warmYellow = Color(0xFFFFF2B2),
        swatchTop = Color(0xFFFFBE85),
        swatchBottom = Color(0xFFDE4714),
        swatchAaColor = Color(0xFFFFF0B8),
    )

    RigColorTheme.VIOLET -> RigCobaltPalette(
        isDark = false,
        isLightCanvas = false,
        canvasTop = Color(0xFF5D4EC9),
        canvasMid = Color(0xFF7161DB),
        canvasBottom = Color(0xFF8C7CE8),
        primaryAccent = Color(0xFF6251CF),
        onPrimaryAccent = Color.White,
        onCanvasPrimary = Color.White,
        onCanvasSecondary = Color(0xCCFFFFFF),
        sheetBg = Color(0xFFF6F5FC),
        sheetPillBg = Color.White,
        sheetInk = Color(0xFF141124),
        sheetInkMuted = Color(0xFF7B7596),
        sheetTrack = Color(0xFFDFDCF0),
        glassCardTop = Color(0x33FFFFFF),
        glassCardBottom = Color(0x1BFFFFFF),
        glassCardBorderTop = Color(0x52FFFFFF),
        glassCardBorderBottom = Color(0x18FFFFFF),
        controlIconBg = Color(0x22FFFFFF),
        controlIconBgActive = Color(0x3CFFFFFF),
        dividerColor = Color(0x2AFFFFFF),
        topBarGlassTint = Color(0xCC6253CC),
        switchActiveTrack = Color(0xFF00CE72),
        switchInactiveTrack = Color(0x36FFFFFF),
        tangerine = GoTangerineBright,
        acidLime = GoAcidLime,
        iceCyan = Color(0xFF8AE6FF),
        warmYellow = GoWarmYellow,
        swatchTop = Color(0xFF5B4DC7),
        swatchBottom = Color(0xFF9888F0),
        swatchAaColor = Color(0xFFEBE8FF),
    )

    RigColorTheme.CYBER_CYAN -> RigCobaltPalette(
        isDark = true,
        isLightCanvas = false,
        canvasTop = Color(0xFF0B0E14),
        canvasMid = Color(0xFF0E1722),
        canvasBottom = Color(0xFF0C2A38),
        primaryAccent = Color(0xFF0891B2),
        onPrimaryAccent = Color.White,
        onCanvasPrimary = Color.White,
        onCanvasSecondary = Color(0xB3B8E8F5),
        sheetBg = Color(0xFFF2F9FC),
        sheetPillBg = Color.White,
        sheetInk = Color(0xFF0B141A),
        sheetInkMuted = Color(0xFF5C7582),
        sheetTrack = Color(0xFFD2E5EE),
        glassCardTop = Color(0x2622D3EE),
        glassCardBottom = Color(0x14155E75),
        glassCardBorderTop = Color(0x4567E8F9),
        glassCardBorderBottom = Color(0x14FFFFFF),
        controlIconBg = Color(0x1CFFFFFF),
        controlIconBgActive = Color(0x3822D3EE),
        dividerColor = Color(0x26FFFFFF),
        topBarGlassTint = Color(0xD40B1018),
        switchActiveTrack = Color(0xFF00B8D9),
        switchInactiveTrack = Color(0x30FFFFFF),
        tangerine = GoTangerineBright,
        acidLime = Color(0xFF22D3EE),
        iceCyan = Color(0xFF22D3EE),
        warmYellow = GoWarmYellow,
        swatchTop = Color(0xFF141820),
        swatchBottom = Color(0xFF0D1117),
        swatchAaColor = Color(0xFF22D3EE),
    )
}

val LocalRigPalette = staticCompositionLocalOf { paletteForTheme(RigColorTheme.COBALT) }

val PocketRigShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun PocketRigTheme(
    colorTheme: RigColorTheme = RigColorTheme.COBALT,
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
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
            onSurface = basePalette.sheetInk,
        )
        else -> lightColorScheme(
            primary = basePalette.primaryAccent,
            onPrimary = basePalette.onPrimaryAccent,
            background = basePalette.canvasMid,
            onBackground = basePalette.onCanvasPrimary,
            surface = basePalette.sheetBg,
            onSurface = basePalette.sheetInk,
        )
    }

    val palette = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        basePalette.copy(
            canvasTop = colorScheme.primary,
            canvasMid = colorScheme.primary,
            canvasBottom = colorScheme.primaryContainer,
            primaryAccent = colorScheme.primary,
            topBarGlassTint = colorScheme.primary.copy(alpha = 0.82f),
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

    CompositionLocalProvider(LocalRigPalette provides palette) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = PocketRigShapes,
            typography = PocketRigTypography,
            content = content,
        )
    }
}
