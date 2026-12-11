package com.arrazyfathan.pocketrig.presentation.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.presentation.adaptive.RigAdaptiveSheetMaxWidth
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import com.arrazyfathan.pocketrig.presentation.theme.RigDarkSheetBg
import com.arrazyfathan.pocketrig.presentation.util.formatDurationShortUiText
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import kotlin.math.roundToInt

private const val MIN_CUSTOM_MINUTES = 1
private const val MAX_CUSTOM_MINUTES = 480
private val QUICK_CUSTOM_PRESETS = listOf(5, 10, 45, 90, 120, 240)

/**
 * Formats minutes into a compact localized label for chips & headers (e.g., 45 -> "45m", 90 -> "1h 30m", 120 -> "2h").
 */
@Composable
fun formatDurationLabel(minutes: Int): String = formatDurationShortUiText(minutes).asString()

/**
 * Modal Bottom Sheet for picking a custom Auto-Return to Pocket Safe timer duration (1m–8h).
 */
@Composable
fun CustomAutoRevertBottomSheet(currentMinutes: Int, onConfirmMinutes: (Int) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetMaxWidth = RigAdaptiveSheetMaxWidth,
        containerColor = RigDarkSheetBg,
        contentColor = Color.White,
        shape = ContinuousRoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    ) {
        CustomAutoRevertSheetContent(
            currentMinutes = currentMinutes,
            onConfirmMinutes = onConfirmMinutes,
            onDismiss = onDismiss
        )
    }
}

