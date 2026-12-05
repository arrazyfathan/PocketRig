package com.arrazyfathan.pocketrig.service

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.di.PocketRigKoin
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import com.arrazyfathan.pocketrig.presentation.util.titleRes

class ProfileCycleTileService : TileService() {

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
        if (!state.hasPermission) {
            Toast.makeText(
                this,
                getString(R.string.sys_toast_grant_adb_first),
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val nextProfile = state.activeProfile.nextInCycle()
        repo.applyProfile(nextProfile)
        ScaleGuardJobService.schedule(this)
        updateTileState()

        Toast.makeText(
            this,
            getString(R.string.sys_toast_profile_active, getString(nextProfile.titleRes())),
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val state = PocketRigKoin.get<PocketRigRepository>(this).getCurrentState()
        if (!state.hasPermission) {
            tile.state = Tile.STATE_UNAVAILABLE
            tile.label = getString(R.string.qs_tile_cycle_label)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = getString(R.string.qs_tile_needs_adb)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                tile.stateDescription = getString(R.string.qs_tile_adb_required_desc)
            }
            tile.contentDescription = getString(R.string.qs_tile_cycle_adb_required_cd)
            tile.updateTile()
            return
        }

        val stepNumber = when (state.activeProfile) {
            RigProfile.POCKET_SAFE -> 1
            RigProfile.DESK_RIG -> 2
            RigProfile.QA_INSPECTOR -> 3
        }
        val stateLabel = getString(state.activeProfile.titleRes())
        val stepLabel = getString(R.string.qs_tile_cycle_step, stepNumber)
        val accessibilityState = getString(R.string.qs_tile_cycle_state, stateLabel, stepNumber)

        tile.state = if (state.activeProfile != RigProfile.POCKET_SAFE) {
            Tile.STATE_ACTIVE
        } else {
            Tile.STATE_INACTIVE
        }
        tile.label = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) stepLabel else stateLabel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = stateLabel
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            tile.stateDescription = accessibilityState
        }
        tile.contentDescription = getString(R.string.qs_tile_cycle_cd, stateLabel)
        tile.updateTile()
    }
}
