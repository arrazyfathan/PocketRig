package com.arrazyfathan.pocketrig.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.NetworkSimulationMode
import com.arrazyfathan.pocketrig.domain.model.NetworkThrottleConfig
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import com.arrazyfathan.pocketrig.presentation.util.detailSummaryUiText
import com.arrazyfathan.pocketrig.presentation.util.shortLabelRes
import com.arrazyfathan.pocketrig.presentation.util.titleRes
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape

@Composable
internal fun NetworkQaSection(
    rig: RigState,
    canRequestTiles: Boolean,
    onOpenTargetPicker: () -> Unit,
    onToggleSimulation: (Boolean) -> Unit,
    onSelectProfile: (NetworkSimulationMode) -> Unit,
    onOpenCustomThrottle: () -> Unit,
    onEnableNotifications: () -> Unit,
    onAddWidget: () -> Unit,
    onAddQuickTile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val context = LocalContext.current
    val targetPackages = rig.targetNetworkPackages
    val resolvedTargets = remember(targetPackages, context) {
        val pm = context.packageManager
        targetPackages.map { pkg ->
            val label = runCatching {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                pm.getApplicationLabel(appInfo).toString().takeIf { it.isNotBlank() } ?: pkg
            }.getOrDefault(pkg)
            pkg to label
        }.sortedBy { (_, label) -> label.lowercase() }
    }

    val targetSubtitle = if (targetPackages.isEmpty()) {
        stringResource(R.string.control_network_targets_empty)
    } else {
        pluralStringResource(R.plurals.network_targets_selected_summary, targetPackages.size, targetPackages.size)
    }

    val isRunning = rig.networkSimulationMode.isActive
    val armedProfile = if (isRunning) rig.networkSimulationMode else rig.selectedNetworkProfile
    val armedProfileLabel = stringResource(armedProfile.titleRes())
    val activeThrottleSummary = rig.networkSimulationMode
        .resolveThrottleConfig(rig.customNetworkThrottle)
        ?.detailSummaryUiText()
        ?.asString()

    val simulationSubtitle = when {
        !isRunning -> stringResource(R.string.control_network_profile_subtitle_idle, armedProfileLabel)

        resolvedTargets.size == 1 -> stringResource(
            R.string.control_network_profile_subtitle_running_single,
            armedProfileLabel,
            resolvedTargets.first().second
        )

        else -> stringResource(
            R.string.control_network_profile_subtitle_running_multiple,
            armedProfileLabel,
            resolvedTargets.size
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = stringResource(R.string.section_network_qa),
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = palette.onCanvasPrimary
        )

        GoCobaltGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = ContinuousRoundedCornerShape(26.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                GoGlassActionRow(
                    title = stringResource(R.string.control_network_targets_title),
                    subtitle = targetSubtitle,
                    actionLabel = stringResource(
                        if (targetPackages.isEmpty()) {
                            R.string.control_network_targets_action_select
                        } else {
                            R.string.control_network_targets_action_edit
                        }
                    ),
                    icon = RigIcons.TargetApps,
                    onClick = onOpenTargetPicker
                )

                if (resolvedTargets.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        resolvedTargets.forEach { (pkg, label) ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(palette.controlIconBg)
                                    .clickable(onClick = onOpenTargetPicker)
                                    .padding(start = 6.dp, end = 11.dp, top = 5.dp, bottom = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AppIconThumbnail(
                                    packageName = pkg,
                                    label = label,
                                    size = 18.dp,
                                    cornerRadius = 5.dp
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.onCanvasPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                NetworkMasterToggleRow(
                    isRunning = isRunning,
                    subtitle = simulationSubtitle,
                    onToggleSimulation = onToggleSimulation
                )

                AnimatedVisibility(
                    visible = isRunning && activeThrottleSummary != null,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    if (activeThrottleSummary != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 18.dp, bottom = 12.dp)
                                .clip(ContinuousRoundedCornerShape(14.dp))
                                .background(palette.controlIconBg)
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = activeThrottleSummary,
                                style = MonoTelemetryStyle,
                                color = palette.onCanvasPrimary
                            )
                        }
                    }
                }

                NetworkProfileGrid(
                    selectedProfile = armedProfile,
                    isRunning = isRunning,
                    customSummary = rig.customNetworkThrottle.detailSummaryUiText().asString(),
                    onSelectProfile = onSelectProfile,
                    onOpenCustomThrottle = onOpenCustomThrottle
                )

                Text(
                    text = stringResource(R.string.control_network_vpn_notice),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onCanvasSecondary,
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 16.dp)
                )

                GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                GoGlassActionRow(
                    title = stringResource(R.string.action_network_widget_title),
                    subtitle = stringResource(R.string.action_network_widget_subtitle),
                    actionLabel = stringResource(R.string.common_add),
                    icon = RigIcons.NetworkWidget,
                    onClick = onAddWidget
                )

                if (canRequestTiles) {
                    GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                    GoGlassActionRow(
                        title = stringResource(R.string.action_qs_network_title),
                        subtitle = stringResource(R.string.action_qs_network_subtitle),
                        actionLabel = stringResource(R.string.common_add_tile),
                        icon = RigIcons.NetworkOffline,
                        onClick = onAddQuickTile
                    )
                }

                if (!rig.hasNotificationPermission) {
                    GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))

                    GoGlassActionRow(
                        title = stringResource(R.string.control_network_notif_banner_title),
                        subtitle = stringResource(R.string.control_network_notif_banner_subtitle),
                        actionLabel = stringResource(R.string.control_network_notif_banner_action),
                        icon = RigIcons.Bell,
                        onClick = onEnableNotifications
                    )
                }
            }
        }
    }
}

