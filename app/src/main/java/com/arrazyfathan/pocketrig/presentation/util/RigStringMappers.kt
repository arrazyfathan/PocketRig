package com.arrazyfathan.pocketrig.presentation.util

import androidx.annotation.StringRes
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.PermissionGrantResult
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigSectionTab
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
fun RigToastPosition.labelRes(): Int = when (this) {
    RigToastPosition.TOP -> R.string.toast_position_top
    RigToastPosition.BOTTOM -> R.string.toast_position_bottom
}

@StringRes
fun PermissionGrantResult.messageRes(): Int = when (this) {
    PermissionGrantResult.ALREADY_GRANTED -> R.string.grant_already_granted
    PermissionGrantResult.GRANTED_VIA_ROOT -> R.string.grant_via_root
    PermissionGrantResult.GRANTED_VIA_SHELL -> R.string.grant_via_shell
    PermissionGrantResult.SHIZUKU_DETECTED -> R.string.grant_shizuku_detected
    PermissionGrantResult.ROOT_UNAVAILABLE -> R.string.grant_root_unavailable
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
