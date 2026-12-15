package com.arrazyfathan.pocketrig.presentation.util

import androidx.annotation.StringRes
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.AppUpdateError
import com.arrazyfathan.pocketrig.domain.model.NetworkSimulationMode
import com.arrazyfathan.pocketrig.domain.model.NetworkThrottleConfig
import com.arrazyfathan.pocketrig.domain.model.PermissionGrantResult
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigColorVisionMode
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigSectionTab
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffect
import com.arrazyfathan.pocketrig.domain.model.RigSurfacePreset
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceTarget
import com.arrazyfathan.pocketrig.domain.model.RigToastPosition

@StringRes
fun RigProfile.titleRes(): Int = when (this) {
    RigProfile.POCKET_SAFE -> R.string.profile_pocket_safe_title
    RigProfile.DESK_RIG -> R.string.profile_desk_rig_title
    RigProfile.QA_INSPECTOR -> R.string.profile_qa_inspector_title
}

@StringRes
fun RigProfile.shortLabelRes(): Int = when (this) {
    RigProfile.POCKET_SAFE -> R.string.profile_pocket_safe_short
    RigProfile.DESK_RIG -> R.string.profile_desk_rig_short
    RigProfile.QA_INSPECTOR -> R.string.profile_qa_inspector_short
}

@StringRes
fun RigSectionTab.labelRes(): Int = when (this) {
    RigSectionTab.WORKSTATION -> R.string.tab_workstation
    RigSectionTab.INSPECTOR -> R.string.tab_inspector
    RigSectionTab.MOTION -> R.string.tab_motion
}

@StringRes
fun RigColorTheme.labelRes(): Int = when (this) {
    RigColorTheme.COBALT -> R.string.theme_cobalt
    RigColorTheme.MIDNIGHT_BLUE -> R.string.theme_midnight
    RigColorTheme.SKY_BLUE -> R.string.theme_sky
    RigColorTheme.OBSIDIAN -> R.string.theme_obsidian
    RigColorTheme.CERAMIC -> R.string.theme_ceramic
    RigColorTheme.EMERALD -> R.string.theme_emerald
    RigColorTheme.SUNSET -> R.string.theme_sunset
    RigColorTheme.VIOLET -> R.string.theme_violet
    RigColorTheme.CYBER_CYAN -> R.string.theme_cyan
}

@StringRes
fun RigColorVisionMode.labelRes(): Int = when (this) {
    RigColorVisionMode.OFF -> R.string.vision_mode_off
    RigColorVisionMode.MONOCHROMACY -> R.string.vision_mode_grayscale
    RigColorVisionMode.PROTANOMALY -> R.string.vision_mode_protan
    RigColorVisionMode.DEUTERANOMALY -> R.string.vision_mode_deutan
    RigColorVisionMode.TRITANOMALY -> R.string.vision_mode_tritan
}

@StringRes
fun RigColorVisionMode.descRes(): Int = when (this) {
    RigColorVisionMode.OFF -> R.string.vision_mode_off_desc
    RigColorVisionMode.MONOCHROMACY -> R.string.vision_mode_grayscale_desc
    RigColorVisionMode.PROTANOMALY -> R.string.vision_mode_protan_desc
    RigColorVisionMode.DEUTERANOMALY -> R.string.vision_mode_deutan_desc
    RigColorVisionMode.TRITANOMALY -> R.string.vision_mode_tritan_desc
}

@StringRes
fun RigToastPosition.labelRes(): Int = when (this) {
    RigToastPosition.TOP -> R.string.toast_position_top
    RigToastPosition.BOTTOM -> R.string.toast_position_bottom
}

@StringRes
fun RigSurfaceEffect.labelRes(): Int = when (this) {
    RigSurfaceEffect.LIQUID_GLASS -> R.string.effects_mode_liquid_glass
    RigSurfaceEffect.BLUR -> R.string.effects_mode_blur
    RigSurfaceEffect.MATERIAL -> R.string.effects_mode_material
}

@StringRes
fun RigSurfaceEffect.shortLabelRes(): Int = when (this) {
    RigSurfaceEffect.LIQUID_GLASS -> R.string.effects_mode_short_glass
    RigSurfaceEffect.BLUR -> R.string.effects_mode_short_blur
    RigSurfaceEffect.MATERIAL -> R.string.effects_mode_short_material
}

@StringRes
fun RigSurfaceTarget.labelRes(): Int = when (this) {
    RigSurfaceTarget.BOTTOM_NAV -> R.string.effects_target_bottom_nav
    RigSurfaceTarget.TOAST -> R.string.effects_target_toast
    RigSurfaceTarget.CARDS -> R.string.effects_target_cards
    RigSurfaceTarget.TOP_BAR -> R.string.effects_target_top_bar
}

@StringRes
fun RigSurfacePreset.labelRes(): Int = when (this) {
    RigSurfacePreset.PERFORMANCE -> R.string.effects_preset_performance
    RigSurfacePreset.BALANCED -> R.string.effects_preset_balanced
    RigSurfacePreset.ALL_BLUR -> R.string.effects_preset_all_blur
    RigSurfacePreset.MAX_GLASS -> R.string.effects_preset_max_glass
}

