package com.arrazyfathan.pocketrig.domain.model

import androidx.compose.runtime.Immutable
import kotlin.math.abs

@Immutable
data class RigState(
    val hasPermission: Boolean = false,
    val hasWriteSettingsPermission: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val isDarkTheme: Boolean = false,
    val isDynamicColor: Boolean = false,
    val colorTheme: RigColorTheme = RigColorTheme.COBALT,
    val appIconTheme: RigColorTheme = RigColorTheme.COBALT,
    val toastPosition: RigToastPosition = RigToastPosition.TOP,
    val surfaceEffects: RigSurfaceEffectsConfig = RigSurfaceEffectsConfig.DEFAULT,
    val activeProfile: RigProfile = RigProfile.POCKET_SAFE,
    val isDevOptionsEnabled: Boolean = false,
    val isUsbDebuggingEnabled: Boolean = false,
    val isWirelessDebuggingEnabled: Boolean = false,
    val isStayAwakeEnabled: Boolean = false,
    val isAutoStayAwakeEnabled: Boolean = true,
    val isRevertOnUsbUnplugEnabled: Boolean = false,
    val isShowTapsEnabled: Boolean = false,
    val isPointerLocationEnabled: Boolean = false,
    val isForceRtlEnabled: Boolean = false,
    val isDontKeepActivitiesEnabled: Boolean = false,
    val isShowBackgroundAnrsEnabled: Boolean = false,
    val colorVisionMode: RigColorVisionMode = RigColorVisionMode.OFF,
    val isHighContrastTextEnabled: Boolean = false,
    val isBoldTextEnabled: Boolean = false,
    val fontScale: Float = 1.0f,
    val localIpAddress: String? = null,
    val isAutoLockEnabled: Boolean = true,
    val isRestoreAdbEnabled: Boolean = true,
    val targetScale: Float = 0.5f,
    val isPerChannelScaleEnabled: Boolean = false,
    val targetWindowScale: Float = 0.5f,
    val targetTransitionScale: Float = 0.5f,
    val targetAnimatorScale: Float = 0.5f,
    val windowAnimationScale: Float = 0.5f,
    val transitionAnimationScale: Float = 0.5f,
    val animatorDurationScale: Float = 0.5f,
    val autoRevertMinutes: Int = 0,
    val isShizukuInstalled: Boolean = false,
    val networkSimulationMode: NetworkSimulationMode = NetworkSimulationMode.OFF,
    val selectedNetworkProfile: NetworkSimulationMode = NetworkSimulationMode.OFFLINE_BLACKHOLE,
    val customNetworkThrottle: NetworkThrottleConfig = NetworkThrottleConfig.DEFAULT,
    val targetNetworkPackages: Set<String> = emptySet(),
    val recentNetworkPackages: List<String> = emptyList()
) {
    val hasActiveQaControls: Boolean
        get() = isShowTapsEnabled || isPointerLocationEnabled || isForceRtlEnabled || isDontKeepActivitiesEnabled ||
            isShowBackgroundAnrsEnabled ||
            colorVisionMode != RigColorVisionMode.OFF ||
            isHighContrastTextEnabled ||
            isBoldTextEnabled ||
            abs(
                fontScale - 1.0f
            ) >= 0.03f || networkSimulationMode.isActive

    companion object {
        const val ADB_GRANT_COMMAND =
            "adb shell pm grant com.arrazyfathan.pocketrig android.permission.WRITE_SECURE_SETTINGS"

        val AVAILABLE_SCALES = listOf(0.0f, 0.25f, 0.5f, 1.0f, 2.0f, 5.0f)
        val FONT_SCALE_PRESETS = listOf(0.85f, 1.0f, 1.15f, 1.3f, 1.5f)
        val AUTO_REVERT_OPTIONS_MINUTES = listOf(0, 15, 30, 60)

        fun nextScaleInCycle(current: Float, scales: List<Float> = AVAILABLE_SCALES): Float {
            if (scales.isEmpty()) return 0.5f
            val currentIndex = scales.indexOfFirst { abs(it - current) < 0.001f }
            return if (currentIndex == -1 || currentIndex == scales.lastIndex) {
                scales.first()
            } else {
                scales[currentIndex + 1]
            }
        }

        fun resolveChannelTargets(
            perChannelEnabled: Boolean,
            uniformTarget: Float,
            windowTarget: Float,
            transitionTarget: Float,
            animatorTarget: Float
        ): Triple<Float, Float, Float> = if (perChannelEnabled) {
            Triple(windowTarget, transitionTarget, animatorTarget)
        } else {
            Triple(uniformTarget, uniformTarget, uniformTarget)
        }
    }
}
