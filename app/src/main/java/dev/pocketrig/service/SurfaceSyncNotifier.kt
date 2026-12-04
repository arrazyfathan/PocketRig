package dev.pocketrig.service

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.service.quicksettings.TileService
import dev.pocketrig.widget.PocketRigWidgetReceiver

object SurfaceSyncNotifier {
    fun notifyAll(context: Context) {
        runCatching {
            TileService.requestListeningState(
                context,
                ComponentName(context, DevModeTileService::class.java),
            )
            TileService.requestListeningState(
                context,
                ComponentName(context, ProfileCycleTileService::class.java),
            )
            val widgetIntent = Intent(context, PocketRigWidgetReceiver::class.java).apply {
                action = PocketRigWidgetReceiver.ACTION_REFRESH_WIDGET
            }
            context.sendBroadcast(widgetIntent)
        }
    }
}
