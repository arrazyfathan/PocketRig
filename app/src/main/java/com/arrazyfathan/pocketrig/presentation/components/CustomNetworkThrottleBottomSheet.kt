package com.arrazyfathan.pocketrig.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.NetworkThrottleConfig
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.presentation.adaptive.LocalRigAdaptiveInfo
import com.arrazyfathan.pocketrig.presentation.adaptive.RigAdaptiveInfo
import com.arrazyfathan.pocketrig.presentation.adaptive.RigAdaptiveSheetMaxWidth
import com.arrazyfathan.pocketrig.presentation.adaptive.RigLayoutMode
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import com.arrazyfathan.pocketrig.presentation.theme.RigDarkSheetBg
import com.arrazyfathan.pocketrig.presentation.util.detailSummaryUiText
import com.arrazyfathan.pocketrig.presentation.util.formatNetworkSpeedUiText
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import kotlin.math.roundToInt

private const val SLIDER_MAX_DOWNLOAD_KBPS = 5_000
private const val SLIDER_MAX_UPLOAD_KBPS = 2_500
private const val SLIDER_MAX_LATENCY_MS = 2_000
private const val SLIDER_MAX_JITTER_MS = 500
private const val SLIDER_MAX_LOSS_PERCENT = 50

private data class QuickThrottlePreset(@StringRes val labelRes: Int, val config: NetworkThrottleConfig)

private val QUICK_THROTTLE_PRESETS = listOf(
    QuickThrottlePreset(
        labelRes = R.string.custom_throttle_preset_subway,
        config = NetworkThrottleConfig(
            downloadKbps = 80,
            uploadKbps = 30,
            latencyMs = 900,
            jitterMs = 250,
            packetLossPercent = 15
        )
    ),
    QuickThrottlePreset(
        labelRes = R.string.custom_throttle_preset_rural_3g,
        config = NetworkThrottleConfig(
            downloadKbps = 300,
            uploadKbps = 120,
            latencyMs = 350,
            jitterMs = 80,
            packetLossPercent = 4
        )
    ),
    QuickThrottlePreset(
        labelRes = R.string.custom_throttle_preset_high_loss,
        config = NetworkThrottleConfig(
            downloadKbps = 1_200,
            uploadKbps = 400,
            latencyMs = 200,
            jitterMs = 120,
            packetLossPercent = 25
        )
    )
)

/**
 * Modal Bottom Sheet for configuring custom on-device Network Throttler parameters
 * (download/upload kbps, RTT latency, jitter, and packet loss).
 */
@Composable
fun CustomNetworkThrottleBottomSheet(
    currentConfig: NetworkThrottleConfig,
    onApply: (NetworkThrottleConfig) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetMaxWidth = RigAdaptiveSheetMaxWidth,
        containerColor = RigDarkSheetBg,
        contentColor = Color.White,
        shape = ContinuousRoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    ) {
        CustomNetworkThrottleSheetContent(
            currentConfig = currentConfig,
            onApply = onApply,
            onDismiss = onDismiss
        )
    }
}