@StringRes
fun RigSurfacePreset.descRes(): Int = when (this) {
    RigSurfacePreset.PERFORMANCE -> R.string.effects_preset_performance_desc
    RigSurfacePreset.BALANCED -> R.string.effects_preset_balanced_desc
    RigSurfacePreset.ALL_BLUR -> R.string.effects_preset_all_blur_desc
    RigSurfacePreset.MAX_GLASS -> R.string.effects_preset_max_glass_desc
}

@StringRes
fun PermissionGrantResult.messageRes(): Int = when (this) {
    PermissionGrantResult.ALREADY_GRANTED -> R.string.grant_already_granted
    PermissionGrantResult.GRANTED_VIA_ROOT -> R.string.grant_via_root
    PermissionGrantResult.GRANTED_VIA_SHELL -> R.string.grant_via_shell
    PermissionGrantResult.SHIZUKU_DETECTED -> R.string.grant_shizuku_detected
    PermissionGrantResult.ROOT_UNAVAILABLE -> R.string.grant_root_unavailable
}

@StringRes
fun AppUpdateError.messageRes(): Int = when (this) {
    AppUpdateError.NETWORK -> R.string.update_error_network
    AppUpdateError.NO_APK_ASSET -> R.string.update_error_no_apk
    AppUpdateError.CHECKSUM_MISMATCH -> R.string.update_error_checksum
    AppUpdateError.STORAGE_OR_IO -> R.string.update_error_storage
}

@StringRes
fun NetworkSimulationMode.shortLabelRes(): Int = when (this) {
    NetworkSimulationMode.OFF -> R.string.network_mode_off
    NetworkSimulationMode.OFFLINE_BLACKHOLE -> R.string.network_mode_offline
    NetworkSimulationMode.EDGE_2G -> R.string.network_mode_edge_2g
    NetworkSimulationMode.SLOW_3G -> R.string.network_mode_slow_3g
    NetworkSimulationMode.FLAKY_MOBILE -> R.string.network_mode_flaky
    NetworkSimulationMode.CUSTOM -> R.string.network_mode_custom
}

@StringRes
fun NetworkSimulationMode.widgetPillLabelRes(): Int = when (this) {
    NetworkSimulationMode.OFF -> R.string.network_mode_off
    NetworkSimulationMode.OFFLINE_BLACKHOLE -> R.string.network_mode_offline
    NetworkSimulationMode.EDGE_2G -> R.string.network_mode_edge_2g
    NetworkSimulationMode.SLOW_3G -> R.string.network_mode_3g_short
    NetworkSimulationMode.FLAKY_MOBILE -> R.string.network_mode_flaky
    NetworkSimulationMode.CUSTOM -> R.string.network_mode_custom
}

@StringRes
fun NetworkSimulationMode.titleRes(): Int = when (this) {
    NetworkSimulationMode.OFF -> R.string.network_mode_off
    NetworkSimulationMode.OFFLINE_BLACKHOLE -> R.string.control_network_offline_title
    NetworkSimulationMode.EDGE_2G -> R.string.network_mode_edge_2g_full
    NetworkSimulationMode.SLOW_3G -> R.string.network_mode_slow_3g
    NetworkSimulationMode.FLAKY_MOBILE -> R.string.network_mode_flaky_full
    NetworkSimulationMode.CUSTOM -> R.string.network_mode_custom
}

fun formatNetworkSpeedUiText(kbps: Int): UiText = if (kbps >= 1_000) {
    val formatted = String.format(java.util.Locale.US, "%.1f", kbps / 1_000.0).removeSuffix(".0")
    UiText.StringResource(R.string.network_speed_mbps, formatted)
} else {
    UiText.StringResource(R.string.network_speed_kbps, kbps)
}

fun NetworkThrottleConfig.detailSummaryUiText(): UiText {
    val safe = sanitized()
    return UiText.StringResource(
        R.string.network_throttle_metrics_detail,
        formatNetworkSpeedUiText(safe.downloadKbps),
        formatNetworkSpeedUiText(safe.uploadKbps),
        safe.latencyMs,
        safe.jitterMs,
        safe.packetLossPercent
    )
}

fun formatByteCount(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = 1024.0
    val mb = kb * 1024.0
    return when {
        bytes >= mb -> String.format(java.util.Locale.US, "%.1f MB", bytes / mb)
        bytes >= kb -> String.format(java.util.Locale.US, "%.0f KB", bytes / kb)
        else -> "$bytes B"
    }
}

/**
 * Formats minutes into a compact localized [UiText] (e.g., 0 -> "Off", 45 -> "45m", 90 -> "1h 30m", 120 -> "2h").
 */
fun formatDurationShortUiText(minutes: Int): UiText {
    if (minutes <= 0) return UiText.StringResource(R.string.common_off)
    val hours = minutes / 60
    val remMins = minutes % 60
    return when {
        hours == 0 -> UiText.StringResource(R.string.common_minutes_short, minutes)
        remMins == 0 -> UiText.StringResource(R.string.common_hours_short, hours)
        else -> UiText.StringResource(R.string.common_hours_minutes_short, hours, remMins)
    }
}
