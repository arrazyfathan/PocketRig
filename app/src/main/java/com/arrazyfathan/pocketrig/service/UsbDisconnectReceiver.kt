package com.arrazyfathan.pocketrig.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.di.PocketRigKoin
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository

class UsbDisconnectReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_POWER_DISCONNECTED) return
        val repo = PocketRigKoin.get<PocketRigRepository>(context)
        val state = repo.getCurrentState()
        if (!state.hasPermission) return

        if (state.isRevertOnUsbUnplugEnabled && state.isDevOptionsEnabled) {
            repo.applyProfile(RigProfile.POCKET_SAFE)
            ScaleGuardJobService.schedule(context)
            Toast.makeText(
                context,
                context.getString(R.string.sys_toast_usb_unplugged),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
