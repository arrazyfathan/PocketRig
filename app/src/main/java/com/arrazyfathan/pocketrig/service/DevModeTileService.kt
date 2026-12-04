package com.arrazyfathan.pocketrig.service

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.arrazyfathan.pocketrig.di.AppContainer
import com.arrazyfathan.pocketrig.domain.model.RigProfile

class DevModeTileService : TileService() {

    override fun onTileAdded() {
        super.onTileAdded()
        updateTileState()
    }

    override fun onStartListening() {
        super.onStartListening()
        val repo = AppContainer.get(this).repository
        if (repo.getCurrentState().isAutoLockEnabled) {
            repo.enforceAnimationScale()
            ScaleGuardJobService.schedule(this)
        }
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        val container = AppContainer.get(this)
        val state = container.repository.getCurrentState()
        if (!state.hasPermission) {
            Toast.makeText(
                this,
                "Grant WRITE_SECURE_SETTINGS via ADB first",
                Toast.LENGTH_LONG,
            ).show()
            return
        }

        val nextProfile = container.switchRigProfileUseCase.togglePocketAndDesk()
        ScaleGuardJobService.schedule(this)
        updateTileState()

        val message = if (nextProfile == RigProfile.DESK_RIG) {
            "Pocket Rig: Desk Rig ON (ADB & Stay Awake)"
        } else {
            "Pocket Rig: Pocket Safe (Banking Ready)"
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val state = AppContainer.get(this).repository.getCurrentState()

        if (!state.hasPermission) {
            tile.state = Tile.STATE_UNAVAILABLE
            tile.label = "Pocket Rig"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = "Needs ADB setup"
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                tile.stateDescription = "ADB permission required"
            }
            tile.contentDescription = "Pocket Rig, ADB permission required"
            tile.updateTile()
            return
        }

        when (state.activeProfile) {
            RigProfile.POCKET_SAFE -> {
                tile.state = Tile.STATE_INACTIVE
                tile.label = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) "Pocket Rig" else "Pocket Safe"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = "Safe • Dev OFF"
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    tile.stateDescription = "Pocket Safe, Developer Options off"
                }
                tile.contentDescription = "Pocket Rig, currently Pocket Safe"
            }
            RigProfile.DESK_RIG -> {
                tile.state = Tile.STATE_ACTIVE
                tile.label = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) "Pocket Rig" else "Desk Rig"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = "Desk • ADB ON"
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    tile.stateDescription = "Desk Rig, ADB enabled"
                }
                tile.contentDescription = "Pocket Rig, currently Desk Rig"
            }
            RigProfile.QA_INSPECTOR -> {
                tile.state = Tile.STATE_ACTIVE
                tile.label = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) "Pocket Rig" else "QA Inspector"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = "QA • 2.0x ON"
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    tile.stateDescription = "QA Inspector active"
                }
                tile.contentDescription = "Pocket Rig, currently QA Inspector"
            }
        }
        tile.updateTile()
    }
}