@Composable
internal fun CustomNetworkThrottleSheetContent(
    currentConfig: NetworkThrottleConfig,
    onApply: (NetworkThrottleConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRigPalette.current
    val isWideSheet = LocalRigAdaptiveInfo.current.isWideSheetLayout
    val initial = currentConfig.sanitized()
    var downloadKbps by rememberSaveable(currentConfig) {
        mutableIntStateOf(initial.downloadKbps.coerceAtMost(SLIDER_MAX_DOWNLOAD_KBPS))
    }
    var uploadKbps by rememberSaveable(currentConfig) {
        mutableIntStateOf(initial.uploadKbps.coerceAtMost(SLIDER_MAX_UPLOAD_KBPS))
    }
    var latencyMs by rememberSaveable(currentConfig) {
        mutableIntStateOf(initial.latencyMs.coerceAtMost(SLIDER_MAX_LATENCY_MS))
    }
    var jitterMs by rememberSaveable(currentConfig) {
        mutableIntStateOf(initial.jitterMs.coerceAtMost(SLIDER_MAX_JITTER_MS))
    }
    var packetLossPercent by rememberSaveable(currentConfig) {
        mutableIntStateOf(initial.packetLossPercent.coerceAtMost(SLIDER_MAX_LOSS_PERCENT))
    }

    val liveConfig = NetworkThrottleConfig(
        downloadKbps = downloadKbps,
        uploadKbps = uploadKbps,
        latencyMs = latencyMs,
        jitterMs = jitterMs,
        packetLossPercent = packetLossPercent
    ).sanitized()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.custom_throttle_title),
                style = MaterialTheme.typography.headlineMediumEmphasized,
                color = Color.White
            )
            Text(
                text = stringResource(R.string.custom_throttle_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.68f)
            )
        }

        // Live Summary Telemetry Strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ContinuousRoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.12f),
                    shape = ContinuousRoundedCornerShape(18.dp)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = liveConfig.detailSummaryUiText().asString(),
                style = MonoTelemetryStyle,
                color = Color.White
            )
        }

        // Quick Presets Row
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.custom_throttle_quick_presets),
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = Color.White.copy(alpha = 0.72f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QUICK_THROTTLE_PRESETS.forEach { preset ->
                    val isSelected = liveConfig == preset.config
                    val shape = RoundedCornerShape(999.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(
                                if (isSelected) palette.primaryAccent else Color.White.copy(alpha = 0.08f)
                            )
                            .clickable {
                                downloadKbps = preset.config.downloadKbps
                                uploadKbps = preset.config.uploadKbps
                                latencyMs = preset.config.latencyMs
                                jitterMs = preset.config.jitterMs
                                packetLossPercent = preset.config.packetLossPercent
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(preset.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) palette.onPrimaryAccent else Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (isWideSheet) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ThrottleSliderRow(
                    label = stringResource(R.string.custom_throttle_download_label),
                    valueText = formatNetworkSpeedUiText(downloadKbps).asString(),
                    value = downloadKbps,
                    valueRange = NetworkThrottleConfig.MIN_SPEED_KBPS..SLIDER_MAX_DOWNLOAD_KBPS,
                    step = 10,
                    accentColor = palette.primaryAccent,
                    onValueChange = { downloadKbps = it },
                    modifier = Modifier.weight(1f)
                )
                ThrottleSliderRow(
                    label = stringResource(R.string.custom_throttle_upload_label),
                    valueText = formatNetworkSpeedUiText(uploadKbps).asString(),
                    value = uploadKbps,
                    valueRange = NetworkThrottleConfig.MIN_SPEED_KBPS..SLIDER_MAX_UPLOAD_KBPS,
                    step = 10,
                    accentColor = palette.primaryAccent,
                    onValueChange = { uploadKbps = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ThrottleSliderRow(
                    label = stringResource(R.string.custom_throttle_latency_label),
                    valueText = stringResource(R.string.custom_throttle_ms_value, latencyMs),
                    value = latencyMs,
                    valueRange = NetworkThrottleConfig.MIN_LATENCY_MS..SLIDER_MAX_LATENCY_MS,
                    step = 25,
                    accentColor = palette.primaryAccent,
                    onValueChange = { latencyMs = it },
                    modifier = Modifier.weight(1f)
                )
                ThrottleSliderRow(
                    label = stringResource(R.string.custom_throttle_jitter_label),
                    valueText = stringResource(R.string.custom_throttle_jitter_value, jitterMs),
                    value = jitterMs,
                    valueRange = NetworkThrottleConfig.MIN_JITTER_MS..SLIDER_MAX_JITTER_MS,
                    step = 10,
                    accentColor = palette.primaryAccent,
                    onValueChange = { jitterMs = it },
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            ThrottleSliderRow(
                label = stringResource(R.string.custom_throttle_download_label),
                valueText = formatNetworkSpeedUiText(downloadKbps).asString(),
                value = downloadKbps,
                valueRange = NetworkThrottleConfig.MIN_SPEED_KBPS..SLIDER_MAX_DOWNLOAD_KBPS,
                step = 10,
                accentColor = palette.primaryAccent,
                onValueChange = { downloadKbps = it }
            )

            ThrottleSliderRow(
                label = stringResource(R.string.custom_throttle_upload_label),
                valueText = formatNetworkSpeedUiText(uploadKbps).asString(),
                value = uploadKbps,
                valueRange = NetworkThrottleConfig.MIN_SPEED_KBPS..SLIDER_MAX_UPLOAD_KBPS,
                step = 10,
                accentColor = palette.primaryAccent,
                onValueChange = { uploadKbps = it }
            )

            ThrottleSliderRow(
                label = stringResource(R.string.custom_throttle_latency_label),
                valueText = stringResource(R.string.custom_throttle_ms_value, latencyMs),
                value = latencyMs,
                valueRange = NetworkThrottleConfig.MIN_LATENCY_MS..SLIDER_MAX_LATENCY_MS,
                step = 25,
                accentColor = palette.primaryAccent,
                onValueChange = { latencyMs = it }
            )

            ThrottleSliderRow(
                label = stringResource(R.string.custom_throttle_jitter_label),
                valueText = stringResource(R.string.custom_throttle_jitter_value, jitterMs),
                value = jitterMs,
                valueRange = NetworkThrottleConfig.MIN_JITTER_MS..SLIDER_MAX_JITTER_MS,
                step = 10,
                accentColor = palette.primaryAccent,
                onValueChange = { jitterMs = it }
            )
        }

        ThrottleSliderRow(
            label = stringResource(R.string.custom_throttle_loss_label),
            valueText = stringResource(R.string.custom_throttle_percent_value, packetLossPercent),
            value = packetLossPercent,
            valueRange = NetworkThrottleConfig.MIN_PACKET_LOSS_PERCENT..SLIDER_MAX_LOSS_PERCENT,
            step = 1,
            accentColor = palette.primaryAccent,
            onValueChange = { packetLossPercent = it }
        )

        // Cancel & Apply Action Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .clickable(onClick = onDismiss)
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.common_cancel),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    color = Color.White
                )
            }

            Box(
                modifier = Modifier
                    .weight(1.4f)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.primaryAccent)
                    .clickable { onApply(liveConfig) }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.custom_throttle_apply),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    color = palette.onPrimaryAccent
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun ThrottleSliderRow(
    label: String,
    valueText: String,
    value: Int,
    valueRange: IntRange,
    step: Int,
    accentColor: Color,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(valueRange.first, valueRange.last).toFloat()
    val sliderState = rememberSliderState(
        value = clamped,
        trackRange = valueRange.first.toFloat()..valueRange.last.toFloat()
    )
    LaunchedEffect(clamped) {
        if (sliderState.value != clamped) {
            sliderState.value = clamped
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = Color.White.copy(alpha = 0.85f)
            )
            Text(
                text = valueText,
                style = MonoTelemetryStyle,
                color = Color.White
            )
        }
        Slider(
            state = sliderState,
            onValueChange = { raw ->
                val snapped = ((raw / step).roundToInt() * step).coerceIn(valueRange.first, valueRange.last)
                sliderState.value = snapped.toFloat()
                onValueChange(snapped)
            },
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = accentColor,
                inactiveTrackColor = Color.White.copy(alpha = 0.18f)
            )
        )
    }
}

