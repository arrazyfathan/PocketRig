package com.arrazyfathan.pocketrig.service

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.service.quicksettings.TileService
import com.arrazyfathan.pocketrig.widget.PocketRigCircleWidgetReceiver
import com.arrazyfathan.pocketrig.widget.PocketRigNetworkWidgetReceiver
import com.arrazyfathan.pocketrig.widget.PocketRigWidgetReceiver

object SurfaceSyncNotifier {
    fun notifyAll(context: Context) {
        try {
            TileService.requestListeningState(
                context,
                ComponentName(context, DevModeTileService::class.java)
            )
            TileService.requestListeningState(
                context,
                ComponentName(context, ProfileCycleTileService::class.java)
            )
            TileService.requestListeningState(
                context,
                ComponentName(context, NetworkSimulationTileService::class.java)
            )
            val switcherIntent = Intent(context, PocketRigWidgetReceiver::class.java).apply {
                action = PocketRigWidgetReceiver.ACTION_REFRESH_WIDGET
            }
            context.sendBroadcast(switcherIntent)

            val circleIntent = Intent(context, PocketRigCircleWidgetReceiver::class.java).apply {
                action = PocketRigWidgetReceiver.ACTION_REFRESH_WIDGET
            }
            context.sendBroadcast(circleIntent)

            val networkIntent = Intent(context, PocketRigNetworkWidgetReceiver::class.java).apply {
                action = PocketRigWidgetReceiver.ACTION_REFRESH_WIDGET
            }
            context.sendBroadcast(networkIntent)
        } catch (_: Exception) {
            // Ignore tile/widget refresh broadcast failures in restricted contexts
        }
    }
}