@Composable
private fun NetworkMasterToggleRow(isRunning: Boolean, subtitle: String, onToggleSimulation: (Boolean) -> Unit) {
    val palette = LocalRigPalette.current
    val iconTint = when {
        palette.isLightCanvas && isRunning -> Color.White
        palette.isLightCanvas -> palette.onCanvasPrimary
        isRunning -> Color.White
        else -> palette.onCanvasPrimary.copy(alpha = 0.78f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onToggleSimulation(!isRunning) }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (isRunning) palette.controlIconBgActive else palette.controlIconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = RigIcons.NetworkOffline,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.control_network_profile_title),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = palette.onCanvasPrimary
                )
                if (isRunning) {
                    PulsingLiveDot(color = palette.tangerine)
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.onCanvasSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        GoClubSwitch(
            checked = isRunning,
            onCheckedChange = onToggleSimulation,
            activeTrackColor = palette.tangerine
        )
    }
}

@Composable
private fun PulsingLiveDot(color: Color, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "networkLivePulse")
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "networkPulseScale"
    )
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "networkPulseAlpha"
    )

    Box(
        modifier = modifier.size(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .scale(ringScale)
                .clip(CircleShape)
                .background(color.copy(alpha = ringAlpha))
        )
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
private fun NetworkProfileGrid(
    selectedProfile: NetworkSimulationMode,
    isRunning: Boolean,
    customSummary: String,
    onSelectProfile: (NetworkSimulationMode) -> Unit,
    onOpenCustomThrottle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NetworkPresetMiniCard(
                title = stringResource(NetworkSimulationMode.OFFLINE_BLACKHOLE.shortLabelRes()),
                metric = stringResource(R.string.control_network_tile_offline_metric),
                selected = selectedProfile == NetworkSimulationMode.OFFLINE_BLACKHOLE,
                isRunning = isRunning,
                onClick = { onSelectProfile(NetworkSimulationMode.OFFLINE_BLACKHOLE) },
                modifier = Modifier.weight(1f)
            )
            NetworkPresetMiniCard(
                title = stringResource(NetworkSimulationMode.EDGE_2G.titleRes()),
                metric = stringResource(R.string.control_network_tile_2g_metric),
                selected = selectedProfile == NetworkSimulationMode.EDGE_2G,
                isRunning = isRunning,
                onClick = { onSelectProfile(NetworkSimulationMode.EDGE_2G) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NetworkPresetMiniCard(
                title = stringResource(NetworkSimulationMode.SLOW_3G.shortLabelRes()),
                metric = stringResource(R.string.control_network_tile_3g_metric),
                selected = selectedProfile == NetworkSimulationMode.SLOW_3G,
                isRunning = isRunning,
                onClick = { onSelectProfile(NetworkSimulationMode.SLOW_3G) },
                modifier = Modifier.weight(1f)
            )
            NetworkPresetMiniCard(
                title = stringResource(NetworkSimulationMode.FLAKY_MOBILE.shortLabelRes()),
                metric = stringResource(R.string.control_network_tile_flaky_metric),
                selected = selectedProfile == NetworkSimulationMode.FLAKY_MOBILE,
                isRunning = isRunning,
                onClick = { onSelectProfile(NetworkSimulationMode.FLAKY_MOBILE) },
                modifier = Modifier.weight(1f)
            )
        }

        CustomNetworkProfileTile(
            selected = selectedProfile == NetworkSimulationMode.CUSTOM,
            isRunning = isRunning,
            summary = customSummary,
            onClick = {
                if (selectedProfile == NetworkSimulationMode.CUSTOM) {
                    onOpenCustomThrottle()
                } else {
                    onSelectProfile(NetworkSimulationMode.CUSTOM)
                }
            },
            onTuneClick = onOpenCustomThrottle
        )
    }
}

@Composable
private fun NetworkPresetMiniCard(
    title: String,
    metric: String,
    selected: Boolean,
    isRunning: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    val shape = ContinuousRoundedCornerShape(18.dp)
    val bgColor = if (selected) palette.onCanvasPrimary else palette.controlIconBg
    val titleColor = if (selected) {
        if (palette.isLightCanvas) palette.onPrimaryAccent else palette.canvasTop
    } else {
        palette.onCanvasPrimary
    }
    val metricColor = if (selected) {
        titleColor.copy(alpha = 0.78f)
    } else {
        palette.onCanvasSecondary
    }
    val borderColor = if (selected && isRunning) palette.tangerine else Color.Transparent

    Column(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(width = if (selected && isRunning) 1.5.dp else 0.dp, color = borderColor, shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isRunning) palette.tangerine else titleColor.copy(alpha = 0.55f))
                )
            }
        }
        Text(
            text = metric,
            style = MonoTelemetryStyle,
            color = metricColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CustomNetworkProfileTile(
    selected: Boolean,
    isRunning: Boolean,
    summary: String,
    onClick: () -> Unit,
    onTuneClick: () -> Unit
) {
    val palette = LocalRigPalette.current
    val shape = ContinuousRoundedCornerShape(18.dp)
    val bgColor = if (selected) palette.onCanvasPrimary else palette.controlIconBg
    val titleColor = if (selected) {
        if (palette.isLightCanvas) palette.onPrimaryAccent else palette.canvasTop
    } else {
        palette.onCanvasPrimary
    }
    val metricColor = if (selected) titleColor.copy(alpha = 0.78f) else palette.onCanvasSecondary
    val tuneBg = if (selected) titleColor.copy(alpha = 0.14f) else palette.onCanvasPrimary.copy(alpha = 0.14f)
    val borderColor = if (selected && isRunning) palette.tangerine else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor)
            .border(width = if (selected && isRunning) 1.5.dp else 0.dp, color = borderColor, shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(NetworkSimulationMode.CUSTOM.shortLabelRes()),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    color = titleColor
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isRunning) palette.tangerine else titleColor.copy(alpha = 0.55f))
                    )
                }
            }
            Text(
                text = summary,
                style = MonoTelemetryStyle,
                color = metricColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(tuneBg)
                .clickable(onClick = onTuneClick)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = stringResource(R.string.control_network_custom_edit),
                style = MaterialTheme.typography.labelMedium,
                color = titleColor
            )
        }
    }
}

