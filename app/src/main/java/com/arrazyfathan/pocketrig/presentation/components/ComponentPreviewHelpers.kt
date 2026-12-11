package com.arrazyfathan.pocketrig.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffectsConfig
import com.arrazyfathan.pocketrig.presentation.adaptive.LocalRigAdaptiveInfo
import com.arrazyfathan.pocketrig.presentation.adaptive.RigAdaptiveInfo
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.PocketRigTheme
import com.arrazyfathan.pocketrig.presentation.theme.RigDarkSheetBg
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Shared Compose Preview stage rendering components over Pocket Rig's authentic theme canvas
 * gradient with optional live [HazeState] capture for Liquid Glass and Blur surfaces.
 */
@Composable
internal fun ComponentPreviewCanvas(
    colorTheme: RigColorTheme = RigColorTheme.COBALT,
    surfaceEffects: RigSurfaceEffectsConfig = RigSurfaceEffectsConfig.DEFAULT,
    adaptiveInfo: RigAdaptiveInfo = RigAdaptiveInfo(),
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.(HazeState) -> Unit
) {
    PocketRigTheme(
        colorTheme = colorTheme,
        surfaceEffects = surfaceEffects
    ) {
        CompositionLocalProvider(LocalRigAdaptiveInfo provides adaptiveInfo) {
            val palette = LocalRigPalette.current
            val hazeState = rememberHazeState()
            val canvasBrush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to palette.canvasTop,
                    0.48f to palette.canvasMid,
                    1.0f to palette.canvasBottom
                )
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .then(
                            if (surfaceEffects.requiresFeedHazeSource) {
                                Modifier.hazeSource(hazeState)
                            } else {
                                Modifier
                            }
                        )
                        .background(canvasBrush)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(contentPadding)
                ) {
                    content(hazeState)
                }
            }
        }
    }
}

/**
 * Shared Compose Preview container mimicking Pocket Rig's dark rounded [ModalBottomSheet]
 * surface so bottom sheet layouts render reliably inside Android Studio's Preview pane.
 */
@Composable
internal fun ComponentPreviewSheetContainer(
    colorTheme: RigColorTheme = RigColorTheme.COBALT,
    adaptiveInfo: RigAdaptiveInfo = RigAdaptiveInfo(),
    content: @Composable () -> Unit
) {
    PocketRigTheme(
        colorTheme = colorTheme
    ) {
        CompositionLocalProvider(LocalRigAdaptiveInfo provides adaptiveInfo) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = RigDarkSheetBg,
                contentColor = Color.White,
                shape = ContinuousRoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 14.dp)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                    content()
                }
            }
        }
    }
}
