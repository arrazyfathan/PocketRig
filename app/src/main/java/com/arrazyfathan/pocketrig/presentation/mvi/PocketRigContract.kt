package com.arrazyfathan.pocketrig.presentation.mvi

import android.os.Build
import androidx.compose.runtime.Immutable
import com.arrazyfathan.pocketrig.domain.model.AppUpdateDownloadState
import com.arrazyfathan.pocketrig.domain.model.AppUpdateInfo
import com.arrazyfathan.pocketrig.domain.model.DeviceTelemetry
import com.arrazyfathan.pocketrig.domain.model.NetworkSimulationMode
import com.arrazyfathan.pocketrig.domain.model.NetworkThrottleConfig
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigColorVisionMode
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigSectionTab
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffect
import com.arrazyfathan.pocketrig.domain.model.RigSurfacePreset
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceTarget
import com.arrazyfathan.pocketrig.domain.model.RigToastPosition
import com.arrazyfathan.pocketrig.domain.model.TargetAppInfo
import com.arrazyfathan.pocketrig.presentation.components.RigToastTone
import com.arrazyfathan.pocketrig.presentation.util.UiText

enum class QuickTileType {
    MODE_SWITCH,
    PROFILE_CYCLE,
    NETWORK_SIMULATION
}

enum class WidgetPinType {
    SWITCHER,
    CIRCLE,
    NETWORK_SIMULATION
}

@Immutable
data class AppUpdateUiState(
    val availableUpdate: AppUpdateInfo? = null,
    val isSheetVisible: Boolean = false,
    val isBannerVisible: Boolean = false,
    val isChecking: Boolean = false,
    val downloadState: AppUpdateDownloadState = AppUpdateDownloadState.Idle
)

@Immutable
data class NetworkQaUiState(
    val installedApps: List<TargetAppInfo> = emptyList(),
    val isLoadingApps: Boolean = false,
    val isAppPickerVisible: Boolean = false,
    val isCustomThrottleSheetVisible: Boolean = false,
    val pendingStartAfterAppSelection: Boolean = false
)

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
    val supportsBoldText: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
    val update: AppUpdateUiState = AppUpdateUiState(),
    val networkQa: NetworkQaUiState = NetworkQaUiState(),
    val deviceTelemetry: DeviceTelemetry? = null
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
    data class SetDontKeepActivities(val enabled: Boolean) : PocketRigIntent
    data class SetShowBackgroundAnrs(val enabled: Boolean) : PocketRigIntent
    data class SelectColorVisionMode(val mode: RigColorVisionMode) : PocketRigIntent
    data class SetHighContrastText(val enabled: Boolean) : PocketRigIntent
    data class SetBoldText(val enabled: Boolean) : PocketRigIntent
    data class SelectFontScale(val scale: Float) : PocketRigIntent
    data object ResetQaOverlays : PocketRigIntent
    data class UpdateDeviceTelemetry(val telemetry: DeviceTelemetry) : PocketRigIntent
    data object CopyDeviceTelemetry : PocketRigIntent

    // Network QA Intents
    data object OpenTargetAppPicker : PocketRigIntent
    data class OpenNetworkTargetPickerFromTile(
        val preselectedMode: NetworkSimulationMode? = null,
        val autoStart: Boolean = true
    ) : PocketRigIntent
    data class StartNetworkSimulationFromTile(val preselectedMode: NetworkSimulationMode? = null) : PocketRigIntent
    data object DismissTargetAppPicker : PocketRigIntent
    data class ToggleTargetNetworkPackage(val packageName: String) : PocketRigIntent
    data object ClearTargetNetworkPackages : PocketRigIntent
    data class SelectNetworkProfile(val mode: NetworkSimulationMode) : PocketRigIntent
    data class SetNetworkSimulationEnabled(val enabled: Boolean) : PocketRigIntent
    data class SelectNetworkSimulationMode(val mode: NetworkSimulationMode) : PocketRigIntent
    data class SetOfflineNetworkSimulation(val enabled: Boolean) : PocketRigIntent
    data object OpenCustomNetworkThrottle : PocketRigIntent
    data object DismissCustomNetworkThrottle : PocketRigIntent
    data class SaveCustomNetworkThrottle(val config: NetworkThrottleConfig, val activate: Boolean = false) :
        PocketRigIntent
    data class OnVpnConsentResult(val granted: Boolean) : PocketRigIntent
    data object RequestNotificationPermission : PocketRigIntent
    data class OnNotificationPermissionResult(val granted: Boolean, val continueOfflineStart: Boolean) :
        PocketRigIntent

    // Motion Engine Intents
    data class SelectAnimationScale(val scale: Float) : PocketRigIntent
    data class SetAutoLockScale(val enabled: Boolean) : PocketRigIntent
    data class SetPerChannelScaleEnabled(val enabled: Boolean) : PocketRigIntent
    data class UpdateChannelScales(val windowScale: Float, val transitionScale: Float, val animatorScale: Float) :
        PocketRigIntent

    // Theme & System Intents
    data class SetDarkTheme(val enabled: Boolean) : PocketRigIntent
    data class SetDynamicColor(val enabled: Boolean) : PocketRigIntent
    data class SelectColorTheme(val theme: RigColorTheme) : PocketRigIntent
    data class SelectAppIconTheme(val theme: RigColorTheme) : PocketRigIntent
    data class SelectToastPosition(val position: RigToastPosition) : PocketRigIntent
    data class SelectSurfacePreset(val preset: RigSurfacePreset) : PocketRigIntent
    data class SetSurfaceEffect(val target: RigSurfaceTarget, val effect: RigSurfaceEffect) : PocketRigIntent
    data object AttemptAutoGrant : PocketRigIntent
    data object CopyAdbCommand : PocketRigIntent
    data object CopyWirelessAdbCommand : PocketRigIntent
    data class RequestQuickTile(val type: QuickTileType) : PocketRigIntent
    data class RequestPinWidget(val type: WidgetPinType) : PocketRigIntent
    data object OpenWriteSettingsPermission : PocketRigIntent
    data object OpenDeveloperOptions : PocketRigIntent
    data object Refresh : PocketRigIntent

    // In-App Update Intents
    data class CheckForUpdates(val userInitiated: Boolean = false) : PocketRigIntent
    data object OpenUpdateSheet : PocketRigIntent
    data object DismissUpdateSheet : PocketRigIntent
    data object StartUpdateDownload : PocketRigIntent
    data object CancelUpdateDownload : PocketRigIntent
    data object InstallDownloadedUpdate : PocketRigIntent
}

sealed interface PocketRigEffect {
    data class ShowToast(val title: UiText, val description: UiText, val tone: RigToastTone = RigToastTone.INFO) :
        PocketRigEffect
    data class CopyToClipboard(val label: UiText, val text: UiText) : PocketRigEffect {
        constructor(label: UiText, text: String) : this(label, UiText.DynamicString(text))
    }
    data object NavigateToHome : PocketRigEffect
    data class PromptAddQuickTile(val type: QuickTileType) : PocketRigEffect
    data class PromptPinWidget(val type: WidgetPinType) : PocketRigEffect
    data object LaunchWriteSettingsScreen : PocketRigEffect
    data object LaunchDeveloperOptions : PocketRigEffect
    data object RequestVpnConsent : PocketRigEffect
    data class RequestNotificationPermission(val continueOfflineStart: Boolean) : PocketRigEffect
    data object LaunchNotificationSettings : PocketRigEffect
    data class InstallApk(val apkFilePath: String) : PocketRigEffect
}
