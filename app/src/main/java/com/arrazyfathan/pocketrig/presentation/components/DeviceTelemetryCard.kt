package com.arrazyfathan.pocketrig.presentation.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.DeviceTelemetry
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import com.arrazyfathan.pocketrig.presentation.util.UiText
import com.arrazyfathan.pocketrig.presentation.util.deviceText
import com.arrazyfathan.pocketrig.presentation.util.displayText
import com.arrazyfathan.pocketrig.presentation.util.qaTelemetryText
import com.arrazyfathan.pocketrig.presentation.util.viewportText

@Composable
internal fun DeviceTelemetryCard(
    telemetry: DeviceTelemetry,
    rig: RigState,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
    initialExpanded: Boolean = false
) {
    val palette = LocalRigPalette.current
    var expanded by rememberSaveable { mutableStateOf(initialExpanded) }
    val toggleLabel = stringResource(
        if (expanded) R.string.device_telemetry_collapse else R.string.device_telemetry_expand
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "telemetryChevronRotation"
    )

    GoCobaltGlassCard(modifier = modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = toggleLabel, role = Role.Button) { expanded = !expanded }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                        imageVector = RigIcons.DeviceInfo,
                        contentDescription = null,
                        tint = if (palette.isLightCanvas) {
                            palette.onCanvasPrimary
                        } else {
                            palette.onCanvasPrimary.copy(alpha = 0.85f)
                        },
                        modifier = Modifier.size(19.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.device_telemetry_title),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onCanvasPrimary
                )
                Icon(
                    imageVector = RigIcons.ChevronDown,
                    contentDescription = null,
                    modifier = Modifier.rotate(chevronRotation),
                    tint = palette.onCanvasSecondary
                )
            }

            Column(
                modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TelemetryValue(
                        labelRes = R.string.device_telemetry_viewport,
                        value = telemetry.viewportText(),
                        modifier = Modifier.weight(1f)
                    )
                    GoWhitePillButton(
                        onClick = onCopy,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { role = Role.Button }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                RigIcons.Copy,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = palette.sheetInk
                            )
                            Text(
                                text = stringResource(R.string.device_telemetry_copy),
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.sheetInk
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + fadeIn(),
                    exit = shrinkVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) + fadeOut()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        GoDashedDivider()
                        TelemetryValue(R.string.device_telemetry_device, telemetry.deviceText())
                        TelemetryValue(R.string.device_telemetry_display, telemetry.displayText())
                        TelemetryValue(R.string.device_telemetry_qa, rig.qaTelemetryText())
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryValue(@StringRes labelRes: Int, value: UiText, modifier: Modifier = Modifier) {
    val palette = LocalRigPalette.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelMedium,
            color = palette.onCanvasSecondary
        )
        Text(text = value.asString(), style = MonoTelemetryStyle, color = palette.onCanvasPrimary)
    }
}

private val PreviewDeviceTelemetry = DeviceTelemetry(
    deviceModel = "Pixel 9 Pro",
    androidRelease = "16",
    apiLevel = 36,
    widthDp = 412,
    heightDp = 915,
    smallestWidthDp = 412,
    densityDpi = 480,
    refreshRateHz = 120f
)

@Preview(showBackground = true, name = "Device Telemetry · Collapsed (Cobalt)")
@Composable
private fun DeviceTelemetryCardCollapsedPreview() {
    ComponentPreviewCanvas(colorTheme = RigColorTheme.COBALT) {
        DeviceTelemetryCard(
            telemetry = PreviewDeviceTelemetry,
            rig = RigState(fontScale = 1.0f, targetScale = 0.5f),
            onCopy = {}
        )
    }
}

@Preview(showBackground = true, name = "Device Telemetry · Expanded (Cobalt)")
@Composable
private fun DeviceTelemetryCardExpandedPreview() {
    ComponentPreviewCanvas(colorTheme = RigColorTheme.COBALT) {
        DeviceTelemetryCard(
            telemetry = PreviewDeviceTelemetry,
            rig = RigState(
                fontScale = 1.15f,
                targetScale = 2.0f,
                isShowTapsEnabled = true,
                isForceRtlEnabled = true
            ),
            onCopy = {},
            initialExpanded = true
        )
    }
}

@Preview(showBackground = true, name = "Device Telemetry · Expanded (Ceramic)")
@Composable
private fun DeviceTelemetryCardCeramicPreview() {
    ComponentPreviewCanvas(colorTheme = RigColorTheme.CERAMIC) {
        DeviceTelemetryCard(
            telemetry = PreviewDeviceTelemetry,
            rig = RigState(fontScale = 1.0f, targetScale = 0.5f),
            onCopy = {},
            initialExpanded = true
        )
    }
}
