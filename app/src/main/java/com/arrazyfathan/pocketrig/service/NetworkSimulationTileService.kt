package com.arrazyfathan.pocketrig.service

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import androidx.annotation.StringRes
import com.arrazyfathan.pocketrig.MainActivity
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.di.PocketRigKoin
import com.arrazyfathan.pocketrig.domain.model.NetworkSimulationMode
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import com.arrazyfathan.pocketrig.presentation.util.shortLabelRes

internal enum class NetworkTileCondition {
    RUNNING,
    IDLE_READY,
    NO_TARGETS,
    NEEDS_VPN_CONSENT
}

internal data class NetworkTileSnapshot(
    val condition: NetworkTileCondition,
    val isActive: Boolean,
    val displayProfile: NetworkSimulationMode,
    val targetCount: Int
)

internal data class NetworkTileDisplay(
    val condition: NetworkTileCondition,
    val isActive: Boolean,
    val useBaseLabel: Boolean,
    @StringRes val profileLabelRes: Int,
    @StringRes val subtitleRes: Int,
    @StringRes val stateDescriptionRes: Int,
    @StringRes val contentDescriptionRes: Int,
    val targetCount: Int
)

internal sealed interface NetworkTileClickAction {
    data object StopSimulation : NetworkTileClickAction
    data class StartSimulation(val mode: NetworkSimulationMode) : NetworkTileClickAction
    data object OpenTargetAppPicker : NetworkTileClickAction
    data object RequestVpnConsentInApp : NetworkTileClickAction
}

internal fun resolveNetworkTileSnapshot(state: RigState, needsVpnConsent: Boolean): NetworkTileSnapshot {
    val targetCount = state.targetNetworkPackages.size
    val armedProfile = state.selectedNetworkProfile.takeIf { it.isActive }
        ?: NetworkSimulationMode.OFFLINE_BLACKHOLE

    return when {
        state.networkSimulationMode.isActive -> NetworkTileSnapshot(
            condition = NetworkTileCondition.RUNNING,
            isActive = true,
            displayProfile = state.networkSimulationMode,
            targetCount = targetCount
        )

        targetCount == 0 -> NetworkTileSnapshot(
            condition = NetworkTileCondition.NO_TARGETS,
            isActive = false,
            displayProfile = armedProfile,
            targetCount = 0
        )

        needsVpnConsent -> NetworkTileSnapshot(
            condition = NetworkTileCondition.NEEDS_VPN_CONSENT,
            isActive = false,
            displayProfile = armedProfile,
            targetCount = targetCount
        )

        else -> NetworkTileSnapshot(
            condition = NetworkTileCondition.IDLE_READY,
            isActive = false,
            displayProfile = armedProfile,
            targetCount = targetCount
        )
    }
}

internal fun resolveNetworkTileDisplay(snapshot: NetworkTileSnapshot, sdkInt: Int): NetworkTileDisplay {
    val useBaseLabel = sdkInt >= Build.VERSION_CODES.Q || !snapshot.isActive
    val profileLabelRes = snapshot.displayProfile.shortLabelRes()

    return when (snapshot.condition) {
        NetworkTileCondition.RUNNING -> NetworkTileDisplay(
            condition = snapshot.condition,
            isActive = true,
            useBaseLabel = useBaseLabel,
            profileLabelRes = profileLabelRes,
            subtitleRes = R.string.qs_tile_network_sub_running,
            stateDescriptionRes = R.string.qs_tile_network_state_running,
            contentDescriptionRes = R.string.qs_tile_network_cd_running,
            targetCount = snapshot.targetCount
        )

        NetworkTileCondition.IDLE_READY -> NetworkTileDisplay(
            condition = snapshot.condition,
            isActive = false,
            useBaseLabel = useBaseLabel,
            profileLabelRes = profileLabelRes,
            subtitleRes = R.string.qs_tile_network_sub_idle_ready,
            stateDescriptionRes = R.string.qs_tile_network_state_idle_ready,
            contentDescriptionRes = R.string.qs_tile_network_cd_idle_ready,
            targetCount = snapshot.targetCount
        )

        NetworkTileCondition.NO_TARGETS -> NetworkTileDisplay(
            condition = snapshot.condition,
            isActive = false,
            useBaseLabel = useBaseLabel,
            profileLabelRes = profileLabelRes,
            subtitleRes = R.string.qs_tile_network_sub_pick_apps,
            stateDescriptionRes = R.string.qs_tile_network_state_pick_apps,
            contentDescriptionRes = R.string.qs_tile_network_cd_pick_apps,
            targetCount = snapshot.targetCount
        )

        NetworkTileCondition.NEEDS_VPN_CONSENT -> NetworkTileDisplay(
            condition = snapshot.condition,
            isActive = false,
            useBaseLabel = useBaseLabel,
            profileLabelRes = profileLabelRes,
            subtitleRes = R.string.qs_tile_network_sub_allow_vpn,
            stateDescriptionRes = R.string.qs_tile_network_state_allow_vpn,
            contentDescriptionRes = R.string.qs_tile_network_cd_allow_vpn,
            targetCount = snapshot.targetCount
        )
    }
}

internal fun resolveNetworkTileClickAction(state: RigState, needsVpnConsent: Boolean): NetworkTileClickAction = when {
    state.networkSimulationMode.isActive -> NetworkTileClickAction.StopSimulation

    state.targetNetworkPackages.isEmpty() -> NetworkTileClickAction.OpenTargetAppPicker

    needsVpnConsent -> NetworkTileClickAction.RequestVpnConsentInApp

    else -> NetworkTileClickAction.StartSimulation(
        state.selectedNetworkProfile.takeIf { it.isActive } ?: NetworkSimulationMode.OFFLINE_BLACKHOLE
    )
}

