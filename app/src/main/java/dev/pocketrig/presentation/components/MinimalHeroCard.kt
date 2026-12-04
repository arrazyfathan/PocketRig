package dev.pocketrig.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.toPath
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import dev.pocketrig.domain.model.RigProfile
import dev.pocketrig.domain.model.RigState

class MorphPolygonShape(
    private val morph: Morph,
    private val progress: Float,
) : Shape {
    private val matrix = Matrix()

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val path = morph.toPath(progress = progress)
        matrix.reset()
        matrix.scale(size.width, size.height)
        path.transform(matrix)
        path.translate(size.center - path.getBounds().center)
        return Outline.Generic(path)
    }
}

@Composable
fun MinimalHeroCard(
    rig: RigState,
    autoRevertOptions: List<Int>,
    onSelectProfile: (RigProfile) -> Unit,
    onSafeExitToHome: () -> Unit,
    onSelectAutoRevertMinutes: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeProfile = rig.activeProfile
    val containerColor by animateColorAsState(
        targetValue = when (activeProfile) {
            RigProfile.POCKET_SAFE -> MaterialTheme.colorScheme.secondaryContainer
            RigProfile.DESK_RIG -> MaterialTheme.colorScheme.primaryContainer
            RigProfile.QA_INSPECTOR -> MaterialTheme.colorScheme.tertiaryContainer
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "heroContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = when (activeProfile) {
            RigProfile.POCKET_SAFE -> MaterialTheme.colorScheme.onSecondaryContainer
            RigProfile.DESK_RIG -> MaterialTheme.colorScheme.onPrimaryContainer
            RigProfile.QA_INSPECTOR -> MaterialTheme.colorScheme.onTertiaryContainer
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "heroContent",
    )
    val accentColor by animateColorAsState(
        targetValue = when (activeProfile) {
            RigProfile.POCKET_SAFE -> MaterialTheme.colorScheme.secondary
            RigProfile.DESK_RIG -> MaterialTheme.colorScheme.primary
            RigProfile.QA_INSPECTOR -> MaterialTheme.colorScheme.tertiary
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "heroAccent",
    )
    val onAccentColor by animateColorAsState(
        targetValue = when (activeProfile) {
            RigProfile.POCKET_SAFE -> MaterialTheme.colorScheme.onSecondary
            RigProfile.DESK_RIG -> MaterialTheme.colorScheme.onPrimary
            RigProfile.QA_INSPECTOR -> MaterialTheme.colorScheme.onTertiary
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "heroOnAccent",
    )

    val morph = remember { Morph(MaterialShapes.Cookie9Sided, MaterialShapes.Sunny) }
    val morphProgress by animateFloatAsState(
        targetValue = if (rig.isDevOptionsEnabled) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
        label = "heroMorph",
    )
    val morphShape = remember(morph, morphProgress) {
        MorphPolygonShape(morph = morph, progress = morphProgress)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                AnimatedContent(
                    targetState = activeProfile,
                    transitionSpec = {
                        fadeIn(effectsSpec) togetherWith fadeOut(effectsSpec)
                    },
                    modifier = Modifier.weight(1f),
                    label = "heroText",
                ) { profile ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = profile.badgeText,
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = contentColor.copy(alpha = 0.72f),
                        )
                        Text(
                            text = profile.title,
                            style = MaterialTheme.typography.headlineLargeEmphasized,
                        )
                        Text(
                            text = when (profile) {
                                RigProfile.POCKET_SAFE ->
                                    "Dev Options & ADB hidden • ${rig.targetScale}x motion locked"
                                RigProfile.DESK_RIG ->
                                    buildString {
                                        append("ADB active")
                                        if (rig.isStayAwakeEnabled) append(" • Stay Awake")
                                        if (rig.localIpAddress != null) append(" • ${rig.localIpAddress}")
                                    }
                                RigProfile.QA_INSPECTOR ->
                                    "Touch indicators active • ${rig.targetScale}x Slow-Mo"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = contentColor.copy(alpha = 0.82f),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .graphicsLayer { rotationZ = morphProgress * 45f }
                        .clip(morphShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = when (activeProfile) {
                            RigProfile.POCKET_SAFE -> Icons.Filled.Lock
                            RigProfile.DESK_RIG -> Icons.Filled.Build
                            RigProfile.QA_INSPECTOR -> Icons.Filled.Search
                        },
                        contentDescription = null,
                        tint = onAccentColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            // Primary 3-Profile Connected Pill Switcher (Single-Tap Mode Shift)
            val profiles = RigProfile.entries
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    ButtonGroupDefaults.ConnectedSpaceBetween,
                ),
            ) {
                profiles.forEachIndexed { index, profile ->
                    val selected = activeProfile == profile
                    ToggleButton(
                        checked = selected,
                        onCheckedChange = { onSelectProfile(profile) },
                        shapes = when (index) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            profiles.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        },
                        colors = ToggleButtonDefaults.toggleButtonColors(
                            containerColor = contentColor.copy(alpha = 0.1f),
                            contentColor = contentColor,
                            checkedContainerColor = accentColor,
                            checkedContentColor = onAccentColor,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = ButtonDefaults.MediumContainerHeight),
                    ) {
                        Text(
                            text = profile.shortLabel,
                            style = if (selected) {
                                MaterialTheme.typography.labelLargeEmphasized
                            } else {
                                MaterialTheme.typography.labelLarge
                            },
                        )
                    }
                }
            }

            // Minimal Compact Footer Utility Bar: Safe Exit & Auto-Revert Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = MaterialShapes.Pill.toShape(),
                    color = contentColor.copy(alpha = 0.12f),
                    modifier = Modifier
                        .clip(MaterialShapes.Pill.toShape())
                        .clickable(onClick = onSafeExitToHome),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Pocket Safe & Exit",
                            style = MaterialTheme.typography.labelLargeEmphasized,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    autoRevertOptions.forEach { mins ->
                        val selected = rig.autoRevertMinutes == mins
                        Surface(
                            shape = MaterialShapes.Pill.toShape(),
                            color = if (selected) {
                                accentColor
                            } else {
                                contentColor.copy(alpha = 0.08f)
                            },
                            contentColor = if (selected) onAccentColor else contentColor,
                            modifier = Modifier
                                .clip(MaterialShapes.Pill.toShape())
                                .clickable { onSelectAutoRevertMinutes(mins) },
                        ) {
                            Text(
                                text = if (mins == 0) "Off" else "${mins}m",
                                style = if (selected) {
                                    MaterialTheme.typography.labelMediumEmphasized
                                } else {
                                    MaterialTheme.typography.bodyMedium
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
