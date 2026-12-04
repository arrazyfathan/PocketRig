package dev.pocketrig.presentation.mvi

import android.os.Build
import androidx.compose.runtime.Immutable
import dev.pocketrig.domain.model.RigProfile
import dev.pocketrig.domain.model.RigSectionTab
import dev.pocketrig.domain.model.RigState

enum class QuickTileType {
    MODE_SWITCH,
    PROFILE_CYCLE,
}

@Immutable
data class PocketRigUiState(
    val rig: RigState = RigState(),
    val selectedTab: RigSectionTab = RigSectionTab.WORKSTATION,
    val availableScales: List<Float> = RigState.AVAILABLE_SCALES,
    val fontScalePresets: List<Float> = RigState.FONT_SCALE_PRESETS,
    val autoRevertOptions: List<Int> = RigState.AUTO_REVERT_OPTIONS_MINUTES,
    val canRequestQuickSettingsTile: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
    val supportsDynamicColor: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
)

sealed interface PocketRigIntent {
    data class SelectProfile(val profile: RigProfile) : PocketRigIntent
    data object TogglePrimaryMode : PocketRigIntent
    data object SafeExitToHome : PocketRigIntent
    data class SelectTab(val tab: RigSectionTab) : PocketRigIntent

    // Workstation Intents
    data class SetDeveloperOptions(val enabled: Boolean) : PocketRigIntent
    data class SetUsbDebugging(val enabled: Boolean) : PocketRigIntent
    data class SetWirelessDebugging(val enabled: Boolean) : PocketRigIntent
    data class SetStayAwake(val enabled: Boolean) : PocketRigIntent
    data class SetAutoStayAwake(val enabled: Boolean) : PocketRigIntent
    data class SetRevertOnUsbUnplug(val enabled: Boolean) : PocketRigIntent
    data class SetRestoreAdb(val enabled: Boolean) : PocketRigIntent
    data class SelectAutoRevertMinutes(val minutes: Int) : PocketRigIntent

    // QA Inspector Intents
    data class SetShowTaps(val enabled: Boolean) : PocketRigIntent
    data class SetPointerLocation(val enabled: Boolean) : PocketRigIntent
    data class SetForceRtl(val enabled: Boolean) : PocketRigIntent
    data class SelectFontScale(val scale: Float) : PocketRigIntent

    // Motion Engine Intents
    data class SelectAnimationScale(val scale: Float) : PocketRigIntent
    data class SetAutoLockScale(val enabled: Boolean) : PocketRigIntent
    data class SetPerChannelScaleEnabled(val enabled: Boolean) : PocketRigIntent
    data class UpdateChannelScales(
        val windowScale: Float,
        val transitionScale: Float,
        val animatorScale: Float,
    ) : PocketRigIntent

    // Theme & System Intents
    data class SetDarkTheme(val enabled: Boolean) : PocketRigIntent
    data class SetDynamicColor(val enabled: Boolean) : PocketRigIntent
    data object AttemptAutoGrant : PocketRigIntent
    data object CopyAdbCommand : PocketRigIntent
    data class RequestQuickTile(val type: QuickTileType) : PocketRigIntent
    data object Refresh : PocketRigIntent
}

sealed interface PocketRigEffect {
    data class ShowSnackbar(val message: String) : PocketRigEffect
    data class CopyToClipboard(val label: String, val text: String) : PocketRigEffect
    data object NavigateToHome : PocketRigEffect
    data class PromptAddQuickTile(val type: QuickTileType) : PocketRigEffect
}
