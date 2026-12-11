package com.arrazyfathan.pocketrig.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffect
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffectsConfig
import com.arrazyfathan.pocketrig.domain.model.RigSurfacePreset
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceTarget
import com.arrazyfathan.pocketrig.domain.model.RigToastPosition
import com.arrazyfathan.pocketrig.presentation.adaptive.RigAdaptiveSheetMaxWidth
import com.arrazyfathan.pocketrig.presentation.theme.CobaltPrimaryAccent
import com.arrazyfathan.pocketrig.presentation.theme.GabaritoFontFamily
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.RigBrandMarkDarkInk
import com.arrazyfathan.pocketrig.presentation.theme.RigDarkSheetBg
import com.arrazyfathan.pocketrig.presentation.theme.RigPreviewMintDot
import com.arrazyfathan.pocketrig.presentation.theme.RigStatusAmber
import com.arrazyfathan.pocketrig.presentation.theme.RigStatusAmberIcon
import com.arrazyfathan.pocketrig.presentation.theme.RigStatusAmberText
import com.arrazyfathan.pocketrig.presentation.theme.paletteForTheme
import com.arrazyfathan.pocketrig.presentation.util.descRes
import com.arrazyfathan.pocketrig.presentation.util.labelRes
import com.arrazyfathan.pocketrig.presentation.util.shortLabelRes
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape

private enum class AppearanceSheetTab(@StringRes val labelRes: Int) {
    COLOR_THEME(R.string.appearance_tab_theme),
    EFFECTS(R.string.appearance_tab_effects),
    APP_ICON(R.string.appearance_tab_icon)
}

/**
 * Appearance Picker Bottom Sheet with three separate tabs:
 * 1. Theme: Changes colors, wallpaper dynamic color, & toast position with zero restart.
 * 2. Effects: Tune Liquid Glass, Blur, or Material Solid via presets or per surface.
 * 3. App Icon: Customize the home screen launcher icon, with a clear restart warning.
 */
