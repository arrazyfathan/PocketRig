package com.arrazyfathan.pocketrig.domain.repository

import com.arrazyfathan.pocketrig.domain.model.NetworkSimulationMode
import com.arrazyfathan.pocketrig.domain.model.NetworkThrottleConfig
import com.arrazyfathan.pocketrig.domain.model.PermissionGrantResult
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigColorVisionMode
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffect
import com.arrazyfathan.pocketrig.domain.model.RigSurfacePreset
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceTarget
import com.arrazyfathan.pocketrig.domain.model.RigToastPosition
import com.arrazyfathan.pocketrig.domain.model.TargetAppInfo
import kotlinx.coroutines.flow.Flow

interface PocketRigRepository {
    val stateFlow: Flow<RigState>
    val networkRevokedEvents: Flow<Unit>

    fun getCurrentState(): RigState
    fun refresh()

    fun applyProfile(profile: RigProfile): Boolean
    fun setDevMode(enabled: Boolean): Boolean
    fun setUsbDebugging(enabled: Boolean): Boolean
    fun setWirelessDebugging(enabled: Boolean): Boolean
    fun setStayAwakeOnCharge(enabled: Boolean): Boolean
    fun setAutoStayAwake(enabled: Boolean)
    fun setRevertOnUsbUnplug(enabled: Boolean)
    fun setRestoreAdb(enabled: Boolean)
    fun setAutoRevertMinutes(minutes: Int)

    fun setShowTaps(enabled: Boolean): Boolean
    fun setPointerLocation(enabled: Boolean): Boolean
    fun setForceRtl(enabled: Boolean): Boolean
    fun setDontKeepActivities(enabled: Boolean): Boolean
    fun setShowBackgroundAnrs(enabled: Boolean): Boolean
    fun setColorVisionMode(mode: RigColorVisionMode): Boolean
    fun setHighContrastText(enabled: Boolean): Boolean
    fun setBoldText(enabled: Boolean): Boolean
    fun setFontScale(scale: Float): Boolean

    fun setTargetScale(scale: Float)
    fun cycleNextScale(): Float
    fun setAutoLockEnabled(enabled: Boolean)
    fun setPerChannelScaleEnabled(enabled: Boolean)
    fun setChannelTargetScales(windowScale: Float, transitionScale: Float, animatorScale: Float)
    fun enforceAnimationScale(): Boolean

    fun setDarkTheme(enabled: Boolean)
    fun setDynamicColor(enabled: Boolean)
    fun setColorTheme(theme: RigColorTheme)
    fun setAppIconTheme(theme: RigColorTheme)
    fun setToastPosition(position: RigToastPosition)
    fun applySurfacePreset(preset: RigSurfacePreset)
    fun setSurfaceEffect(target: RigSurfaceTarget, effect: RigSurfaceEffect)

    fun setTargetNetworkPackages(packages: Set<String>)
    fun setSelectedNetworkProfile(mode: NetworkSimulationMode)
    fun setCustomNetworkThrottle(config: NetworkThrottleConfig)
    fun needsVpnConsent(): Boolean
    fun startNetworkSimulation(mode: NetworkSimulationMode): Boolean
    fun startOfflineNetworkSimulation(): Boolean
    fun stopOfflineNetworkSimulation()
    fun onNetworkSimulationStateChanged(mode: NetworkSimulationMode, revoked: Boolean = false)
    suspend fun getInstalledTargetApps(): List<TargetAppInfo>

    suspend fun attemptSelfGrant(): PermissionGrantResult
}
