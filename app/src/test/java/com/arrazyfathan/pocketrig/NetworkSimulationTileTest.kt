package com.arrazyfathan.pocketrig

import android.os.Build
import android.service.quicksettings.TileService
import com.arrazyfathan.pocketrig.domain.model.NetworkSimulationMode
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigSectionTab
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.service.DevModeTileService
import com.arrazyfathan.pocketrig.service.NetworkSimulationTileService
import com.arrazyfathan.pocketrig.service.NetworkTileClickAction
import com.arrazyfathan.pocketrig.service.NetworkTileCondition
import com.arrazyfathan.pocketrig.service.resolveNetworkTileClickAction
import com.arrazyfathan.pocketrig.service.resolveNetworkTileDisplay
import com.arrazyfathan.pocketrig.service.resolveNetworkTileSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkSimulationTileTest {

    @Test
    fun `active simulation resolves RUNNING state across all profiles and adapts API 26-28 label`() {
        val modes = listOf(
            NetworkSimulationMode.OFFLINE_BLACKHOLE to R.string.network_mode_offline,
            NetworkSimulationMode.EDGE_2G to R.string.network_mode_edge_2g,
            NetworkSimulationMode.SLOW_3G to R.string.network_mode_slow_3g,
            NetworkSimulationMode.FLAKY_MOBILE to R.string.network_mode_flaky,
            NetworkSimulationMode.CUSTOM to R.string.network_mode_custom
        )

        modes.forEach { (mode, expectedProfileLabelRes) ->
            val snapshot = resolveNetworkTileSnapshot(
                state = RigState(
                    hasPermission = false,
                    networkSimulationMode = mode,
                    selectedNetworkProfile = NetworkSimulationMode.OFFLINE_BLACKHOLE,
                    targetNetworkPackages = setOf("com.example.one", "com.example.two")
                ),
                needsVpnConsent = false
            )
            assertEquals(NetworkTileCondition.RUNNING, snapshot.condition)
            assertTrue(snapshot.isActive)
            assertEquals(mode, snapshot.displayProfile)
            assertEquals(2, snapshot.targetCount)

            val api29Display = resolveNetworkTileDisplay(snapshot, Build.VERSION_CODES.Q)
            assertTrue(api29Display.useBaseLabel)
            assertEquals(expectedProfileLabelRes, api29Display.profileLabelRes)
            assertEquals(R.string.qs_tile_network_sub_running, api29Display.subtitleRes)
            assertEquals(R.string.qs_tile_network_state_running, api29Display.stateDescriptionRes)
            assertEquals(R.string.qs_tile_network_cd_running, api29Display.contentDescriptionRes)

            val api28Display = resolveNetworkTileDisplay(snapshot, Build.VERSION_CODES.P)
            assertFalse(api28Display.useBaseLabel)
            assertEquals(expectedProfileLabelRes, api28Display.profileLabelRes)
        }
    }

    @Test
    fun `idle ready state works without ADB permission and defaults OFF selected profile to OFFLINE_BLACKHOLE`() {
        val snapshot = resolveNetworkTileSnapshot(
            state = RigState(
                hasPermission = false,
                networkSimulationMode = NetworkSimulationMode.OFF,
                selectedNetworkProfile = NetworkSimulationMode.OFF,
                targetNetworkPackages = setOf("com.example.app")
            ),
            needsVpnConsent = false
        )

        assertEquals(NetworkTileCondition.IDLE_READY, snapshot.condition)
        assertFalse(snapshot.isActive)
        assertEquals(NetworkSimulationMode.OFFLINE_BLACKHOLE, snapshot.displayProfile)
        assertEquals(1, snapshot.targetCount)

        val api28Display = resolveNetworkTileDisplay(snapshot, Build.VERSION_CODES.P)
        assertTrue(api28Display.useBaseLabel)
        assertEquals(R.string.network_mode_offline, api28Display.profileLabelRes)
        assertEquals(R.string.qs_tile_network_sub_idle_ready, api28Display.subtitleRes)
        assertEquals(R.string.qs_tile_network_state_idle_ready, api28Display.stateDescriptionRes)
        assertEquals(R.string.qs_tile_network_cd_idle_ready, api28Display.contentDescriptionRes)
    }

    @Test
    fun `zero target apps takes priority over missing VPN consent`() {
        val snapshot = resolveNetworkTileSnapshot(
            state = RigState(
                hasPermission = false,
                networkSimulationMode = NetworkSimulationMode.OFF,
                selectedNetworkProfile = NetworkSimulationMode.SLOW_3G,
                targetNetworkPackages = emptySet()
            ),
            needsVpnConsent = true
        )

        assertEquals(NetworkTileCondition.NO_TARGETS, snapshot.condition)
        assertFalse(snapshot.isActive)
        val display = resolveNetworkTileDisplay(snapshot, Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
        assertEquals(R.string.qs_tile_network_sub_pick_apps, display.subtitleRes)
        assertEquals(R.string.qs_tile_network_state_pick_apps, display.stateDescriptionRes)
        assertEquals(R.string.qs_tile_network_cd_pick_apps, display.contentDescriptionRes)
    }

    @Test
    fun `missing VPN consent with target apps resolves NEEDS_VPN_CONSENT`() {
        val snapshot = resolveNetworkTileSnapshot(
            state = RigState(
                hasPermission = false,
                networkSimulationMode = NetworkSimulationMode.OFF,
                selectedNetworkProfile = NetworkSimulationMode.EDGE_2G,
                targetNetworkPackages = setOf("com.example.app")
            ),
            needsVpnConsent = true
        )

        assertEquals(NetworkTileCondition.NEEDS_VPN_CONSENT, snapshot.condition)
        assertFalse(snapshot.isActive)
        val display = resolveNetworkTileDisplay(snapshot, Build.VERSION_CODES.Q)
        assertEquals(R.string.qs_tile_network_sub_allow_vpn, display.subtitleRes)
        assertEquals(R.string.qs_tile_network_state_allow_vpn, display.stateDescriptionRes)
        assertEquals(R.string.qs_tile_network_cd_allow_vpn, display.contentDescriptionRes)
    }

    @Test
    fun `click action resolves stop, picker, VPN consent, and armed start accurately`() {
        assertEquals(
            NetworkTileClickAction.StopSimulation,
            resolveNetworkTileClickAction(
                state = RigState(networkSimulationMode = NetworkSimulationMode.FLAKY_MOBILE),
                needsVpnConsent = false
            )
        )

        assertEquals(
            NetworkTileClickAction.OpenTargetAppPicker,
            resolveNetworkTileClickAction(
                state = RigState(
                    networkSimulationMode = NetworkSimulationMode.OFF,
                    targetNetworkPackages = emptySet()
                ),
                needsVpnConsent = true
            )
        )

        assertEquals(
            NetworkTileClickAction.RequestVpnConsentInApp,
            resolveNetworkTileClickAction(
                state = RigState(
                    networkSimulationMode = NetworkSimulationMode.OFF,
                    selectedNetworkProfile = NetworkSimulationMode.SLOW_3G,
                    targetNetworkPackages = setOf("com.example.app")
                ),
                needsVpnConsent = true
            )
        )

        assertEquals(
            NetworkTileClickAction.StartSimulation(NetworkSimulationMode.CUSTOM),
            resolveNetworkTileClickAction(
                state = RigState(
                    hasPermission = false,
                    networkSimulationMode = NetworkSimulationMode.OFF,
                    selectedNetworkProfile = NetworkSimulationMode.CUSTOM,
                    targetNetworkPackages = setOf("com.example.app")
                ),
                needsVpnConsent = false
            )
        )

        assertEquals(
            NetworkTileClickAction.StartSimulation(NetworkSimulationMode.OFFLINE_BLACKHOLE),
            resolveNetworkTileClickAction(
                state = RigState(
                    networkSimulationMode = NetworkSimulationMode.OFF,
                    selectedNetworkProfile = NetworkSimulationMode.OFF,
                    targetNetworkPackages = setOf("com.example.app")
                ),
                needsVpnConsent = false
            )
        )
    }

    @Test
    fun `MainActivity intent resolver handles QS tile preferences and network deep links without ADB`() {
        assertEquals(
            MainActivityIntentAction.OpenTab(RigSectionTab.INSPECTOR),
            resolveMainActivityIntentAction(
                action = TileService.ACTION_QS_TILE_PREFERENCES,
                qsTileComponentClassName = NetworkSimulationTileService::class.java.name,
                hasSecurePermission = false
            )
        )

        assertEquals(
            MainActivityIntentAction.None,
            resolveMainActivityIntentAction(
                action = TileService.ACTION_QS_TILE_PREFERENCES,
                qsTileComponentClassName = DevModeTileService::class.java.name,
                hasSecurePermission = true
            )
        )

        assertEquals(
            MainActivityIntentAction.None,
            resolveMainActivityIntentAction(
                action = TileService.ACTION_QS_TILE_PREFERENCES,
                qsTileComponentClassName = null,
                hasSecurePermission = true
            )
        )

        assertEquals(
            MainActivityIntentAction.OpenNetworkTargetPicker(),
            resolveMainActivityIntentAction(
                action = MainActivity.ACTION_OPEN_NETWORK_TARGET_PICKER,
                qsTileComponentClassName = null,
                hasSecurePermission = false
            )
        )

        assertEquals(
            MainActivityIntentAction.StartNetworkSimulationFromTile(),
            resolveMainActivityIntentAction(
                action = MainActivity.ACTION_START_NETWORK_SIMULATION_FROM_TILE,
                qsTileComponentClassName = null,
                hasSecurePermission = false
            )
        )

        assertEquals(
            MainActivityIntentAction.OpenTab(RigSectionTab.INSPECTOR),
            resolveMainActivityIntentAction(
                action = MainActivity.ACTION_OPEN_INSPECTOR,
                qsTileComponentClassName = null,
                hasSecurePermission = false
            )
        )

        assertEquals(
            MainActivityIntentAction.None,
            resolveMainActivityIntentAction(
                action = MainActivity.ACTION_SWITCH_DESK_MODE,
                qsTileComponentClassName = null,
                hasSecurePermission = false
            )
        )

        assertEquals(
            MainActivityIntentAction.SwitchProfile(RigProfile.DESK_RIG),
            resolveMainActivityIntentAction(
                action = MainActivity.ACTION_SWITCH_DESK_MODE,
                qsTileComponentClassName = null,
                hasSecurePermission = true
            )
        )
    }
}
