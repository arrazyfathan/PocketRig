package dev.pocketrig.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import dev.pocketrig.domain.model.RigProfile
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MinimalTopBar(
    activeProfile: RigProfile,
    isDarkTheme: Boolean,
    isDynamicColor: Boolean,
    supportsDynamicColor: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    modifier: Modifier = Modifier,
) {
    val dotColor by animateColorAsState(
        targetValue = when (activeProfile) {
            RigProfile.POCKET_SAFE -> MaterialTheme.colorScheme.secondary
            RigProfile.DESK_RIG -> MaterialTheme.colorScheme.primary
            RigProfile.QA_INSPECTOR -> MaterialTheme.colorScheme.tertiary
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "statusDotColor",
    )

    TopAppBar(
        modifier = modifier,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "PocketRig",
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                )

                Surface(
                    shape = MaterialShapes.Pill.toShape(),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                        Text(
                            text = activeProfile.shortLabel,
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
        actions = {
            if (supportsDynamicColor) {
                FilledIconToggleButton(
                    checked = isDynamicColor,
                    onCheckedChange = onToggleDynamicColor,
                    shapes = IconButtonDefaults.toggleableShapes(),
                    colors = IconButtonDefaults.filledIconToggleButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        checkedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        checkedContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ),
                    modifier = Modifier.size(38.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Dynamic Color",
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }

            FilledIconToggleButton(
                checked = isDarkTheme,
                onCheckedChange = onToggleDarkTheme,
                shapes = IconButtonDefaults.toggleableShapes(),
                colors = IconButtonDefaults.filledIconToggleButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(38.dp),
            ) {
                MinimalThemeIcon(
                    isDarkTheme = isDarkTheme,
                    tint = if (isDarkTheme) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.size(18.dp),
                )
            }
        },
    )
}

@Composable
fun MinimalThemeIcon(
    isDarkTheme: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.28f

        if (isDarkTheme) {
            drawCircle(
                color = tint,
                radius = radius * 1.15f,
                center = center,
                style = Stroke(width = size.minDimension * 0.11f, cap = StrokeCap.Round),
            )
            drawCircle(
                color = tint,
                radius = radius * 0.35f,
                center = Offset(center.x + radius * 0.5f, center.y - radius * 0.45f),
            )
        } else {
            drawCircle(color = tint, radius = radius * 0.85f, center = center)
            val rayInner = radius * 1.25f
            val rayOuter = radius * 1.65f
            for (i in 0 until 8) {
                val angleRad = Math.toRadians((i * 45).toDouble())
                val start = Offset(
                    x = center.x + (rayInner * cos(angleRad)).toFloat(),
                    y = center.y + (rayInner * sin(angleRad)).toFloat(),
                )
                val end = Offset(
                    x = center.x + (rayOuter * cos(angleRad)).toFloat(),
                    y = center.y + (rayOuter * sin(angleRad)).toFloat(),
                )
                drawLine(
                    color = tint,
                    start = start,
                    end = end,
                    strokeWidth = size.minDimension * 0.1f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}