@Preview(showBackground = true, name = "Network QA · Idle (Cobalt)")
@Composable
private fun NetworkQaSectionIdlePreview() {
    ComponentPreviewCanvas(colorTheme = RigColorTheme.COBALT) {
        NetworkQaSection(
            rig = RigState(
                hasNotificationPermission = true,
                networkSimulationMode = NetworkSimulationMode.OFF,
                selectedNetworkProfile = NetworkSimulationMode.OFFLINE_BLACKHOLE
            ),
            canRequestTiles = true,
            onOpenTargetPicker = {},
            onToggleSimulation = {},
            onSelectProfile = {},
            onOpenCustomThrottle = {},
            onEnableNotifications = {},
            onAddWidget = {},
            onAddQuickTile = {}
        )
    }
}

@Preview(showBackground = true, name = "Network QA · Active Slow 3G (Obsidian)")
@Composable
private fun NetworkQaSectionActiveThrottlingPreview() {
    ComponentPreviewCanvas(colorTheme = RigColorTheme.OBSIDIAN) {
        NetworkQaSection(
            rig = RigState(
                hasNotificationPermission = false,
                networkSimulationMode = NetworkSimulationMode.SLOW_3G,
                selectedNetworkProfile = NetworkSimulationMode.SLOW_3G,
                targetNetworkPackages = setOf(
                    "com.example.shop.debug",
                    "com.example.wallet"
                )
            ),
            canRequestTiles = true,
            onOpenTargetPicker = {},
            onToggleSimulation = {},
            onSelectProfile = {},
            onOpenCustomThrottle = {},
            onEnableNotifications = {},
            onAddWidget = {},
            onAddQuickTile = {}
        )
    }
}

@Preview(showBackground = true, name = "Network QA · Active Custom (Ceramic)")
@Composable
private fun NetworkQaSectionCustomCeramicPreview() {
    ComponentPreviewCanvas(colorTheme = RigColorTheme.CERAMIC) {
        NetworkQaSection(
            rig = RigState(
                hasNotificationPermission = true,
                networkSimulationMode = NetworkSimulationMode.CUSTOM,
                selectedNetworkProfile = NetworkSimulationMode.CUSTOM,
                customNetworkThrottle = NetworkThrottleConfig(
                    downloadKbps = 250,
                    uploadKbps = 100,
                    latencyMs = 450,
                    jitterMs = 120,
                    packetLossPercent = 8
                ),
                targetNetworkPackages = setOf("com.example.banking.staging")
            ),
            canRequestTiles = true,
            onOpenTargetPicker = {},
            onToggleSimulation = {},
            onSelectProfile = {},
            onOpenCustomThrottle = {},
            onEnableNotifications = {},
            onAddWidget = {},
            onAddQuickTile = {}
        )
    }
}
