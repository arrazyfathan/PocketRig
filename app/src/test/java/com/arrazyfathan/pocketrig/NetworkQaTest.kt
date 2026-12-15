package com.arrazyfathan.pocketrig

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
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import com.arrazyfathan.pocketrig.domain.usecase.ObserveRigStateUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateNetworkQaUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateQaInspectorUseCase
import com.arrazyfathan.pocketrig.presentation.mvi.PocketRigEffect
import com.arrazyfathan.pocketrig.presentation.mvi.PocketRigIntent
import com.arrazyfathan.pocketrig.presentation.mvi.QaInspectorIntentHandler
import com.arrazyfathan.pocketrig.presentation.util.UiText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkQaTest {

    @Test
    fun `NetworkSimulationMode parses keys and exposes active state`() {
        assertEquals(NetworkSimulationMode.OFF, NetworkSimulationMode.fromKey("off"))
        assertEquals(NetworkSimulationMode.OFFLINE_BLACKHOLE, NetworkSimulationMode.fromKey("offline_blackhole"))
        assertEquals(NetworkSimulationMode.OFF, NetworkSimulationMode.fromKey("unknown"))
        assertEquals(NetworkSimulationMode.OFF, NetworkSimulationMode.fromKey(null))
        assertFalse(NetworkSimulationMode.OFF.isActive)
        assertTrue(NetworkSimulationMode.OFFLINE_BLACKHOLE.isActive)
    }

    @Test
    fun `RigState hasActiveQaControls reflects active offline simulator`() {
        assertFalse(RigState(networkSimulationMode = NetworkSimulationMode.OFF).hasActiveQaControls)
        assertTrue(RigState(networkSimulationMode = NetworkSimulationMode.OFFLINE_BLACKHOLE).hasActiveQaControls)
    }

    @Test
    fun `enabling offline simulator without target apps emits select-app toast`() {
        val repo = FakePocketRigRepository(initialState = RigState(targetNetworkPackages = emptySet()))
        val handler = createHandler(repo)
        val effects = mutableListOf<PocketRigEffect>()

        handler.handle(
            intent = PocketRigIntent.SetOfflineNetworkSimulation(enabled = true),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(0, repo.startOfflineCalls)
        val toast = effects.single() as PocketRigEffect.ShowToast
        assertEquals(R.string.toast_network_select_app_title, (toast.title as UiText.StringResource).resId)
    }

    @Test
    fun `enabling offline simulator requests VPN consent when not yet granted`() {
        val repo = FakePocketRigRepository(
            initialState = RigState(targetNetworkPackages = setOf("com.example.app")),
            vpnConsentNeeded = true
        )
        val handler = createHandler(repo)
        val effects = mutableListOf<PocketRigEffect>()

        handler.handle(
            intent = PocketRigIntent.SetOfflineNetworkSimulation(enabled = true),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(0, repo.startOfflineCalls)
        assertEquals(listOf(PocketRigEffect.RequestVpnConsent), effects)
    }

    @Test
    fun `VPN consent granted starts offline simulator and emits active toast`() {
        val repo = FakePocketRigRepository(
            initialState = RigState(targetNetworkPackages = setOf("com.example.app")),
            vpnConsentNeeded = false
        )
        val handler = createHandler(repo)
        val effects = mutableListOf<PocketRigEffect>()

        handler.handle(
            intent = PocketRigIntent.OnVpnConsentResult(granted = true),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(1, repo.startOfflineCalls)
        assertEquals(NetworkSimulationMode.OFFLINE_BLACKHOLE, repo.getCurrentState().networkSimulationMode)
        val toast = effects.single() as PocketRigEffect.ShowToast
        assertEquals(R.string.toast_network_offline_on_title, (toast.title as UiText.StringResource).resId)
    }

    @Test
    fun `VPN consent denied stops simulation and emits denied toast`() {
        val repo = FakePocketRigRepository(
            initialState = RigState(targetNetworkPackages = setOf("com.example.app"))
        )
        val handler = createHandler(repo)
        val effects = mutableListOf<PocketRigEffect>()

        handler.handle(
            intent = PocketRigIntent.OnVpnConsentResult(granted = false),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(1, repo.stopOfflineCalls)
        val toast = effects.single() as PocketRigEffect.ShowToast
        assertEquals(R.string.toast_network_vpn_denied_title, (toast.title as UiText.StringResource).resId)
    }

    @Test
    fun `toggling and clearing target packages updates repository state`() {
        val repo = FakePocketRigRepository()
        val handler = createHandler(repo)

        handler.handle(
            intent = PocketRigIntent.ToggleTargetNetworkPackage("com.example.alpha"),
            withSecurePermission = { it() },
            sendEffect = {}
        )
        assertEquals(setOf("com.example.alpha"), repo.getCurrentState().targetNetworkPackages)

        handler.handle(
            intent = PocketRigIntent.ToggleTargetNetworkPackage("com.example.beta"),
            withSecurePermission = { it() },
            sendEffect = {}
        )
        assertEquals(setOf("com.example.alpha", "com.example.beta"), repo.getCurrentState().targetNetworkPackages)

        handler.handle(
            intent = PocketRigIntent.ToggleTargetNetworkPackage("com.example.alpha"),
            withSecurePermission = { it() },
            sendEffect = {}
        )
        assertEquals(setOf("com.example.beta"), repo.getCurrentState().targetNetworkPackages)

        handler.handle(
            intent = PocketRigIntent.ClearTargetNetworkPackages,
            withSecurePermission = { it() },
            sendEffect = {}
        )
        assertTrue(repo.getCurrentState().targetNetworkPackages.isEmpty())
    }

    @Test
    fun `ResetQaOverlays stops offline simulator even without ADB or WriteSettings permissions`() {
        val repo = FakePocketRigRepository(
            initialState = RigState(
                hasPermission = false,
                hasWriteSettingsPermission = false,
                networkSimulationMode = NetworkSimulationMode.OFFLINE_BLACKHOLE,
                targetNetworkPackages = setOf("com.example.app")
            )
        )
        val handler = createHandler(repo)
        val effects = mutableListOf<PocketRigEffect>()

        handler.handle(
            intent = PocketRigIntent.ResetQaOverlays,
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(1, repo.stopOfflineCalls)
        assertEquals(NetworkSimulationMode.OFF, repo.getCurrentState().networkSimulationMode)
        val toast = effects.single() as PocketRigEffect.ShowToast
        assertEquals(R.string.toast_qa_reset_title, (toast.title as UiText.StringResource).resId)
    }

    @Test
    fun `enabling offline simulator prompts for notification permission first then continues even if denied`() {
        val repo = FakePocketRigRepository(
            initialState = RigState(
                hasNotificationPermission = false,
                targetNetworkPackages = setOf("com.example.app")
            ),
            vpnConsentNeeded = false
        )
        val handler = createHandler(repo)
        val effects = mutableListOf<PocketRigEffect>()

        handler.handle(
            intent = PocketRigIntent.SetOfflineNetworkSimulation(enabled = true),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(
            listOf(PocketRigEffect.RequestNotificationPermission(continueOfflineStart = true)),
            effects
        )
        assertEquals(0, repo.startOfflineCalls)

        effects.clear()
        handler.handle(
            intent = PocketRigIntent.OnNotificationPermissionResult(granted = false, continueOfflineStart = true),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(1, repo.startOfflineCalls)
        assertEquals(NetworkSimulationMode.OFFLINE_BLACKHOLE, repo.getCurrentState().networkSimulationMode)

        effects.clear()
        handler.handle(
            intent = PocketRigIntent.RequestNotificationPermission,
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(listOf(PocketRigEffect.LaunchNotificationSettings), effects)
    }

    @Test
    fun `selecting profile while stopped remembers profile without starting VPN`() {
        val repo = FakePocketRigRepository(
            initialState = RigState(
                targetNetworkPackages = setOf("com.example.app"),
                hasNotificationPermission = true
            )
        )
        val handler = createHandler(repo)
        val effects = mutableListOf<PocketRigEffect>()

        handler.handle(
            intent = PocketRigIntent.SelectNetworkProfile(NetworkSimulationMode.FLAKY_MOBILE),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(NetworkSimulationMode.FLAKY_MOBILE, repo.getCurrentState().selectedNetworkProfile)
        assertEquals(NetworkSimulationMode.OFF, repo.getCurrentState().networkSimulationMode)
        assertTrue(effects.isEmpty())

        // Flipping master switch ON starts the remembered Flaky Mobile profile
        handler.handle(
            intent = PocketRigIntent.SetNetworkSimulationEnabled(enabled = true),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(NetworkSimulationMode.FLAKY_MOBILE, repo.getCurrentState().networkSimulationMode)
        val toast = effects.single() as PocketRigEffect.ShowToast
        assertEquals(R.string.toast_network_throttle_on_title, (toast.title as UiText.StringResource).resId)
    }

    @Test
    fun `selecting Slow 3G with VPN consent pending starts Slow 3G once granted`() {
        val repo = FakePocketRigRepository(
            initialState = RigState(
                targetNetworkPackages = setOf("com.example.app"),
                hasNotificationPermission = true
            ),
            vpnConsentNeeded = true
        )
        val handler = createHandler(repo)
        val effects = mutableListOf<PocketRigEffect>()

        handler.handle(
            intent = PocketRigIntent.SelectNetworkSimulationMode(NetworkSimulationMode.SLOW_3G),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )
        assertEquals(listOf(PocketRigEffect.RequestVpnConsent), effects)

        repo.vpnConsentNeeded = false
        effects.clear()
        handler.handle(
            intent = PocketRigIntent.OnVpnConsentResult(granted = true),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(NetworkSimulationMode.SLOW_3G, repo.getCurrentState().networkSimulationMode)
        val toast = effects.single() as PocketRigEffect.ShowToast
        assertEquals(R.string.toast_network_throttle_on_title, (toast.title as UiText.StringResource).resId)
    }

    @Test
    fun `saving custom throttle profile clamps values and activates Custom mode`() {
        val repo = FakePocketRigRepository(
            initialState = RigState(
                targetNetworkPackages = setOf("com.example.app"),
                hasNotificationPermission = true
            )
        )
        val handler = createHandler(repo)
        val effects = mutableListOf<PocketRigEffect>()

        handler.handle(
            intent = PocketRigIntent.SaveCustomNetworkThrottle(
                config = NetworkThrottleConfig(
                    downloadKbps = 1,
                    uploadKbps = 999_999,
                    latencyMs = -50,
                    jitterMs = 10_000,
                    packetLossPercent = 200
                ),
                activate = true
            ),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        val saved = repo.getCurrentState().customNetworkThrottle
        assertEquals(NetworkThrottleConfig.MIN_SPEED_KBPS, saved.downloadKbps)
        assertEquals(NetworkThrottleConfig.MAX_UPLOAD_KBPS, saved.uploadKbps)
        assertEquals(NetworkThrottleConfig.MIN_LATENCY_MS, saved.latencyMs)
        assertEquals(NetworkThrottleConfig.MAX_JITTER_MS, saved.jitterMs)
        assertEquals(NetworkThrottleConfig.MAX_PACKET_LOSS_PERCENT, saved.packetLossPercent)
        assertEquals(NetworkSimulationMode.CUSTOM, repo.getCurrentState().networkSimulationMode)
    }

    @Test
    fun `StartNetworkSimulationFromTile skips notification prompt and requests VPN consent`() {
        val repo = FakePocketRigRepository(
            initialState = RigState(
                hasNotificationPermission = false,
                selectedNetworkProfile = NetworkSimulationMode.SLOW_3G,
                targetNetworkPackages = setOf("com.example.app")
            ),
            vpnConsentNeeded = true
        )
        val handler = createHandler(repo)
        val effects = mutableListOf<PocketRigEffect>()

        handler.handle(
            intent = PocketRigIntent.StartNetworkSimulationFromTile(),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(listOf(PocketRigEffect.RequestVpnConsent), effects)

        repo.vpnConsentNeeded = false
        effects.clear()
        handler.handle(
            intent = PocketRigIntent.OnVpnConsentResult(granted = true),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(NetworkSimulationMode.SLOW_3G, repo.getCurrentState().networkSimulationMode)
        val toast = effects.single() as PocketRigEffect.ShowToast
        assertEquals(R.string.toast_network_throttle_on_title, (toast.title as UiText.StringResource).resId)
    }

    @Test
    fun `StartNetworkSimulationFromTile starts armed profile immediately when VPN consent is already granted`() {
        val repo = FakePocketRigRepository(
            initialState = RigState(
                hasNotificationPermission = false,
                selectedNetworkProfile = NetworkSimulationMode.EDGE_2G,
                targetNetworkPackages = setOf("com.example.app")
            ),
            vpnConsentNeeded = false
        )
        val handler = createHandler(repo)
        val effects = mutableListOf<PocketRigEffect>()

        handler.handle(
            intent = PocketRigIntent.StartNetworkSimulationFromTile(),
            withSecurePermission = { it() },
            sendEffect = { effects.add(it) }
        )

        assertEquals(NetworkSimulationMode.EDGE_2G, repo.getCurrentState().networkSimulationMode)
        val toast = effects.single() as PocketRigEffect.ShowToast
        assertEquals(R.string.toast_network_throttle_on_title, (toast.title as UiText.StringResource).resId)
    }

    private fun createHandler(repo: FakePocketRigRepository): QaInspectorIntentHandler = QaInspectorIntentHandler(
        observeRigState = ObserveRigStateUseCase(repo),
        updateQaInspector = UpdateQaInspectorUseCase(repo),
        updateNetworkQa = UpdateNetworkQaUseCase(repo)
    )

    private class FakePocketRigRepository(initialState: RigState = RigState(), var vpnConsentNeeded: Boolean = false) :
        PocketRigRepository {
        private val state = MutableStateFlow(initialState)
        private val revoked = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

        var startOfflineCalls = 0
        var stopOfflineCalls = 0

        override val stateFlow: Flow<RigState> = state
        override val networkRevokedEvents: Flow<Unit> = revoked

        override fun getCurrentState(): RigState = state.value
        override fun refresh() = Unit
        override fun applyProfile(profile: RigProfile): Boolean = true
        override fun setDevMode(enabled: Boolean): Boolean = true
        override fun setUsbDebugging(enabled: Boolean): Boolean = true
        override fun setWirelessDebugging(enabled: Boolean): Boolean = true
        override fun setStayAwakeOnCharge(enabled: Boolean): Boolean = true
        override fun setAutoStayAwake(enabled: Boolean) = Unit
        override fun setRevertOnUsbUnplug(enabled: Boolean) = Unit
        override fun setRestoreAdb(enabled: Boolean) = Unit
        override fun setAutoRevertMinutes(minutes: Int) = Unit
        override fun setShowTaps(enabled: Boolean): Boolean = true
        override fun setPointerLocation(enabled: Boolean): Boolean = true
        override fun setForceRtl(enabled: Boolean): Boolean = true
        override fun setDontKeepActivities(enabled: Boolean): Boolean = true
        override fun setShowBackgroundAnrs(enabled: Boolean): Boolean = true
        override fun setColorVisionMode(mode: RigColorVisionMode): Boolean = true
        override fun setHighContrastText(enabled: Boolean): Boolean = true
        override fun setBoldText(enabled: Boolean): Boolean = true
        override fun setFontScale(scale: Float): Boolean = true
        override fun setTargetScale(scale: Float) = Unit
        override fun cycleNextScale(): Float = 0.5f
        override fun setAutoLockEnabled(enabled: Boolean) = Unit
        override fun setPerChannelScaleEnabled(enabled: Boolean) = Unit
        override fun setChannelTargetScales(windowScale: Float, transitionScale: Float, animatorScale: Float) = Unit
        override fun enforceAnimationScale(): Boolean = true
        override fun setDarkTheme(enabled: Boolean) = Unit
        override fun setDynamicColor(enabled: Boolean) = Unit
        override fun setColorTheme(theme: RigColorTheme) = Unit
        override fun setAppIconTheme(theme: RigColorTheme) = Unit
        override fun setToastPosition(position: RigToastPosition) = Unit
        override fun applySurfacePreset(preset: RigSurfacePreset) = Unit
        override fun setSurfaceEffect(target: RigSurfaceTarget, effect: RigSurfaceEffect) = Unit

        override fun setTargetNetworkPackages(packages: Set<String>) {
            state.value = state.value.copy(targetNetworkPackages = packages)
        }

        override fun setSelectedNetworkProfile(mode: NetworkSimulationMode) {
            if (!mode.isActive) return
            val updatedMode = if (state.value.networkSimulationMode.isActive) mode else NetworkSimulationMode.OFF
            state.value = state.value.copy(
                selectedNetworkProfile = mode,
                networkSimulationMode = updatedMode
            )
        }

        override fun setCustomNetworkThrottle(config: NetworkThrottleConfig) {
            state.value = state.value.copy(customNetworkThrottle = config.sanitized())
        }

        override fun needsVpnConsent(): Boolean = vpnConsentNeeded

        override fun startNetworkSimulation(mode: NetworkSimulationMode): Boolean {
            if (!mode.isActive) {
                stopOfflineNetworkSimulation()
                return true
            }
            if (vpnConsentNeeded || state.value.targetNetworkPackages.isEmpty()) return false
            startOfflineCalls++
            state.value = state.value.copy(networkSimulationMode = mode)
            return true
        }

        override fun startOfflineNetworkSimulation(): Boolean =
            startNetworkSimulation(NetworkSimulationMode.OFFLINE_BLACKHOLE)

        override fun stopOfflineNetworkSimulation() {
            stopOfflineCalls++
            state.value = state.value.copy(networkSimulationMode = NetworkSimulationMode.OFF)
        }

        override fun onNetworkSimulationStateChanged(mode: NetworkSimulationMode, revoked: Boolean) {
            state.value = state.value.copy(networkSimulationMode = mode)
            if (revoked) this.revoked.tryEmit(Unit)
        }

        override suspend fun getInstalledTargetApps(): List<TargetAppInfo> = emptyList()

        override suspend fun attemptSelfGrant(): PermissionGrantResult = PermissionGrantResult.ALREADY_GRANTED
    }
}
