package com.arrazyfathan.pocketrig.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import com.arrazyfathan.pocketrig.presentation.util.shortLabelRes
import com.arrazyfathan.pocketrig.presentation.util.titleRes

/**
 * Thumb-friendly Pocket Rig Mode Control Deck with clear, plain-English descriptions.
 */
@Composable
fun MinimalHeroCard(
    rig: RigState,
    autoRevertOptions: List<Int>,
    onSelectProfile: (RigProfile) -> Unit,
    onSafeExitToHome: () -> Unit,
    onToggleUsbAdb: (Boolean) -> Unit,
    onOpenMotionTab: () -> Unit,
    onOpenInspectorTab: () -> Unit,
    onCopyWirelessIp: () -> Unit,
    onSelectAutoRevertMinutes: (Int) -> Unit,
    onOpenCustomAutoRevert: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val activeProfile = rig.activeProfile

    GoOffWhiteDeckCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Active Profile Header + 1-Tap Lock & Go Home Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                AnimatedContent(
                    targetState = activeProfile,
                    transitionSpec = { fadeIn(effectsSpec) togetherWith fadeOut(effectsSpec) },
                    modifier = Modifier.weight(1f),
                    label = "heroProfileTitle"
                ) { profile ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(profile.titleRes()),
                            style = MaterialTheme.typography.headlineLargeEmphasized,
                            color = palette.sheetInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when (profile) {
                                RigProfile.POCKET_SAFE -> stringResource(R.string.hero_desc_pocket_safe)

                                RigProfile.DESK_RIG -> stringResource(R.string.hero_desc_desk_rig)

                                RigProfile.QA_INSPECTOR -> stringResource(
                                    R.string.hero_desc_qa_inspector,
                                    rig.targetScale.toString()
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.sheetInkMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                GoWhitePillButton(onClick = onSafeExitToHome) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = RigIcons.ShieldCheck,
                            contentDescription = stringResource(R.string.cd_safe_exit_home),
                            tint = palette.sheetInk,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.hero_safe_home_button),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = palette.sheetInk
                        )
                    }
                }
            }

            // 2. Full-Width Thumb-Reachable 3-Mode Switcher (Pocket | Desk | QA)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.sheetTrack.copy(alpha = 0.65f))
                    .padding(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    RigProfile.entries.forEach { profile ->
                        val selected = profile == activeProfile
                        val dotColor = when (profile) {
                            RigProfile.POCKET_SAFE -> palette.acidLime
                            RigProfile.DESK_RIG -> palette.iceCyan
                            RigProfile.QA_INSPECTOR -> palette.tangerine
                        }
                        val bgColor by animateColorAsState(
                            targetValue = if (selected) palette.primaryAccent else Color.Transparent,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "profileSwitchBg"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (selected) palette.onPrimaryAccent else palette.sheetInk,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "profileSwitchText"
                        )
                        val pillShape = RoundedCornerShape(999.dp)

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (selected) {
                                        Modifier.shadow(
                                            elevation = 4.dp,
                                            shape = pillShape,
                                            ambientColor = palette.primaryAccent.copy(alpha = 0.35f),
                                            spotColor = palette.primaryAccent.copy(alpha = 0.45f)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clip(pillShape)
                                .background(bgColor)
                                .clickable { onSelectProfile(profile) }
                                .padding(vertical = 11.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) dotColor else palette.sheetInkMuted.copy(alpha = 0.4f))
                            )
                            Text(
                                text = stringResource(profile.shortLabelRes()),
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = textColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 3. Tappable Live Quick-Status Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionChip(
                    label = stringResource(R.string.hero_chip_usb_adb),
                    value = stringResource(
                        if (rig.isUsbDebuggingEnabled) R.string.common_on else R.string.common_off
                    ),
                    highlighted = rig.isUsbDebuggingEnabled,
                    onClick = { onToggleUsbAdb(!rig.isUsbDebuggingEnabled) },
                    modifier = Modifier.weight(1f)
                )

                QuickActionChip(
                    label = stringResource(R.string.hero_chip_animation),
                    value = stringResource(R.string.common_scale_format, rig.targetScale.toString()),
                    highlighted = rig.targetScale != 1.0f,
                    onClick = onOpenMotionTab,
                    modifier = Modifier.weight(1f)
                )

                if (rig.localIpAddress != null) {
                    QuickActionChip(
                        label = stringResource(R.string.hero_chip_copy_wifi_ip),
                        value = rig.localIpAddress.substringAfterLast('.').let { ".$it" },
                        highlighted = rig.isWirelessDebuggingEnabled,
                        onClick = onCopyWirelessIp,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    QuickActionChip(
                        label = stringResource(R.string.hero_chip_text_size),
                        value = stringResource(R.string.common_scale_format, rig.fontScale.toString()),
                        highlighted = rig.fontScale != 1.0f,
                        onClick = onOpenInspectorTab,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Plain-English Auto-Return Timer Strip (Label + Custom trigger above full-width equal chips)
            val isCustomActive = rig.autoRevertMinutes > 0 && rig.autoRevertMinutes !in autoRevertOptions
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.hero_auto_return_label),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = palette.sheetInkMuted,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (isCustomActive) {
                                    palette.primaryAccent
                                } else {
                                    palette.sheetPillBg
                                }
                            )
                            .clickable(onClick = onOpenCustomAutoRevert)
                            .padding(horizontal = 11.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isCustomActive) {
                                stringResource(
                                    R.string.hero_auto_return_custom_active,
                                    formatDurationLabel(rig.autoRevertMinutes)
                                )
                            } else {
                                stringResource(R.string.common_custom)
                            },
                            style = if (isCustomActive) {
                                MonoTelemetryStyle
                            } else {
                                MaterialTheme.typography.labelMediumEmphasized
                            },
                            color = if (isCustomActive) palette.onPrimaryAccent else palette.sheetInk,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    autoRevertOptions.forEach { mins ->
                        val selected = rig.autoRevertMinutes == mins
                        val chipShape = RoundedCornerShape(999.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(chipShape)
                                .background(
                                    if (selected) palette.sheetInk else palette.sheetTrack.copy(alpha = 0.65f)
                                )
                                .clickable { onSelectAutoRevertMinutes(mins) }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (mins == 0) {
                                    stringResource(R.string.common_off)
                                } else {
                                    stringResource(R.string.common_minutes_short, mins)
                                },
                                style = MonoTelemetryStyle,
                                color = if (selected) palette.sheetPillBg else palette.sheetInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    value: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.sheetPillBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = if (highlighted) palette.primaryAccent else palette.sheetInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.sheetInkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
