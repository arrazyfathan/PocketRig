package com.arrazyfathan.pocketrig.presentation.components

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import com.arrazyfathan.pocketrig.presentation.theme.RigCodeBlockLightBg
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape

/**
 * Theme-adapted translucent control row with high contrast across all 9 color themes.
 */
@Composable
fun GoGlassControlRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    activeSwitchColor: Color = LocalRigPalette.current.switchActiveTrack,
    isMonospaceSubtitle: Boolean = false,
    secondaryActionLabel: String? = null,
    onSecondaryActionClick: (() -> Unit)? = null
) {
    val palette = LocalRigPalette.current
    val iconTint = when {
        palette.isLightCanvas && checked -> Color.White
        palette.isLightCanvas -> palette.onCanvasPrimary
        checked -> Color.White
        else -> palette.onCanvasPrimary.copy(alpha = 0.78f)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) }
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (checked) palette.controlIconBgActive else palette.controlIconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = palette.onCanvasPrimary
            )
            Text(
                text = subtitle,
                style = if (isMonospaceSubtitle) MonoTelemetryStyle else MaterialTheme.typography.bodyMedium,
                color = palette.onCanvasSecondary
            )
            if (secondaryActionLabel != null && onSecondaryActionClick != null) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.controlIconBg)
                        .clickable(onClick = onSecondaryActionClick)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = secondaryActionLabel,
                        style = MaterialTheme.typography.labelMediumEmphasized,
                        color = palette.onCanvasPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        GoClubSwitch(
            checked = checked,
            onCheckedChange = null,
            activeTrackColor = activeSwitchColor
        )
    }
}

/**
 * Interactive shortcut action row for pinning Home Screen Widgets and Quick Settings Tiles.
 */
@Composable
fun GoGlassActionRow(
    title: String,
    subtitle: String,
    actionLabel: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(palette.controlIconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.onCanvasPrimary,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = palette.onCanvasPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onCanvasSecondary
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (palette.isLightCanvas) palette.primaryAccent else Color.White)
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = if (palette.isLightCanvas) Color.White else palette.sheetInk
            )
        }
    }
}

@Composable
fun MinimalPermissionBanner(
    isShizukuInstalled: Boolean,
    onAttemptAutoGrant: () -> Unit,
    onCopyAdbCommand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRigPalette.current

    GoCobaltGlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = ContinuousRoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(palette.tangerine),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = stringResource(R.string.permission_banner_title),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        color = palette.onCanvasPrimary
                    )
                    Text(
                        text = stringResource(
                            if (isShizukuInstalled) {
                                R.string.permission_banner_desc_shizuku
                            } else {
                                R.string.permission_banner_desc_adb
                            }
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.onCanvasSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ContinuousRoundedCornerShape(16.dp))
                    .background(
                        if (palette.isLightCanvas) {
                            RigCodeBlockLightBg
                        } else {
                            Color.Black.copy(alpha = 0.28f)
                        }
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = RigState.ADB_GRANT_COMMAND,
                    style = MonoTelemetryStyle,
                    color = palette.onCanvasPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GoWhitePillButton(
                    onClick = onAttemptAutoGrant,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.permission_banner_auto_grant),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = palette.sheetInk
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.controlIconBg)
                        .clickable(onClick = onCopyAdbCommand)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.permission_banner_copy_command),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = palette.onCanvasPrimary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Control & Action Rows · Cobalt")
@Composable
private fun GoGlassControlAndActionRowsCobaltPreview() {
    ComponentPreviewCanvas(colorTheme = RigColorTheme.COBALT) {
        GoCobaltGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                GoGlassControlRow(
                    title = stringResource(R.string.control_usb_adb_title),
                    subtitle = stringResource(R.string.control_usb_adb_subtitle),
                    checked = false,
                    onCheckedChange = {},
                    icon = RigIcons.Usb
                )
                GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))
                GoGlassControlRow(
                    title = stringResource(R.string.control_wireless_adb_title),
                    subtitle = stringResource(R.string.control_wireless_adb_subtitle_connected, "192.168.1.42"),
                    checked = true,
                    onCheckedChange = {},
                    icon = RigIcons.Wifi,
                    isMonospaceSubtitle = true,
                    secondaryActionLabel = stringResource(R.string.control_wireless_adb_copy_action),
                    onSecondaryActionClick = {}
                )
                GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))
                GoGlassActionRow(
                    title = stringResource(R.string.action_switcher_widget_title),
                    subtitle = stringResource(R.string.action_switcher_widget_subtitle),
                    actionLabel = stringResource(R.string.common_add),
                    icon = RigIcons.WidgetGrid,
                    onClick = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Control & Action Rows · Ceramic")
@Composable
private fun GoGlassControlAndActionRowsCeramicPreview() {
    ComponentPreviewCanvas(colorTheme = RigColorTheme.CERAMIC) {
        GoCobaltGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                GoGlassControlRow(
                    title = stringResource(R.string.control_stay_awake_title),
                    subtitle = stringResource(R.string.control_stay_awake_subtitle),
                    checked = true,
                    onCheckedChange = {},
                    icon = RigIcons.Bolt
                )
                GoDashedDivider(modifier = Modifier.padding(horizontal = 18.dp))
                GoGlassActionRow(
                    title = stringResource(R.string.action_qs_toggle_title),
                    subtitle = stringResource(R.string.action_qs_toggle_subtitle),
                    actionLabel = stringResource(R.string.common_add_tile),
                    icon = RigIcons.QuickTileToggle,
                    onClick = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Permission Banner · ADB & Shizuku")
@Composable
private fun MinimalPermissionBannerPreview() {
    Column {
        ComponentPreviewCanvas(colorTheme = RigColorTheme.COBALT) {
            MinimalPermissionBanner(
                isShizukuInstalled = false,
                onAttemptAutoGrant = {},
                onCopyAdbCommand = {}
            )
        }
        ComponentPreviewCanvas(colorTheme = RigColorTheme.CERAMIC) {
            MinimalPermissionBanner(
                isShizukuInstalled = true,
                onAttemptAutoGrant = {},
                onCopyAdbCommand = {}
            )
        }
    }
}
