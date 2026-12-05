package com.arrazyfathan.pocketrig.service

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.arrazyfathan.pocketrig.di.PocketRigKoin
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository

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
                "Grant WRITE_SECURE_SETTINGS via ADB first",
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
            "Pocket Rig: ${nextProfile.title}",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val state = PocketRigKoin.get<PocketRigRepository>(this).getCurrentState()
        if (!state.hasPermission) {
            tile.state = Tile.STATE_UNAVAILABLE
            tile.label = "Rig Mode"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = "Needs ADB setup"
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                tile.stateDescription = "ADB permission required"
            }
            tile.contentDescription = "Pocket Rig Mode, ADB permission required"
            tile.updateTile()
            return
        }

        val (stepLabel, stateLabel, accessibilityState) = when (state.activeProfile) {
            RigProfile.POCKET_SAFE -> Triple(
                "Rig Mode (1/3)",
                "Pocket Safe",
                "Pocket Safe, mode 1 of 3"
            )

            RigProfile.DESK_RIG -> Triple(
                "Rig Mode (2/3)",
                "Desk Rig",
                "Desk Rig, mode 2 of 3"
            )

            RigProfile.QA_INSPECTOR -> Triple(
                "Rig Mode (3/3)",
                "QA Inspector",
                "QA Inspector, mode 3 of 3"
            )
        }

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
        tile.contentDescription = "Pocket Rig Mode, currently $stateLabel"
        tile.updateTile()
    }
}