@Preview(showBackground = true, name = "Custom Network Throttle Sheet · Compact")
@Composable
private fun CustomNetworkThrottleSheetCompactPreview() {
    ComponentPreviewSheetContainer(colorTheme = RigColorTheme.COBALT) {
        CustomNetworkThrottleSheetContent(
            currentConfig = NetworkThrottleConfig(
                downloadKbps = 300,
                uploadKbps = 120,
                latencyMs = 350,
                jitterMs = 80,
                packetLossPercent = 4
            ),
            onApply = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 620, name = "Custom Network Throttle Sheet · Wide")
@Composable
private fun CustomNetworkThrottleSheetWidePreview() {
    ComponentPreviewSheetContainer(
        colorTheme = RigColorTheme.CYBER_CYAN,
        adaptiveInfo = RigAdaptiveInfo(
            layoutMode = RigLayoutMode.BENTO,
            windowWidthDp = 620,
            windowHeightDp = 840,
            isWideSheetLayout = true
        )
    ) {
        CustomNetworkThrottleSheetContent(
            currentConfig = NetworkThrottleConfig(
                downloadKbps = 1_200,
                uploadKbps = 400,
                latencyMs = 200,
                jitterMs = 120,
                packetLossPercent = 25
            ),
            onApply = {},
            onDismiss = {}
        )
    }
}