class NetworkSimulationTileService : TileService() {

    override fun onTileAdded() {
        super.onTileAdded()
        updateTileState()
    }

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        val repo = PocketRigKoin.get<PocketRigRepository>(this)
        val state = repo.getCurrentState()

        when (val action = resolveNetworkTileClickAction(state, repo.needsVpnConsent())) {
            NetworkTileClickAction.StopSimulation -> {
                repo.stopOfflineNetworkSimulation()
                updateTileState(overrideMode = NetworkSimulationMode.OFF)
                Toast.makeText(
                    this,
                    getString(R.string.sys_toast_network_qa_stopped),
                    Toast.LENGTH_SHORT
                ).show()
            }

            is NetworkTileClickAction.StartSimulation -> {
                val started = repo.startNetworkSimulation(action.mode)
                if (started) {
                    updateTileState(overrideMode = action.mode)
                    val appCountText = resources.getQuantityString(
                        R.plurals.qs_tile_network_app_count,
                        state.targetNetworkPackages.size,
                        state.targetNetworkPackages.size
                    )
                    Toast.makeText(
                        this,
                        getString(
                            R.string.sys_toast_network_qa_started,
                            getString(action.mode.shortLabelRes()),
                            appCountText
                        ),
                        Toast.LENGTH_SHORT
                    ).show()
                } else if (repo.getCurrentState().targetNetworkPackages.isEmpty()) {
                    launchMainActivity(
                        action = MainActivity.ACTION_OPEN_NETWORK_TARGET_PICKER,
                        requestCode = REQUEST_CODE_TARGET_PICKER
                    )
                } else {
                    launchMainActivity(
                        action = MainActivity.ACTION_START_NETWORK_SIMULATION_FROM_TILE,
                        requestCode = REQUEST_CODE_VPN_CONSENT
                    )
                }
            }

            NetworkTileClickAction.OpenTargetAppPicker -> {
                launchMainActivity(
                    action = MainActivity.ACTION_OPEN_NETWORK_TARGET_PICKER,
                    requestCode = REQUEST_CODE_TARGET_PICKER
                )
            }

            NetworkTileClickAction.RequestVpnConsentInApp -> {
                launchMainActivity(
                    action = MainActivity.ACTION_START_NETWORK_SIMULATION_FROM_TILE,
                    requestCode = REQUEST_CODE_VPN_CONSENT
                )
            }
        }
    }

    private fun updateTileState(overrideMode: NetworkSimulationMode? = null) {
        val tile = qsTile ?: return
        val repo = PocketRigKoin.get<PocketRigRepository>(this)
        val rawState = repo.getCurrentState()
        val effectiveState = if (overrideMode != null) {
            rawState.copy(networkSimulationMode = overrideMode)
        } else {
            rawState
        }
        val snapshot = resolveNetworkTileSnapshot(effectiveState, repo.needsVpnConsent())
        val display = resolveNetworkTileDisplay(snapshot, Build.VERSION.SDK_INT)

        val baseLabel = getString(R.string.qs_tile_network_label)
        val profileLabel = getString(display.profileLabelRes)
        val appCountText = resources.getQuantityString(
            R.plurals.qs_tile_network_app_count,
            display.targetCount,
            display.targetCount
        )

        tile.state = if (display.isActive) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = if (display.useBaseLabel) baseLabel else profileLabel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = formatTileSubtitle(display.condition, display.subtitleRes, profileLabel, appCountText)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            tile.stateDescription = formatTileDescription(
                display.condition,
                display.stateDescriptionRes,
                profileLabel,
                appCountText
            )
        }
        tile.contentDescription = formatTileDescription(
            display.condition,
            display.contentDescriptionRes,
            profileLabel,
            appCountText
        )
        tile.updateTile()
    }

    private fun formatTileSubtitle(
        condition: NetworkTileCondition,
        @StringRes resId: Int,
        profileLabel: String,
        appCountText: String
    ): String = when (condition) {
        NetworkTileCondition.RUNNING -> getString(resId, profileLabel, appCountText)
        NetworkTileCondition.IDLE_READY -> getString(resId, profileLabel)
        NetworkTileCondition.NO_TARGETS, NetworkTileCondition.NEEDS_VPN_CONSENT -> getString(resId)
    }

    private fun formatTileDescription(
        condition: NetworkTileCondition,
        @StringRes resId: Int,
        profileLabel: String,
        appCountText: String
    ): String = when (condition) {
        NetworkTileCondition.RUNNING, NetworkTileCondition.IDLE_READY ->
            getString(resId, profileLabel, appCountText)

        NetworkTileCondition.NO_TARGETS, NetworkTileCondition.NEEDS_VPN_CONSENT ->
            getString(resId)
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun launchMainActivity(action: String, requestCode: Int) {
        val intent = Intent(this, MainActivity::class.java).apply {
            this.action = action
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val launchBlock = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pendingIntent = PendingIntent.getActivity(
                    this,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                startActivityAndCollapse(pendingIntent)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(intent)
            }
        }
        if (isLocked) {
            unlockAndRun { launchBlock() }
        } else {
            launchBlock()
        }
    }

    companion object {
        private const val REQUEST_CODE_TARGET_PICKER = 4201
        private const val REQUEST_CODE_VPN_CONSENT = 4202
    }
}