@Composable
internal fun CustomAutoRevertSheetContent(currentMinutes: Int, onConfirmMinutes: (Int) -> Unit, onDismiss: () -> Unit) {
    val palette = LocalRigPalette.current
    val initialMinutes = if (currentMinutes in MIN_CUSTOM_MINUTES..MAX_CUSTOM_MINUTES) {
        currentMinutes
    } else {
        45
    }
    var selectedMinutes by rememberSaveable(currentMinutes) { mutableIntStateOf(initialMinutes) }
    var textInput by rememberSaveable(currentMinutes) { mutableStateOf(initialMinutes.toString()) }

    fun updateMinutes(newVal: Int) {
        val clamped = newVal.coerceIn(MIN_CUSTOM_MINUTES, MAX_CUSTOM_MINUTES)
        selectedMinutes = clamped
        textInput = clamped.toString()
    }

    val parsedInput = textInput.toIntOrNull()
    val isValid = parsedInput != null && parsedInput in MIN_CUSTOM_MINUTES..MAX_CUSTOM_MINUTES

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.custom_timer_title),
                style = MaterialTheme.typography.headlineMediumEmphasized,
                color = Color.White
            )
            Text(
                text = stringResource(R.string.custom_timer_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.68f)
            )
        }

        // Live Duration Display + Stepper Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ContinuousRoundedCornerShape(22.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.12f),
                    shape = ContinuousRoundedCornerShape(22.dp)
                )
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StepButton(
                label = stringResource(R.string.custom_timer_step_minus),
                onClick = { updateMinutes(selectedMinutes - 5) }
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = formatDurationLabel(selectedMinutes),
                    style = MaterialTheme.typography.displayLargeEmphasized,
                    color = Color.White
                )
                Text(
                    text = pluralStringResource(
                        R.plurals.duration_minutes,
                        selectedMinutes,
                        selectedMinutes
                    ),
                    style = MonoTelemetryStyle,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }

            StepButton(
                label = stringResource(R.string.custom_timer_step_plus),
                onClick = { updateMinutes(selectedMinutes + 5) }
            )
        }

        // Smooth Slider (1m..180m)
        val clampedSliderValue = selectedMinutes.coerceIn(MIN_CUSTOM_MINUTES, 180).toFloat()
        val sliderState = rememberSliderState(
            value = clampedSliderValue,
            trackRange = MIN_CUSTOM_MINUTES.toFloat()..180f
        )
        LaunchedEffect(clampedSliderValue) {
            if (sliderState.value != clampedSliderValue) {
                sliderState.value = clampedSliderValue
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Slider(
                state = sliderState,
                onValueChange = { raw ->
                    sliderState.value = raw
                    updateMinutes(raw.roundToInt())
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = palette.primaryAccent,
                    inactiveTrackColor = Color.White.copy(alpha = 0.18f)
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.custom_timer_slider_min),
                    style = MonoTelemetryStyle,
                    color = Color.White.copy(alpha = 0.5f)
                )
                Text(
                    text = stringResource(R.string.custom_timer_slider_max),
                    style = MonoTelemetryStyle,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }

        // Quick Custom Presets
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.custom_timer_quick_picks),
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = Color.White.copy(alpha = 0.72f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QUICK_CUSTOM_PRESETS.forEach { preset ->
                    val isSelected = selectedMinutes == preset
                    val shape = RoundedCornerShape(999.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(
                                if (isSelected) palette.primaryAccent else Color.White.copy(alpha = 0.08f)
                            )
                            .clickable { updateMinutes(preset) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = formatDurationLabel(preset),
                            style = MonoTelemetryStyle,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Exact Minute Input
        OutlinedTextField(
            value = textInput,
            onValueChange = { raw ->
                val filtered = raw.filter { it.isDigit() }.take(3)
                textInput = filtered
                filtered.toIntOrNull()?.let { parsed ->
                    if (parsed in MIN_CUSTOM_MINUTES..MAX_CUSTOM_MINUTES) {
                        selectedMinutes = parsed
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.custom_timer_input_label)) },
            suffix = { Text(stringResource(R.string.custom_timer_input_suffix), style = MonoTelemetryStyle) },
            singleLine = true,
            isError = textInput.isNotEmpty() && !isValid,
            supportingText = if (textInput.isNotEmpty() && !isValid) {
                {
                    Text(
                        stringResource(
                            R.string.custom_timer_input_error,
                            MIN_CUSTOM_MINUTES,
                            MAX_CUSTOM_MINUTES
                        )
                    )
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = ContinuousRoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.primaryAccent,
                unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = Color.White.copy(alpha = 0.85f),
                unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
                focusedSuffixColor = Color.White.copy(alpha = 0.7f),
                unfocusedSuffixColor = Color.White.copy(alpha = 0.5f),
                cursorColor = Color.White
            )
        )

        // Cancel & Confirm Action Row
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

            val confirmBg = if (isValid) palette.primaryAccent else Color.White.copy(alpha = 0.16f)
            Box(
                modifier = Modifier
                    .weight(1.4f)
                    .clip(RoundedCornerShape(999.dp))
                    .background(confirmBg)
                    .clickable(enabled = isValid) {
                        parsedInput?.let { onConfirmMinutes(it) }
                    }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = parsedInput?.takeIf { isValid }?.let {
                        stringResource(R.string.custom_timer_set_value_button, formatDurationLabel(it))
                    } ?: stringResource(R.string.custom_timer_set_button),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    color = if (isValid) palette.onPrimaryAccent else Color.White.copy(alpha = 0.45f)
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun StepButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(56.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MonoTelemetryStyle,
            color = Color.White,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true, name = "Custom Auto-Return Sheet · Cobalt (45m)")
@Composable
private fun CustomAutoRevertSheetPreview() {
    ComponentPreviewSheetContainer(colorTheme = RigColorTheme.COBALT) {
        CustomAutoRevertSheetContent(
            currentMinutes = 45,
            onConfirmMinutes = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, name = "Custom Auto-Return Sheet · Emerald (90m)")
@Composable
private fun CustomAutoRevertSheetEmeraldPreview() {
    ComponentPreviewSheetContainer(colorTheme = RigColorTheme.EMERALD) {
        CustomAutoRevertSheetContent(
            currentMinutes = 90,
            onConfirmMinutes = {},
            onDismiss = {}
        )
    }
}
