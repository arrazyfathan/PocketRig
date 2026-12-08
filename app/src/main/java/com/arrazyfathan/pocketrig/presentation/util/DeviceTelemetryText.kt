package com.arrazyfathan.pocketrig.presentation.util

import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.DeviceTelemetry
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.model.WindowWidthClass
import kotlin.math.abs
import kotlin.math.round

internal fun formatDeviceTelemetryMarkdown(telemetry: DeviceTelemetry, rig: RigState): UiText = UiText.StringResource(
    R.string.device_telemetry_markdown,
    telemetry.deviceText(),
    telemetry.viewportText(markdown = true),
    telemetry.displayText(markdown = true),
    rig.qaTelemetryText()
)

internal fun DeviceTelemetry.deviceText(): UiText =
    UiText.StringResource(R.string.device_telemetry_device_value, deviceModel, androidRelease, apiLevel)

internal fun DeviceTelemetry.viewportText(markdown: Boolean = false): UiText = UiText.StringResource(
    if (markdown) R.string.device_telemetry_viewport_markdown else R.string.device_telemetry_viewport_value,
    widthDp,
    heightDp,
    smallestWidthDp,
    UiText.StringResource(widthClass.labelRes())
)

internal fun DeviceTelemetry.displayText(markdown: Boolean = false): UiText = UiText.StringResource(
    if (markdown) R.string.device_telemetry_display_markdown else R.string.device_telemetry_display_value,
    densityDpi,
    densityBucket.qualifier,
    refreshRateHz?.let { rate ->
        val rounded = (round(rate.toDouble() * 100) / 100).toString().removeSuffix(".0")
        UiText.StringResource(R.string.device_telemetry_refresh_rate, rounded)
    } ?: UiText.StringResource(R.string.device_telemetry_refresh_unavailable)
)

internal fun RigState.qaTelemetryText(): UiText = UiText.StringResource(
    R.string.device_telemetry_qa_value,
    formatTelemetryScale(fontScale),
    isBoldTextEnabled.onOffText(),
    isHighContrastTextEnabled.onOffText(),
    UiText.StringResource(colorVisionMode.labelRes()),
    isForceRtlEnabled.onOffText(),
    formatLiveAnimationScale(),
    isDontKeepActivitiesEnabled.onOffText()
)

private fun RigState.formatLiveAnimationScale(): String {
    val isUniform = abs(windowAnimationScale - transitionAnimationScale) < SCALE_EPSILON &&
        abs(windowAnimationScale - animatorDurationScale) < SCALE_EPSILON
    return if (isUniform) {
        "${formatTelemetryScale(animatorDurationScale)}x"
    } else {
        "${formatTelemetryScale(windowAnimationScale)}x/" +
            "${formatTelemetryScale(transitionAnimationScale)}x/" +
            "${formatTelemetryScale(animatorDurationScale)}x"
    }
}

internal fun formatTelemetryScale(scale: Float): String {
    val rounded = round(scale.toDouble() * 100.0) / 100.0
    return rounded.toString()
}

private fun Boolean.onOffText(): UiText = UiText.StringResource(if (this) R.string.common_on else R.string.common_off)

private fun WindowWidthClass.labelRes(): Int = when (this) {
    WindowWidthClass.COMPACT -> R.string.device_telemetry_compact
    WindowWidthClass.MEDIUM -> R.string.device_telemetry_medium
    WindowWidthClass.EXPANDED -> R.string.device_telemetry_expanded
}

private const val SCALE_EPSILON = 0.001f
