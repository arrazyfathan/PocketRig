package com.arrazyfathan.pocketrig.service

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.di.PocketRigKoin
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import com.arrazyfathan.pocketrig.domain.usecase.SwitchRigProfileUseCase
import com.arrazyfathan.pocketrig.presentation.util.titleRes

class DevModeTileService : TileService() {

    override fun onTileAdded() {
        super.onTileAdded()
        updateTileState()
    }

    override fun onStartListening() {
        super.onStartListening()
        val repo = PocketRigKoin.get<PocketRigRepository>(this)
        if (repo.getCurrentState().isAutoLockEnabled) {
            repo.enforceAnimationScale()
            ScaleGuardJobService.schedule(this)
        }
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

        val switchRigProfile = PocketRigKoin.get<SwitchRigProfileUseCase>(this)
        val nextProfile = switchRigProfile.togglePocketAndDesk()
        ScaleGuardJobService.schedule(this)
        updateTileState()

        val message = getString(
            if (nextProfile == RigProfile.DESK_RIG) {
                R.string.sys_toast_desk_rig_on
            } else {
                R.string.sys_toast_pocket_safe_on
            }
        )
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val state = PocketRigKoin.get<PocketRigRepository>(this).getCurrentState()
        val baseLabel = getString(R.string.qs_tile_toggle_label)

        if (!state.hasPermission) {
            tile.state = Tile.STATE_UNAVAILABLE
            tile.label = baseLabel
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = getString(R.string.qs_tile_needs_adb)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                tile.stateDescription = getString(R.string.qs_tile_adb_required_desc)
            }
            tile.contentDescription = getString(R.string.qs_tile_toggle_adb_required_cd)
            tile.updateTile()
            return
        }

        val profileTitle = getString(state.activeProfile.titleRes())
        val [tileState, subtitleRes, stateDescRes] = when (state.activeProfile) {
            RigProfile.POCKET_SAFE -> Triple(
                Tile.STATE_INACTIVE,
                R.string.qs_tile_sub_pocket_safe,
                R.string.qs_tile_state_pocket_safe
            )

            RigProfile.DESK_RIG -> Triple(
                Tile.STATE_ACTIVE,
                R.string.qs_tile_sub_desk_rig,
                R.string.qs_tile_state_desk_rig
            )

            RigProfile.QA_INSPECTOR -> Triple(
                Tile.STATE_ACTIVE,
                R.string.qs_tile_sub_qa_inspector,
                R.string.qs_tile_state_qa_inspector
            )
        }

        tile.state = tileState
        tile.label = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) baseLabel else profileTitle
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = getString(subtitleRes)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            tile.stateDescription = getString(stateDescRes)
        }
        tile.contentDescription = getString(R.string.qs_tile_toggle_cd, profileTitle)
        tile.updateTile()
    }
}
