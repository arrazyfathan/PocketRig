package com.arrazyfathan.pocketrig.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.arrazyfathan.pocketrig.di.AppContainer

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val repo = AppContainer.get(context).repository
        if (repo.getCurrentState().isAutoLockEnabled) {
            repo.enforceAnimationScale()
            ScaleGuardJobService.schedule(context)
        }
        SurfaceSyncNotifier.notifyAll(context)
    }
}
