package dev.pocketrig.service

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import dev.pocketrig.di.AppContainer
import dev.pocketrig.domain.model.RigProfile

class DevModeTileService : TileService() {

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
            "PocketRig: Desk Rig ON (ADB & Stay Awake)"
        } else {
            "PocketRig: Pocket Safe (Banking Ready)"
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val state = AppContainer.get(this).repository.getCurrentState()

        if (!state.hasPermission) {
            tile.state = Tile.STATE_UNAVAILABLE
            tile.label = "PocketRig"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = "Needs ADB permission"
            }
            tile.updateTile()
            return
        }

        when (state.activeProfile) {
            RigProfile.POCKET_SAFE -> {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "Pocket Safe"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = "Banking Ready • Tap for Desk"
                }
            }
            RigProfile.DESK_RIG -> {
                tile.state = Tile.STATE_ACTIVE
                tile.label = "Desk Rig"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = "ADB ON • Tap for Pocket"
                }
            }
            RigProfile.QA_INSPECTOR -> {
                tile.state = Tile.STATE_ACTIVE
                tile.label = "QA Rig"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = "Inspector • Tap for Pocket"
                }
            }
        }
        tile.updateTile()
    }
}
