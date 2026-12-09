package com.arrazyfathan.pocketrig.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import androidx.core.content.ContextCompat
import com.arrazyfathan.pocketrig.data.local.RigPreferencesDataSource
import com.arrazyfathan.pocketrig.data.system.InstalledAppsDataSource
import com.arrazyfathan.pocketrig.data.system.PermissionGranterDataSource
import com.arrazyfathan.pocketrig.data.system.SystemSettingsDataSource
import com.arrazyfathan.pocketrig.domain.model.NetworkSimulationMode
import com.arrazyfathan.pocketrig.domain.model.NetworkThrottleConfig
import com.arrazyfathan.pocketrig.domain.model.PermissionGrantResult
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigColorVisionMode
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffect
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffectsConfig
import com.arrazyfathan.pocketrig.domain.model.RigSurfacePreset
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceTarget
import com.arrazyfathan.pocketrig.domain.model.RigToastPosition
import com.arrazyfathan.pocketrig.domain.model.TargetAppInfo
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import com.arrazyfathan.pocketrig.service.AppIconManager
import com.arrazyfathan.pocketrig.service.AutoRevertJobService
import com.arrazyfathan.pocketrig.service.RigNetworkGuardVpnService
import com.arrazyfathan.pocketrig.service.ScaleGuardJobService
import com.arrazyfathan.pocketrig.service.SurfaceSyncNotifier
import kotlin.math.abs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PocketRigRepositoryImpl(
    private val context: Context,
    private val prefs: RigPreferencesDataSource,
    private val systemSettings: SystemSettingsDataSource,
    private val permissionGranter: PermissionGranterDataSource,
    private val installedApps: InstalledAppsDataSource
) : PocketRigRepository {

    private val _stateFlow = MutableStateFlow(readSnapshot())
    override val stateFlow: Flow<RigState> = _stateFlow.asStateFlow()

    private val _networkRevokedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val networkRevokedEvents: Flow<Unit> = _networkRevokedEvents.asSharedFlow()

    override fun getCurrentState(): RigState = readSnapshot()

    override fun refresh() {
        val next = readSnapshot()
        _stateFlow.update { next }
    }

    override fun applyProfile(profile: RigProfile): Boolean {
        if (!systemSettings.hasSecureSettingsPermission()) return false
        val dailyScale = prefs.dailyPreferredScale

        when (profile) {
            RigProfile.POCKET_SAFE -> {
                systemSettings.isShowTapsEnabled = false
                systemSettings.isPointerLocationEnabled = false
                systemSettings.fontScale = 1.0f
                systemSettings.isForceRtlEnabled = false
                systemSettings.isDontKeepActivitiesEnabled = false
                systemSettings.isShowBackgroundAnrsEnabled = false
                systemSettings.colorVisionMode = RigColorVisionMode.OFF
                systemSettings.isHighContrastTextEnabled = false
                systemSettings.isBoldTextEnabled = false
                systemSettings.isStayAwakeOnChargeEnabled = false
                systemSettings.isWirelessDebuggingEnabled = false
                systemSettings.isUsbDebuggingEnabled = false
                systemSettings.isDevOptionsEnabled = false

                prefs.isPerChannelScaleEnabled = false
                prefs.targetScale = dailyScale
                prefs.autoRevertDeadlineMillis = 0L
                AutoRevertJobService.cancel(context)
                RigNetworkGuardVpnService.stop(context)
            }

            RigProfile.DESK_RIG -> {
                systemSettings.isDevOptionsEnabled = true
                if (prefs.isRestoreAdbEnabled) {
                    systemSettings.isUsbDebuggingEnabled = true
                }
                if (prefs.isAutoStayAwakeEnabled) {
                    systemSettings.isStayAwakeOnChargeEnabled = true
                }
                systemSettings.isShowTapsEnabled = false
                systemSettings.isPointerLocationEnabled = false
                systemSettings.isForceRtlEnabled = false
                systemSettings.isDontKeepActivitiesEnabled = false
                systemSettings.isShowBackgroundAnrsEnabled = false
                systemSettings.colorVisionMode = RigColorVisionMode.OFF
                systemSettings.isHighContrastTextEnabled = false
                systemSettings.isBoldTextEnabled = false

                prefs.isPerChannelScaleEnabled = false
                prefs.targetScale = dailyScale
                scheduleAutoRevertIfConfigured()
            }

            RigProfile.QA_INSPECTOR -> {
                systemSettings.isDevOptionsEnabled = true
                if (prefs.isRestoreAdbEnabled) {
                    systemSettings.isUsbDebuggingEnabled = true
                }
                systemSettings.isShowTapsEnabled = true

                prefs.isPerChannelScaleEnabled = false
                prefs.targetScale = 2.0f
                scheduleAutoRevertIfConfigured()
            }
        }

        enforceAnimationScale()
        syncAndRefresh()
        return true
    }

    override fun setDevMode(enabled: Boolean): Boolean =
        applyProfile(if (enabled) RigProfile.DESK_RIG else RigProfile.POCKET_SAFE)

    override fun setUsbDebugging(enabled: Boolean): Boolean {
        if (!systemSettings.hasSecureSettingsPermission()) return false
        systemSettings.isUsbDebuggingEnabled = enabled
        syncAndRefresh()
        return true
    }

    override fun setWirelessDebugging(enabled: Boolean): Boolean {
        if (!systemSettings.hasSecureSettingsPermission()) return false
        systemSettings.isWirelessDebuggingEnabled = enabled
        syncAndRefresh()
        return true
    }

    override fun setStayAwakeOnCharge(enabled: Boolean): Boolean {
        if (!systemSettings.hasSecureSettingsPermission()) return false
        systemSettings.isStayAwakeOnChargeEnabled = enabled
        syncAndRefresh()
        return true
    }

    override fun setAutoStayAwake(enabled: Boolean) {
        prefs.isAutoStayAwakeEnabled = enabled
        refresh()
    }

    override fun setRevertOnUsbUnplug(enabled: Boolean) {
        prefs.isRevertOnUsbUnplugEnabled = enabled
        refresh()
    }

    override fun setRestoreAdb(enabled: Boolean) {
        prefs.isRestoreAdbEnabled = enabled
        refresh()
    }

    override fun setAutoRevertMinutes(minutes: Int) {
        prefs.autoRevertMinutes = minutes
        if (minutes > 0 && systemSettings.isDevOptionsEnabled) {
            val delayMs = minutes * 60_000L
            prefs.autoRevertDeadlineMillis = System.currentTimeMillis() + delayMs
            AutoRevertJobService.schedule(context, delayMs)
        } else {
            prefs.autoRevertDeadlineMillis = 0L
            AutoRevertJobService.cancel(context)
        }
        refresh()
    }

    override fun setShowTaps(enabled: Boolean): Boolean {
        val ok = systemSettings.writeShowTaps(enabled)
        syncAndRefresh()
        return ok
    }

    override fun setPointerLocation(enabled: Boolean): Boolean {
        val ok = systemSettings.writePointerLocation(enabled)
        syncAndRefresh()
        return ok
    }

    override fun setForceRtl(enabled: Boolean): Boolean {
        if (!systemSettings.hasSecureSettingsPermission()) return false
        val ok = systemSettings.writeForceRtl(enabled)
        syncAndRefresh()
        return ok
    }

    override fun setDontKeepActivities(enabled: Boolean): Boolean {
        if (!systemSettings.hasSecureSettingsPermission()) return false
        val ok = systemSettings.writeDontKeepActivities(enabled)
        syncAndRefresh()
        return ok
    }

    override fun setShowBackgroundAnrs(enabled: Boolean): Boolean {
        if (!systemSettings.hasSecureSettingsPermission()) return false
        val ok = systemSettings.writeShowBackgroundAnrs(enabled)
        syncAndRefresh()
        return ok
    }

    override fun setColorVisionMode(mode: RigColorVisionMode): Boolean {
        if (!systemSettings.hasSecureSettingsPermission()) return false
        val ok = systemSettings.writeColorVisionMode(mode)
        syncAndRefresh()
        return ok
    }

    override fun setHighContrastText(enabled: Boolean): Boolean {
        if (!systemSettings.hasSecureSettingsPermission()) return false
        val ok = systemSettings.writeHighContrastText(enabled)
        syncAndRefresh()
        return ok
    }

    override fun setBoldText(enabled: Boolean): Boolean {
        if (!systemSettings.hasSecureSettingsPermission()) return false
        val ok = systemSettings.writeBoldText(enabled)
        syncAndRefresh()
        return ok
    }

    override fun setFontScale(scale: Float): Boolean {
        val ok = systemSettings.writeFontScale(scale)
        syncAndRefresh()
        return ok
    }

    override fun setTargetScale(scale: Float) {
        prefs.targetScale = scale
        enforceAnimationScale()
        syncAndRefresh()
    }

    override fun cycleNextScale(): Float {
        val next = RigState.nextScaleInCycle(prefs.targetScale)
        setTargetScale(next)
        return next
    }

    override fun setAutoLockEnabled(enabled: Boolean) {
        prefs.isAutoLockEnabled = enabled
        if (enabled) {
            enforceAnimationScale()
            ScaleGuardJobService.schedule(context)
        } else {
            ScaleGuardJobService.cancel(context)
        }
        syncAndRefresh()
    }

    override fun setPerChannelScaleEnabled(enabled: Boolean) {
        prefs.isPerChannelScaleEnabled = enabled
        enforceAnimationScale()
        syncAndRefresh()
    }

    override fun setChannelTargetScales(windowScale: Float, transitionScale: Float, animatorScale: Float) {
        prefs.setChannelScales(windowScale, transitionScale, animatorScale)
        enforceAnimationScale()
        syncAndRefresh()
    }

    override fun enforceAnimationScale(): Boolean {
        val (winTarget, transTarget, animTarget) = RigState.resolveChannelTargets(
            perChannelEnabled = prefs.isPerChannelScaleEnabled,
            uniformTarget = prefs.targetScale,
            windowTarget = prefs.targetWindowScale,
            transitionTarget = prefs.targetTransitionScale,
            animatorTarget = prefs.targetAnimatorScale
        )
        return systemSettings.writeAnimationScales(winTarget, transTarget, animTarget)
    }

    override fun setDarkTheme(enabled: Boolean) {
        prefs.isDarkThemeEnabled = enabled
        val nextTheme = if (enabled) RigColorTheme.OBSIDIAN else RigColorTheme.COBALT
        prefs.colorTheme = nextTheme
        prefs.isDynamicColorEnabled = false
        RigNetworkGuardVpnService.refreshNotification(context)
        syncAndRefresh()
    }

    override fun setDynamicColor(enabled: Boolean) {
        prefs.isDynamicColorEnabled = enabled
        syncAndRefresh()
    }

    override fun setColorTheme(theme: RigColorTheme) {
        prefs.colorTheme = theme
        prefs.isDarkThemeEnabled = theme == RigColorTheme.OBSIDIAN ||
            theme == RigColorTheme.MIDNIGHT_BLUE ||
            theme == RigColorTheme.EMERALD ||
            theme == RigColorTheme.CYBER_CYAN
        prefs.isDynamicColorEnabled = false
        RigNetworkGuardVpnService.refreshNotification(context)
        syncAndRefresh()
    }

    override fun setAppIconTheme(theme: RigColorTheme) {
        prefs.appIconTheme = theme
        AppIconManager.applyThemeIcon(context, theme)
        refresh()
    }

    override fun setToastPosition(position: RigToastPosition) {
        prefs.toastPosition = position
        refresh()
    }

    override fun applySurfacePreset(preset: RigSurfacePreset) {
        prefs.surfaceEffects = RigSurfaceEffectsConfig.forPreset(preset)
        refresh()
    }

    override fun setSurfaceEffect(target: RigSurfaceTarget, effect: RigSurfaceEffect) {
        prefs.surfaceEffects = prefs.surfaceEffects.withTarget(target, effect)
        refresh()
    }

    override fun setTargetNetworkPackages(packages: Set<String>) {
        val sanitized = packages.filter { it.isNotBlank() && it != context.packageName }.toSet()
        prefs.targetNetworkPackages = sanitized
        if (sanitized.isNotEmpty()) {
            prefs.recordRecentNetworkPackages(sanitized)
        }
        val activeMode = RigNetworkGuardVpnService.currentMode
        if (activeMode.isActive) {
            if (sanitized.isEmpty()) {
                RigNetworkGuardVpnService.stop(context)
            } else {
                RigNetworkGuardVpnService.start(
                    context = context,
                    packages = sanitized,
                    mode = activeMode,
                    customThrottle = prefs.customNetworkThrottle
                )
            }
        }
        refresh()
    }

    override fun setSelectedNetworkProfile(mode: NetworkSimulationMode) {
        if (!mode.isActive) return
        prefs.selectedNetworkProfile = mode
        if (RigNetworkGuardVpnService.currentMode.isActive) {
            val targets = prefs.targetNetworkPackages
                .filter { it != context.packageName }
                .toSet()
            if (targets.isNotEmpty() && !needsVpnConsent()) {
                RigNetworkGuardVpnService.start(
                    context = context,
                    packages = targets,
                    mode = mode,
                    customThrottle = prefs.customNetworkThrottle
                )
            }
        }
        syncAndRefresh()
    }

    override fun setCustomNetworkThrottle(config: NetworkThrottleConfig) {
        val sanitized = config.sanitized()
        prefs.customNetworkThrottle = sanitized
        refresh()
    }

    override fun needsVpnConsent(): Boolean = VpnService.prepare(context) != null

    override fun startNetworkSimulation(mode: NetworkSimulationMode): Boolean {
        if (!mode.isActive) {
            stopOfflineNetworkSimulation()
            return true
        }
        prefs.selectedNetworkProfile = mode
        val targets = prefs.targetNetworkPackages
            .filter { it != context.packageName }
            .toSet()
        if (targets.isEmpty() || needsVpnConsent()) return false
        prefs.recordRecentNetworkPackages(targets)
        RigNetworkGuardVpnService.start(
            context = context,
            packages = targets,
            mode = mode,
            customThrottle = prefs.customNetworkThrottle
        )
        syncAndRefresh()
        return true
    }

    override fun startOfflineNetworkSimulation(): Boolean =
        startNetworkSimulation(NetworkSimulationMode.OFFLINE_BLACKHOLE)

    override fun stopOfflineNetworkSimulation() {
        RigNetworkGuardVpnService.stop(context)
        syncAndRefresh()
    }

    override fun onNetworkSimulationStateChanged(mode: NetworkSimulationMode, revoked: Boolean) {
        if (revoked) {
            _networkRevokedEvents.tryEmit(Unit)
        }
        syncAndRefresh()
    }

    override suspend fun getInstalledTargetApps(): List<TargetAppInfo> = installedApps.getLaunchableApps()

    override suspend fun attemptSelfGrant(): PermissionGrantResult {
        val result = permissionGranter.attemptSelfGrant()
        if (result.isGranted && prefs.isAutoLockEnabled) {
            enforceAnimationScale()
            ScaleGuardJobService.schedule(context)
        }
        syncAndRefresh()
        return result
    }

    private fun scheduleAutoRevertIfConfigured() {
        val revertMinutes = prefs.autoRevertMinutes
        if (revertMinutes > 0) {
            val delayMs = revertMinutes * 60_000L
            prefs.autoRevertDeadlineMillis = System.currentTimeMillis() + delayMs
            AutoRevertJobService.schedule(context, delayMs)
        }
    }

    private fun detectActiveProfile(devEnabled: Boolean, hasActiveQaFlags: Boolean): RigProfile {
        if (!devEnabled) return RigProfile.POCKET_SAFE
        return if (hasActiveQaFlags) RigProfile.QA_INSPECTOR else RigProfile.DESK_RIG
    }

    private fun readSnapshot(): RigState {
        val devEnabled = systemSettings.isDevOptionsEnabled
        val showTaps = systemSettings.isShowTapsEnabled
        val pointerLocation = systemSettings.isPointerLocationEnabled
        val forceRtl = systemSettings.isForceRtlEnabled
        val dontKeepActivities = systemSettings.isDontKeepActivitiesEnabled
        val showBackgroundAnrs = systemSettings.isShowBackgroundAnrsEnabled
        val colorVisionMode = systemSettings.colorVisionMode
        val highContrastText = systemSettings.isHighContrastTextEnabled
        val boldText = systemSettings.isBoldTextEnabled
        val targetScale = prefs.targetScale
        val fontScale = systemSettings.fontScale
        val networkMode = RigNetworkGuardVpnService.currentMode
        val hasActiveQaFlags = showTaps ||
            pointerLocation ||
            forceRtl ||
            dontKeepActivities ||
            showBackgroundAnrs ||
            colorVisionMode != RigColorVisionMode.OFF ||
            highContrastText ||
            boldText ||
            targetScale >= 1.9f ||
            abs(fontScale - 1.0f) > 0.05f ||
            networkMode.isActive

        return RigState(
            hasPermission = systemSettings.hasSecureSettingsPermission(),
            hasWriteSettingsPermission = systemSettings.hasWriteSettingsPermission(),
            hasNotificationPermission = hasPostNotificationsPermission(),
            isDarkTheme = prefs.isDarkThemeEnabled,
            isDynamicColor = prefs.isDynamicColorEnabled,
            colorTheme = prefs.colorTheme,
            appIconTheme = prefs.appIconTheme,
            toastPosition = prefs.toastPosition,
            surfaceEffects = prefs.surfaceEffects,
            activeProfile = detectActiveProfile(
                devEnabled = devEnabled,
                hasActiveQaFlags = hasActiveQaFlags
            ),
            isDevOptionsEnabled = devEnabled,
            isUsbDebuggingEnabled = systemSettings.isUsbDebuggingEnabled,
            isWirelessDebuggingEnabled = systemSettings.isWirelessDebuggingEnabled,
            isStayAwakeEnabled = systemSettings.isStayAwakeOnChargeEnabled,
            isAutoStayAwakeEnabled = prefs.isAutoStayAwakeEnabled,
            isRevertOnUsbUnplugEnabled = prefs.isRevertOnUsbUnplugEnabled,
            isShowTapsEnabled = showTaps,
            isPointerLocationEnabled = pointerLocation,
            isForceRtlEnabled = forceRtl,
            isDontKeepActivitiesEnabled = dontKeepActivities,
            isShowBackgroundAnrsEnabled = showBackgroundAnrs,
            colorVisionMode = colorVisionMode,
            isHighContrastTextEnabled = highContrastText,
            isBoldTextEnabled = boldText,
            fontScale = fontScale,
            localIpAddress = systemSettings.getLocalWifiIpAddress(),
            isAutoLockEnabled = prefs.isAutoLockEnabled,
            isRestoreAdbEnabled = prefs.isRestoreAdbEnabled,
            targetScale = targetScale,
            isPerChannelScaleEnabled = prefs.isPerChannelScaleEnabled,
            targetWindowScale = prefs.targetWindowScale,
            targetTransitionScale = prefs.targetTransitionScale,
            targetAnimatorScale = prefs.targetAnimatorScale,
            windowAnimationScale = systemSettings.windowAnimationScale,
            transitionAnimationScale = systemSettings.transitionAnimationScale,
            animatorDurationScale = systemSettings.animatorDurationScale,
            autoRevertMinutes = prefs.autoRevertMinutes,
            isShizukuInstalled = permissionGranter.isShizukuInstalled(),
            networkSimulationMode = networkMode,
            selectedNetworkProfile = prefs.selectedNetworkProfile,
            customNetworkThrottle = prefs.customNetworkThrottle,
            targetNetworkPackages = prefs.targetNetworkPackages,
            recentNetworkPackages = prefs.recentNetworkPackages
        )
    }

    private fun hasPostNotificationsPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun syncAndRefresh() {
        SurfaceSyncNotifier.notifyAll(context)
        refresh()
    }
}