@Composable
fun ThemePickerBottomSheet(
    selectedColorTheme: RigColorTheme,
    selectedAppIconTheme: RigColorTheme,
    selectedToastPosition: RigToastPosition,
    surfaceEffects: RigSurfaceEffectsConfig,
    isDynamicColor: Boolean,
    supportsDynamicColor: Boolean,
    onSelectColorTheme: (RigColorTheme) -> Unit,
    onSelectAppIconTheme: (RigColorTheme) -> Unit,
    onSelectToastPosition: (RigToastPosition) -> Unit,
    onSelectSurfacePreset: (RigSurfacePreset) -> Unit,
    onSetSurfaceEffect: (RigSurfaceTarget, RigSurfaceEffect) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetMaxWidth = RigAdaptiveSheetMaxWidth,
        containerColor = RigDarkSheetBg,
        contentColor = Color.White,
        shape = ContinuousRoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    ) {
        ThemePickerSheetContent(
            selectedColorTheme = selectedColorTheme,
            selectedAppIconTheme = selectedAppIconTheme,
            selectedToastPosition = selectedToastPosition,
            surfaceEffects = surfaceEffects,
            isDynamicColor = isDynamicColor,
            supportsDynamicColor = supportsDynamicColor,
            onSelectColorTheme = onSelectColorTheme,
            onSelectAppIconTheme = onSelectAppIconTheme,
            onSelectToastPosition = onSelectToastPosition,
            onSelectSurfacePreset = onSelectSurfacePreset,
            onSetSurfaceEffect = onSetSurfaceEffect,
            onToggleDynamicColor = onToggleDynamicColor,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun ThemePickerSheetContent(
    selectedColorTheme: RigColorTheme,
    selectedAppIconTheme: RigColorTheme,
    selectedToastPosition: RigToastPosition,
    surfaceEffects: RigSurfaceEffectsConfig,
    isDynamicColor: Boolean,
    supportsDynamicColor: Boolean,
    onSelectColorTheme: (RigColorTheme) -> Unit,
    onSelectAppIconTheme: (RigColorTheme) -> Unit,
    onSelectToastPosition: (RigToastPosition) -> Unit,
    onSelectSurfacePreset: (RigSurfacePreset) -> Unit,
    onSetSurfaceEffect: (RigSurfaceTarget, RigSurfaceEffect) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    initialTab: AppearanceSheetTab = AppearanceSheetTab.COLOR_THEME
) {
    val palette = LocalRigPalette.current
    var activeTab by rememberSaveable { mutableStateOf(initialTab) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.appearance_title),
                style = MaterialTheme.typography.headlineMediumEmphasized,
                color = Color.White
            )
            Text(
                text = stringResource(
                    when (activeTab) {
                        AppearanceSheetTab.COLOR_THEME -> R.string.appearance_desc_theme
                        AppearanceSheetTab.EFFECTS -> R.string.appearance_desc_effects
                        AppearanceSheetTab.APP_ICON -> R.string.appearance_desc_icon
                    }
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.68f)
            )
        }

        // Segmented Switcher: App Theme vs App Icon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AppearanceSheetTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) Color.White else Color.Transparent)
                        .clickable { activeTab = tab }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = if (selected) RigDarkSheetBg else Color.White.copy(alpha = 0.72f)
                    )
                }
            }
        }

        when (activeTab) {
            AppearanceSheetTab.COLOR_THEME -> {
                if (supportsDynamicColor) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ContinuousRoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { onToggleDynamicColor(!isDynamicColor) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.appearance_dynamic_color_title),
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.appearance_dynamic_color_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.62f)
                            )
                        }
                        GoClubSwitch(
                            checked = isDynamicColor,
                            onCheckedChange = null,
                            activeTrackColor = palette.switchActiveTrack,
                            inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                        )
                    }
                }

                // 3x3 Color Theme Grid (`Aa` Gradient Swatches)
                val rows = RigColorTheme.entries.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    rows.forEach { rowThemes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            rowThemes.forEach { theme ->
                                val themePalette = paletteForTheme(theme)
                                val isSelected = !isDynamicColor && theme == selectedColorTheme
                                val tileShape = ContinuousRoundedCornerShape(22.dp)

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onSelectColorTheme(theme) },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .shadow(
                                                elevation = if (isSelected) 8.dp else 2.dp,
                                                shape = tileShape,
                                                ambientColor = themePalette.primaryAccent.copy(alpha = 0.4f),
                                                spotColor = themePalette.primaryAccent.copy(alpha = 0.5f)
                                            )
                                            .clip(tileShape)
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        themePalette.swatchTop,
                                                        themePalette.swatchBottom
                                                    )
                                                )
                                            )
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.dp,
                                                color = if (isSelected) {
                                                    Color.White
                                                } else {
                                                    Color.White.copy(alpha = 0.16f)
                                                },
                                                shape = tileShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.appearance_swatch_sample),
                                            fontFamily = GabaritoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 32.sp,
                                            letterSpacing = (-0.8).sp,
                                            color = themePalette.swatchAaColor.copy(
                                                alpha = if (isSelected) 0.4f else 1f
                                            )
                                        )

                                        if (isSelected) {
                                            SelectedCheckBadge()
                                        }
                                    }

                                    Text(
                                        text = stringResource(theme.labelRes()),
                                        style = MaterialTheme.typography.labelLargeEmphasized,
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.68f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Stacked Toast Notification Position (Top vs Bottom)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ContinuousRoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.appearance_toast_position_title),
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.appearance_toast_position_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.62f)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        RigToastPosition.entries.forEach { pos ->
                            val isSelected = pos == selectedToastPosition
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (isSelected) palette.primaryAccent else Color.Transparent)
                                    .clickable { onSelectToastPosition(pos) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(pos.labelRes()),
                                    style = MaterialTheme.typography.labelMediumEmphasized,
                                    color = if (isSelected) {
                                        palette.onPrimaryAccent
                                    } else {
                                        Color.White.copy(alpha = 0.7f)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            AppearanceSheetTab.EFFECTS -> {
                SurfaceEffectsTabContent(
                    surfaceEffects = surfaceEffects,
                    onSelectPreset = onSelectSurfacePreset,
                    onSetSurfaceEffect = onSetSurfaceEffect
                )
            }

            AppearanceSheetTab.APP_ICON -> {
                // Clear Warning Banner Explaining Android Launcher Icon Restart Behavior
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ContinuousRoundedCornerShape(16.dp))
                        .background(RigStatusAmber.copy(alpha = 0.18f))
                        .border(
                            width = 1.dp,
                            color = RigStatusAmber.copy(alpha = 0.40f),
                            shape = ContinuousRoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = RigStatusAmberIcon,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = stringResource(R.string.appearance_icon_restart_notice),
                        style = MaterialTheme.typography.bodyMedium,
                        color = RigStatusAmberText
                    )
                }

                // 3x3 App Icon Grid showing the actual Stadium-Cusp Logo on each primary gradient
                val rows = RigColorTheme.entries.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    rows.forEach { rowThemes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            rowThemes.forEach { theme ->
                                val themePalette = paletteForTheme(theme)
                                val isSelected = theme == selectedAppIconTheme
                                val tileShape = ContinuousRoundedCornerShape(24.dp)

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            onSelectAppIconTheme(theme)
                                            onDismiss()
                                        },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .shadow(
                                                elevation = if (isSelected) 8.dp else 2.dp,
                                                shape = tileShape,
                                                ambientColor = themePalette.primaryAccent.copy(alpha = 0.4f),
                                                spotColor = themePalette.primaryAccent.copy(alpha = 0.5f)
                                            )
                                            .clip(tileShape)
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        themePalette.swatchTop,
                                                        themePalette.swatchBottom
                                                    )
                                                )
                                            )
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.dp,
                                                color = if (isSelected) {
                                                    Color.White
                                                } else {
                                                    Color.White.copy(alpha = 0.16f)
                                                },
                                                shape = tileShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        PocketRigLogoMarkPreview(
                                            isDarkMark = theme.isLightCanvas,
                                            alpha = if (isSelected) 0.45f else 1f,
                                            modifier = Modifier.size(44.dp)
                                        )

                                        if (isSelected) {
                                            SelectedCheckBadge()
                                        }
                                    }

                                    Text(
                                        text = stringResource(theme.labelRes()),
                                        style = MaterialTheme.typography.labelLargeEmphasized,
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.68f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun SurfaceEffectsTabContent(
    surfaceEffects: RigSurfaceEffectsConfig,
    onSelectPreset: (RigSurfacePreset) -> Unit,
    onSetSurfaceEffect: (RigSurfaceTarget, RigSurfaceEffect) -> Unit
) {
    val palette = LocalRigPalette.current
    val activePreset = surfaceEffects.activePreset

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Quick Presets (All UI)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.effects_presets_title),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = Color.White
                )
                if (activePreset == null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.primaryAccent.copy(alpha = 0.28f))
                            .border(
                                width = 1.dp,
                                color = palette.primaryAccent.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(999.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.common_custom),
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = Color.White
                        )
                    }
                }
            }

            val presetRows = RigSurfacePreset.entries.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                presetRows.forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowPresets.forEach { preset ->
                            val isSelected = activePreset == preset
                            val cardShape = ContinuousRoundedCornerShape(18.dp)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(cardShape)
                                    .background(
                                        if (isSelected) {
                                            palette.primaryAccent.copy(alpha = 0.24f)
                                        } else {
                                            Color.White.copy(alpha = 0.08f)
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.12f),
                                        shape = cardShape
                                    )
                                    .clickable { onSelectPreset(preset) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = stringResource(preset.labelRes()),
                                    style = MaterialTheme.typography.titleMediumEmphasized,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = stringResource(preset.descRes()),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.66f),
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Per-Surface Overrides (Bottom Nav, Toasts, Cards, Top Bar)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.effects_per_surface_title),
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = Color.White
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ContinuousRoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RigSurfaceTarget.entries.forEach { target ->
                    val currentEffect = surfaceEffects.effectFor(target)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(target.labelRes()),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            RigSurfaceEffect.entries.forEach { effect ->
                                val isSelected = currentEffect == effect
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (isSelected) palette.primaryAccent else Color.Transparent)
                                        .clickable { onSetSurfaceEffect(target, effect) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(effect.shortLabelRes()),
                                        style = MaterialTheme.typography.labelMediumEmphasized,
                                        color = if (isSelected) {
                                            palette.onPrimaryAccent
                                        } else {
                                            Color.White.copy(alpha = 0.72f)
                                        },
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedCheckBadge() {
    Box(
        modifier = Modifier
            .size(30.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = stringResource(R.string.common_selected),
            tint = RigDarkSheetBg,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun PocketRigLogoMarkPreview(isDarkMark: Boolean, alpha: Float, modifier: Modifier = Modifier) {
    val markColor = (if (isDarkMark) RigBrandMarkDarkInk else Color.White).copy(alpha = alpha)
    val dotColor = (if (isDarkMark) CobaltPrimaryAccent else RigPreviewMintDot).copy(alpha = alpha)

    Canvas(modifier = modifier) {
        val sx = size.width / 108f
        val sy = size.height / 108f

        val stadiumPath = Path().apply {
            fillType = PathFillType.EvenOdd
            // Outer stadium (x: 18..90, y: 31..77, r=23)
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = 18f * sx,
                    top = 31f * sy,
                    right = 90f * sx,
                    bottom = 77f * sy,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(23f * sx, 23f * sy)
                )
            )
            // Inner window with downward cusp
            moveTo(41f * sx, 44f * sy)
            lineTo(67f * sx, 44f * sy)
            cubicTo(76f * sx, 44f * sy, 76f * sx, 61f * sy, 67f * sx, 61f * sy)
            cubicTo(60f * sx, 61f * sy, 56f * sx, 64.5f * sy, 54f * sx, 70f * sy)
            cubicTo(52f * sx, 64.5f * sy, 48f * sx, 61f * sy, 41f * sx, 61f * sy)
            cubicTo(32f * sx, 61f * sy, 32f * sx, 44f * sy, 41f * sx, 44f * sy)
            close()
        }

        drawPath(path = stadiumPath, color = markColor)
        drawCircle(
            color = dotColor,
            radius = 4.2f * sx,
            center = Offset(66f * sx, 52.5f * sy)
        )
    }
}

@Preview(showBackground = true, name = "Appearance Sheet · Color Theme Tab")
@Composable
private fun ThemePickerSheetColorThemePreview() {
    ComponentPreviewSheetContainer(colorTheme = RigColorTheme.COBALT) {
        ThemePickerSheetContent(
            selectedColorTheme = RigColorTheme.COBALT,
            selectedAppIconTheme = RigColorTheme.COBALT,
            selectedToastPosition = RigToastPosition.TOP,
            surfaceEffects = RigSurfaceEffectsConfig.DEFAULT,
            isDynamicColor = false,
            supportsDynamicColor = true,
            onSelectColorTheme = {},
            onSelectAppIconTheme = {},
            onSelectToastPosition = {},
            onSelectSurfacePreset = {},
            onSetSurfaceEffect = { _, _ -> },
            onToggleDynamicColor = {},
            onDismiss = {},
            initialTab = AppearanceSheetTab.COLOR_THEME
        )
    }
}

@Preview(showBackground = true, name = "Appearance Sheet · Surface Effects Tab")
@Composable
private fun ThemePickerSheetEffectsPreview() {
    ComponentPreviewSheetContainer(colorTheme = RigColorTheme.COBALT) {
        ThemePickerSheetContent(
            selectedColorTheme = RigColorTheme.COBALT,
            selectedAppIconTheme = RigColorTheme.COBALT,
            selectedToastPosition = RigToastPosition.TOP,
            surfaceEffects = RigSurfaceEffectsConfig.DEFAULT,
            isDynamicColor = false,
            supportsDynamicColor = true,
            onSelectColorTheme = {},
            onSelectAppIconTheme = {},
            onSelectToastPosition = {},
            onSelectSurfacePreset = {},
            onSetSurfaceEffect = { _, _ -> },
            onToggleDynamicColor = {},
            onDismiss = {},
            initialTab = AppearanceSheetTab.EFFECTS
        )
    }
}

@Preview(showBackground = true, name = "Appearance Sheet · App Icon Tab")
@Composable
private fun ThemePickerSheetAppIconPreview() {
    ComponentPreviewSheetContainer(colorTheme = RigColorTheme.EMERALD) {
        ThemePickerSheetContent(
            selectedColorTheme = RigColorTheme.EMERALD,
            selectedAppIconTheme = RigColorTheme.EMERALD,
            selectedToastPosition = RigToastPosition.TOP,
            surfaceEffects = RigSurfaceEffectsConfig.DEFAULT,
            isDynamicColor = false,
            supportsDynamicColor = true,
            onSelectColorTheme = {},
            onSelectAppIconTheme = {},
            onSelectToastPosition = {},
            onSelectSurfacePreset = {},
            onSetSurfaceEffect = { _, _ -> },
            onToggleDynamicColor = {},
            onDismiss = {},
            initialTab = AppearanceSheetTab.APP_ICON
        )
    }
}
