package com.arrazyfathan.pocketrig

import com.arrazyfathan.pocketrig.domain.model.NetworkSimulationMode
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.widget.NetworkWidgetClickAction
import com.arrazyfathan.pocketrig.widget.NetworkWidgetCondition
import com.arrazyfathan.pocketrig.widget.NetworkWidgetLayoutTier
import com.arrazyfathan.pocketrig.widget.computeTargetOverflowCount
import com.arrazyfathan.pocketrig.widget.resolveNetworkWidgetLayoutTier
import com.arrazyfathan.pocketrig.widget.resolveNetworkWidgetProfileClickAction
import com.arrazyfathan.pocketrig.widget.resolveNetworkWidgetSnapshot
import com.arrazyfathan.pocketrig.widget.resolveNetworkWidgetToggleAction
import com.arrazyfathan.pocketrig.widget.resolveSafeWidgetIconSizePx
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkSimulationWidgetTest {

    @Test
    fun `widget snapshot resolves RUNNING, IDLE_READY, NO_TARGETS, and NEEDS_VPN_CONSENT without ADB`() {
        val running = resolveNetworkWidgetSnapshot(
            state = RigState(
                hasPermission = false,
                networkSimulationMode = NetworkSimulationMode.SLOW_3G,
                selectedNetworkProfile = NetworkSimulationMode.OFFLINE_BLACKHOLE,
                targetNetworkPackages = setOf("com.example.a", "com.example.b")
            ),
            needsVpnConsent = false
        )
        assertEquals(NetworkWidgetCondition.RUNNING, running.condition)
        assertTrue(running.isRunning)
        assertEquals(NetworkSimulationMode.SLOW_3G, running.activeMode)
        assertEquals(NetworkSimulationMode.SLOW_3G, running.armedProfile)
        assertEquals(2, running.targetCount)

        val idleReady = resolveNetworkWidgetSnapshot(
            state = RigState(
                hasPermission = false,
                networkSimulationMode = NetworkSimulationMode.OFF,
                selectedNetworkProfile = NetworkSimulationMode.FLAKY_MOBILE,
                targetNetworkPackages = setOf("com.example.a")
            ),
            needsVpnConsent = false
        )
        assertEquals(NetworkWidgetCondition.IDLE_READY, idleReady.condition)
        assertFalse(idleReady.isRunning)
        assertEquals(NetworkSimulationMode.FLAKY_MOBILE, idleReady.armedProfile)

        val noTargets = resolveNetworkWidgetSnapshot(
            state = RigState(
                hasPermission = false,
                networkSimulationMode = NetworkSimulationMode.OFF,
                selectedNetworkProfile = NetworkSimulationMode.OFF,
                targetNetworkPackages = emptySet()
            ),
            needsVpnConsent = true
        )
        assertEquals(NetworkWidgetCondition.NO_TARGETS, noTargets.condition)
        assertEquals(NetworkSimulationMode.OFFLINE_BLACKHOLE, noTargets.armedProfile)

        val needsConsent = resolveNetworkWidgetSnapshot(
            state = RigState(
                hasPermission = false,
                networkSimulationMode = NetworkSimulationMode.OFF,
                selectedNetworkProfile = NetworkSimulationMode.CUSTOM,
                targetNetworkPackages = setOf("com.example.a")
            ),
            needsVpnConsent = true
        )
        assertEquals(NetworkWidgetCondition.NEEDS_VPN_CONSENT, needsConsent.condition)
        assertEquals(NetworkSimulationMode.CUSTOM, needsConsent.armedProfile)
    }

    @Test
    fun `profile pill click starts from OFF, hot-swaps when running another mode, and stops active mode`() {
        val idleState = RigState(
            hasPermission = false,
            networkSimulationMode = NetworkSimulationMode.OFF,
            selectedNetworkProfile = NetworkSimulationMode.OFFLINE_BLACKHOLE,
            targetNetworkPackages = setOf("com.example.app")
        )
        assertEquals(
            NetworkWidgetClickAction.StartOrSwapSimulation(NetworkSimulationMode.EDGE_2G),
            resolveNetworkWidgetProfileClickAction(idleState, NetworkSimulationMode.EDGE_2G, needsVpnConsent = false)
        )

        val running2g = idleState.copy(networkSimulationMode = NetworkSimulationMode.EDGE_2G)
        assertEquals(
            NetworkWidgetClickAction.StartOrSwapSimulation(NetworkSimulationMode.FLAKY_MOBILE),
            resolveNetworkWidgetProfileClickAction(
                running2g,
                NetworkSimulationMode.FLAKY_MOBILE,
                needsVpnConsent = false
            )
        )
        assertEquals(
            NetworkWidgetClickAction.StopSimulation,
            resolveNetworkWidgetProfileClickAction(running2g, NetworkSimulationMode.EDGE_2G, needsVpnConsent = false)
        )
    }

    @Test
    fun `profile pill and toggle actions pre-arm tapped profile when targets or VPN consent are missing`() {
        val emptyTargets = RigState(
            hasPermission = false,
            networkSimulationMode = NetworkSimulationMode.OFF,
            selectedNetworkProfile = NetworkSimulationMode.OFFLINE_BLACKHOLE,
            targetNetworkPackages = emptySet()
        )
        assertEquals(
            NetworkWidgetClickAction.OpenTargetAppPicker(
                preselectedMode = NetworkSimulationMode.SLOW_3G,
                autoStart = true
            ),
            resolveNetworkWidgetProfileClickAction(
                emptyTargets,
                NetworkSimulationMode.SLOW_3G,
                needsVpnConsent = true
            )
        )
        assertEquals(
            NetworkWidgetClickAction.OpenTargetAppPicker(
                preselectedMode = NetworkSimulationMode.OFFLINE_BLACKHOLE,
                autoStart = true
            ),
            resolveNetworkWidgetToggleAction(emptyTargets, needsVpnConsent = true)
        )

        val needsConsent = emptyTargets.copy(
            selectedNetworkProfile = NetworkSimulationMode.CUSTOM,
            targetNetworkPackages = setOf("com.example.app")
        )
        assertEquals(
            NetworkWidgetClickAction.RequestVpnConsentInApp(NetworkSimulationMode.FLAKY_MOBILE),
            resolveNetworkWidgetProfileClickAction(
                needsConsent,
                NetworkSimulationMode.FLAKY_MOBILE,
                needsVpnConsent = true
            )
        )
        assertEquals(
            NetworkWidgetClickAction.RequestVpnConsentInApp(NetworkSimulationMode.CUSTOM),
            resolveNetworkWidgetToggleAction(needsConsent, needsVpnConsent = true)
        )
    }

    @Test
    fun `toggle action stops when running and starts armed profile when idle ready`() {
        val running = RigState(
            networkSimulationMode = NetworkSimulationMode.CUSTOM,
            targetNetworkPackages = setOf("com.example.app")
        )
        assertEquals(
            NetworkWidgetClickAction.StopSimulation,
            resolveNetworkWidgetToggleAction(running, needsVpnConsent = false)
        )

        val ready = RigState(
            networkSimulationMode = NetworkSimulationMode.OFF,
            selectedNetworkProfile = NetworkSimulationMode.SLOW_3G,
            targetNetworkPackages = setOf("com.example.app")
        )
        assertEquals(
            NetworkWidgetClickAction.StartOrSwapSimulation(NetworkSimulationMode.SLOW_3G),
            resolveNetworkWidgetToggleAction(ready, needsVpnConsent = false)
        )
    }

    @Test
    fun `responsive layout tier adapts cleanly across 2x2, 4x2 compact grid, and 4x3 full grid sizes`() {
        assertEquals(NetworkWidgetLayoutTier.COMPACT, resolveNetworkWidgetLayoutTier(widthDp = 120f, heightDp = 120f))
        assertEquals(NetworkWidgetLayoutTier.COMPACT, resolveNetworkWidgetLayoutTier(widthDp = 280f, heightDp = 92f))
        assertEquals(
            NetworkWidgetLayoutTier.GRID_COMPACT,
            resolveNetworkWidgetLayoutTier(widthDp = 260f, heightDp = 132f)
        )
        assertEquals(
            NetworkWidgetLayoutTier.GRID_COMPACT,
            resolveNetworkWidgetLayoutTier(widthDp = 190f, heightDp = 200f)
        )
        assertEquals(
            NetworkWidgetLayoutTier.GRID_FULL,
            resolveNetworkWidgetLayoutTier(widthDp = 260f, heightDp = 190f)
        )
    }

    @Test
    fun `target app overflow math and bitmap size cap stay bounded`() {
        assertEquals(0, computeTargetOverflowCount(totalCount = 0, visibleIconSlots = 4))
        assertEquals(0, computeTargetOverflowCount(totalCount = 4, visibleIconSlots = 4))
        assertEquals(2, computeTargetOverflowCount(totalCount = 6, visibleIconSlots = 4))
        assertEquals(2, computeTargetOverflowCount(totalCount = 5, visibleIconSlots = 3))

        assertEquals(48, resolveSafeWidgetIconSizePx(memoryCapBytes = 6L * 1080 * 2400, maxIcons = 4))
        assertEquals(24, resolveSafeWidgetIconSizePx(memoryCapBytes = 1024L, maxIcons = 4))
    }

    @Test
    fun `MainActivity intent resolver parses widget preselected mode and autoStart flag`() {
        assertEquals(
            MainActivityIntentAction.OpenNetworkTargetPicker(
                preselectedMode = NetworkSimulationMode.SLOW_3G,
                autoStart = false
            ),
            resolveMainActivityIntentAction(
                action = MainActivity.ACTION_OPEN_NETWORK_TARGET_PICKER,
                qsTileComponentClassName = null,
                hasSecurePermission = false,
                requestedNetworkModeKey = NetworkSimulationMode.SLOW_3G.key,
                autoStartAfterPick = false
            )
        )

        assertEquals(
            MainActivityIntentAction.StartNetworkSimulationFromTile(
                preselectedMode = NetworkSimulationMode.FLAKY_MOBILE
            ),
            resolveMainActivityIntentAction(
                action = MainActivity.ACTION_START_NETWORK_SIMULATION_FROM_TILE,
                qsTileComponentClassName = null,
                hasSecurePermission = false,
                requestedNetworkModeKey = NetworkSimulationMode.FLAKY_MOBILE.key
            )
        )

        assertEquals(
            MainActivityIntentAction.StartNetworkSimulationFromTile(preselectedMode = null),
            resolveMainActivityIntentAction(
                action = MainActivity.ACTION_START_NETWORK_SIMULATION_FROM_TILE,
                qsTileComponentClassName = null,
                hasSecurePermission = false,
                requestedNetworkModeKey = NetworkSimulationMode.OFF.key
            )
        )
    }
}
