package dev.pocketrig.service

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import dev.pocketrig.di.AppContainer
import dev.pocketrig.domain.model.RigProfile

class ProfileCycleTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        val repo = AppContainer.get(this).repository
        val state = repo.getCurrentState()
        if (!state.hasPermission) {
            Toast.makeText(
                this,
                "Grant WRITE_SECURE_SETTINGS via ADB first",
                Toast.LENGTH_LONG,
            ).show()
            return
        }

        val nextProfile = state.activeProfile.nextInCycle()
        repo.applyProfile(nextProfile)
        ScaleGuardJobService.schedule(this)
        updateTileState()

        Toast.makeText(
            this,
            "PocketRig: ${nextProfile.title}",
            Toast.LENGTH_SHORT,
        ).show()
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val state = AppContainer.get(this).repository.getCurrentState()
        if (!state.hasPermission) {
            tile.state = Tile.STATE_UNAVAILABLE
            tile.label = "PocketRig QA"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = "Needs ADB permission"
            }
            tile.updateTile()
            return
        }

        tile.state = if (state.activeProfile != RigProfile.POCKET_SAFE) {
            Tile.STATE_ACTIVE
        } else {
            Tile.STATE_INACTIVE
        }
        tile.label = "Rig: ${state.activeProfile.shortLabel}"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = "Tap to cycle profile"
        }
        tile.updateTile()
    }
}
