package com.arrazyfathan.pocketrig.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.arrazyfathan.pocketrig.MainActivity
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.data.local.RigPreferencesDataSource
import com.arrazyfathan.pocketrig.di.PocketRigKoin
import com.arrazyfathan.pocketrig.domain.model.NetworkSimulationMode
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import com.arrazyfathan.pocketrig.presentation.theme.RigCobaltPalette
import com.arrazyfathan.pocketrig.presentation.theme.paletteForTheme
import java.io.FileInputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Local on-device per-app blackhole [VpnService] for Pocket Rig's Network QA Toolkit (Phase 1).
 *
 * Routes only explicitly selected target packages into a local TUN interface and drops all
 * incoming packets silently (simulating dead network / request timeouts). Opens zero outbound
 * sockets and never intercepts Pocket Rig, Android Studio/ADB, or unselected apps.
 */
class RigNetworkGuardVpnService : VpnService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tunInterface: ParcelFileDescriptor? = null
    private var drainJob: Job? = null
    private var activePackages: Set<String> = emptySet()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopSimulation(revoked = false)

            ACTION_REFRESH_NOTIFICATION -> {
                if (liveMode.isActive && activePackages.isNotEmpty()) {
                    val notification = buildForegroundNotification(activePackages)
                    getSystemService(NotificationManager::class.java)
                        ?.notify(NOTIFICATION_ID, notification)
                }
            }

            ACTION_START, null -> {
                val targetPackages = resolveTargetPackages(intent)
                if (targetPackages.isEmpty()) {
                    stopSimulation(revoked = false)
                } else {
                    startBlackholeSimulation(targetPackages)
                }
            }

            else -> Unit
        }
        return START_NOT_STICKY
    }

    override fun onRevoke() {
        stopSimulation(revoked = true)
        super.onRevoke()
    }

    override fun onDestroy() {
        tearDownTunnel()
        serviceScope.cancel()
        if (liveMode != NetworkSimulationMode.OFF) {
            liveMode = NetworkSimulationMode.OFF
            notifyRepository(NetworkSimulationMode.OFF, revoked = false)
        }
        super.onDestroy()
    }

    private fun resolveTargetPackages(intent: Intent?): Set<String> {
        val fromIntent = intent?.getStringArrayListExtra(EXTRA_TARGET_PACKAGES)?.toSet()
        val raw = if (!fromIntent.isNullOrEmpty()) {
            fromIntent
        } else {
            PocketRigKoin.get<RigPreferencesDataSource>(this).targetNetworkPackages
        }
        return raw.filter { it.isNotBlank() && it != packageName }.toSet()
    }

    private fun startBlackholeSimulation(packages: Set<String>) {
        activePackages = packages
        ensureNotificationChannel()
        val notification = buildForegroundNotification(packages)
        val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, serviceType)

        tearDownTunnel()

        val builder = Builder()
            .setSession(getString(R.string.vpn_session_name))
            .setMtu(TUN_MTU)
            .addAddress(LOOPBACK_IPV4, 32)
            .addRoute(ROUTE_IPV4_ALL, 0)
            .addAddress(LOOPBACK_IPV6, 128)
            .addRoute(ROUTE_IPV6_ALL, 0)
            .setBlocking(true)

        var addedCount = 0
        for (pkg in packages) {
            try {
                builder.addAllowedApplication(pkg)
                addedCount++
            } catch (_: PackageManager.NameNotFoundException) {
                // Skip packages uninstalled after selection
            }
        }

        if (addedCount == 0) {
            stopSimulation(revoked = false)
            return
        }

        val established = try {
            builder.establish()
        } catch (_: Exception) {
            null
        }

        if (established == null) {
            stopSimulation(revoked = true)
            return
        }

        tunInterface = established
        liveMode = NetworkSimulationMode.OFFLINE_BLACKHOLE
        notifyRepository(NetworkSimulationMode.OFFLINE_BLACKHOLE, revoked = false)

        drainJob = serviceScope.launch {
            drainPacketsLoop(established)
        }
    }

    private fun drainPacketsLoop(pfd: ParcelFileDescriptor) {
        val buffer = ByteArray(MAX_PACKET_SIZE)
        try {
            FileInputStream(pfd.fileDescriptor).use { input ->
                while (serviceScope.isActive) {
                    val bytesRead = input.read(buffer)
                    if (bytesRead < 0) break
                    // Intentionally discard packets to simulate silent offline / socket timeout
                }
            }
        } catch (_: Exception) {
            // Expected when TUN descriptor is closed during teardown
        }
    }

    private fun stopSimulation(revoked: Boolean) {
        tearDownTunnel()
        activePackages = emptySet()
        liveMode = NetworkSimulationMode.OFF
        notifyRepository(NetworkSimulationMode.OFF, revoked = revoked)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun tearDownTunnel() {
        drainJob?.cancel()
        drainJob = null
        try {
            tunInterface?.close()
        } catch (_: Exception) {
            // Ignore close errors during teardown
        }
        tunInterface = null
    }

    private fun notifyRepository(mode: NetworkSimulationMode, revoked: Boolean) {
        try {
            PocketRigKoin.get<PocketRigRepository>(this)
                .onNetworkSimulationStateChanged(mode = mode, revoked = revoked)
        } catch (_: Exception) {
            // Ignore when Koin cannot be initialized during teardown
        }
    }

    private fun ensureNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        manager.deleteNotificationChannel(LEGACY_NOTIFICATION_CHANNEL_ID)
        val existing = manager.getNotificationChannel(NOTIFICATION_CHANNEL_ID)
        if (existing != null) return

        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            getString(R.string.vpn_notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = getString(R.string.vpn_notification_channel_desc)
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildForegroundNotification(packages: Set<String>): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            action = MainActivity.ACTION_OPEN_INSPECTOR
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            REQUEST_CODE_OPEN_APP,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val restoreIntent = Intent(this, RigNetworkGuardVpnService::class.java).apply {
            action = ACTION_STOP
        }
        val restorePendingIntent = PendingIntent.getService(
            this,
            REQUEST_CODE_RESTORE_ONLINE,
            restoreIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val resolvedApps = packages
            .map { pkg -> ResolvedTargetApp(packageName = pkg, label = resolveAppLabel(pkg)) }
            .sortedBy { it.label.lowercase() }
        val summaryText = buildIsolatedAppsSummary(resolvedApps)
        val palette = resolveActivePalette()

        val collapsedViews = buildCollapsedRemoteViews(resolvedApps, summaryText, palette)
        val expandedViews = buildExpandedRemoteViews(resolvedApps, restorePendingIntent, palette)

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tile)
            .setContentTitle(getString(R.string.vpn_notification_title))
            .setContentText(summaryText)
            .setColor(palette.canvasTop.toArgb())
            .setColorized(true)
            .setCustomContentView(collapsedViews)
            .setCustomBigContentView(expandedViews)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPendingIntent)
            .build()
    }

    private fun resolveActivePalette(): RigCobaltPalette {
        val theme = runCatching {
            PocketRigKoin.get<RigPreferencesDataSource>(this).colorTheme
        }.getOrDefault(RigColorTheme.COBALT)
        return paletteForTheme(theme)
    }

    private fun buildCollapsedRemoteViews(
        apps: List<ResolvedTargetApp>,
        summaryText: String,
        palette: RigCobaltPalette
    ): RemoteViews {
        val views = RemoteViews(packageName, R.layout.notification_network_qa_collapsed)
        val primaryInk = palette.onCanvasPrimary.toArgb()
        val secondaryInk = palette.onCanvasSecondary.toArgb()
        val pillBgRes = if (palette.isLightCanvas) {
            R.drawable.bg_notification_app_pill_on_light
        } else {
            R.drawable.bg_notification_app_pill_on_dark
        }

        views.setTextViewText(R.id.notif_title, getString(R.string.vpn_notification_title))
        views.setTextColor(R.id.notif_title, primaryInk)
        views.setTextViewText(R.id.notif_subtitle, summaryText)
        views.setTextColor(R.id.notif_subtitle, secondaryInk)

        val iconSlots = intArrayOf(
            R.id.notif_icon_0,
            R.id.notif_icon_1,
            R.id.notif_icon_2,
            R.id.notif_icon_3
        )
        iconSlots.forEachIndexed { index, viewId ->
            val app = apps.getOrNull(index)
            val iconBitmap = app?.let { loadRoundedAppIcon(it.packageName) }
            if (iconBitmap != null) {
                views.setViewVisibility(viewId, View.VISIBLE)
                views.setImageViewBitmap(viewId, iconBitmap)
            } else {
                views.setViewVisibility(viewId, View.GONE)
            }
        }

        val overflow = apps.size - iconSlots.size
        if (overflow > 0) {
            views.setViewVisibility(R.id.notif_overflow_badge, View.VISIBLE)
            views.setInt(R.id.notif_overflow_badge, "setBackgroundResource", pillBgRes)
            views.setTextColor(R.id.notif_overflow_badge, primaryInk)
            views.setTextViewText(
                R.id.notif_overflow_badge,
                getString(R.string.vpn_notification_overflow_badge, overflow)
            )
        } else {
            views.setViewVisibility(R.id.notif_overflow_badge, View.GONE)
        }
        return views
    }

    private fun buildExpandedRemoteViews(
        apps: List<ResolvedTargetApp>,
        restorePendingIntent: PendingIntent,
        palette: RigCobaltPalette
    ): RemoteViews {
        val views = RemoteViews(packageName, R.layout.notification_network_qa_expanded)
        val primaryInk = palette.onCanvasPrimary.toArgb()
        val secondaryInk = palette.onCanvasSecondary.toArgb()
        val pillBgRes = if (palette.isLightCanvas) {
            R.drawable.bg_notification_app_pill_on_light
        } else {
            R.drawable.bg_notification_app_pill_on_dark
        }

        views.setTextViewText(R.id.notif_expanded_title, getString(R.string.vpn_notification_title))
        views.setTextColor(R.id.notif_expanded_title, primaryInk)
        views.setTextViewText(
            R.id.notif_expanded_subtitle,
            getString(R.string.vpn_notification_adb_online_hint)
        )
        views.setTextColor(R.id.notif_expanded_subtitle, secondaryInk)

        val pillSlots = expandedPillSlots()
        val hasOverflow = apps.size > pillSlots.size
        val visibleAppCount = if (hasOverflow) pillSlots.size - 1 else apps.size
        val totalSlotsUsed = if (hasOverflow) pillSlots.size else visibleAppCount

        intArrayOf(R.id.notif_grid_row_0, R.id.notif_grid_row_1, R.id.notif_grid_row_2)
            .forEachIndexed { rowIndex, rowId ->
                views.setViewVisibility(
                    rowId,
                    if (rowIndex * 2 < totalSlotsUsed) View.VISIBLE else View.GONE
                )
            }

        pillSlots.forEachIndexed { index, slot ->
            bindExpandedPillSlot(
                views = views,
                slot = slot,
                index = index,
                apps = apps,
                visibleAppCount = visibleAppCount,
                hasOverflow = hasOverflow,
                isLastSlot = index == pillSlots.lastIndex,
                pillBgRes = pillBgRes,
                primaryInk = primaryInk
            )
        }

        val restoreBgRes = if (palette.isLightCanvas) {
            R.drawable.bg_notification_restore_pill_dark
        } else {
            R.drawable.bg_notification_restore_pill_light
        }
        val restoreTextColor = if (palette.isLightCanvas) {
            palette.onPrimaryAccent.toArgb()
        } else {
            palette.canvasTop.toArgb()
        }
        views.setInt(R.id.notif_restore_button, "setBackgroundResource", restoreBgRes)
        views.setTextColor(R.id.notif_restore_button, restoreTextColor)
        views.setOnClickPendingIntent(R.id.notif_restore_button, restorePendingIntent)
        return views
    }

    private fun expandedPillSlots(): List<PillSlot> = listOf(
        PillSlot(R.id.notif_pill_0, R.id.notif_pill_icon_0, R.id.notif_pill_label_0),
        PillSlot(R.id.notif_pill_1, R.id.notif_pill_icon_1, R.id.notif_pill_label_1),
        PillSlot(R.id.notif_pill_2, R.id.notif_pill_icon_2, R.id.notif_pill_label_2),
        PillSlot(R.id.notif_pill_3, R.id.notif_pill_icon_3, R.id.notif_pill_label_3),
        PillSlot(R.id.notif_pill_4, R.id.notif_pill_icon_4, R.id.notif_pill_label_4),
        PillSlot(R.id.notif_pill_5, R.id.notif_pill_icon_5, R.id.notif_pill_label_5)
    )

    @Suppress("LongParameterList")
    private fun bindExpandedPillSlot(
        views: RemoteViews,
        slot: PillSlot,
        index: Int,
        apps: List<ResolvedTargetApp>,
        visibleAppCount: Int,
        hasOverflow: Boolean,
        isLastSlot: Boolean,
        pillBgRes: Int,
        primaryInk: Int
    ) {
        when {
            index < visibleAppCount -> {
                val app = apps[index]
                views.setViewVisibility(slot.containerId, View.VISIBLE)
                views.setInt(slot.containerId, "setBackgroundResource", pillBgRes)
                views.setTextViewText(slot.labelId, app.label)
                views.setTextColor(slot.labelId, primaryInk)
                val iconBitmap = loadRoundedAppIcon(app.packageName)
                if (iconBitmap != null) {
                    views.setViewVisibility(slot.iconId, View.VISIBLE)
                    views.setImageViewBitmap(slot.iconId, iconBitmap)
                } else {
                    views.setViewVisibility(slot.iconId, View.GONE)
                }
            }

            hasOverflow && isLastSlot -> {
                val extraCount = apps.size - visibleAppCount
                views.setViewVisibility(slot.containerId, View.VISIBLE)
                views.setInt(slot.containerId, "setBackgroundResource", pillBgRes)
                views.setViewVisibility(slot.iconId, View.GONE)
                views.setTextViewText(
                    slot.labelId,
                    resources.getQuantityString(R.plurals.vpn_notification_more_apps, extraCount, extraCount)
                )
                views.setTextColor(slot.labelId, primaryInk)
            }

            else -> views.setViewVisibility(slot.containerId, View.GONE)
        }
    }

    private fun buildIsolatedAppsSummary(apps: List<ResolvedTargetApp>): String = when (apps.size) {
        0 -> getString(R.string.vpn_notification_desc_generic)

        1 -> getString(R.string.vpn_notification_desc_single, apps.first().label)

        else -> getString(
            R.string.vpn_notification_desc_multiple,
            apps.first().label,
            apps.size - 1
        )
    }

    private fun loadRoundedAppIcon(pkg: String): Bitmap? = runCatching {
        val raw = packageManager.getApplicationIcon(pkg).toBitmap(ICON_BITMAP_PX, ICON_BITMAP_PX)
        val output = Bitmap.createBitmap(ICON_BITMAP_PX, ICON_BITMAP_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = Rect(0, 0, ICON_BITMAP_PX, ICON_BITMAP_PX)
        val rectF = RectF(rect)
        canvas.drawRoundRect(rectF, ICON_CORNER_RADIUS_PX, ICON_CORNER_RADIUS_PX, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(raw, rect, rect, paint)
        output
    }.getOrNull()

    private fun resolveAppLabel(pkg: String): String = runCatching {
        val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getApplicationInfo(pkg, 0)
        }
        packageManager.getApplicationLabel(appInfo).toString().takeIf { it.isNotBlank() } ?: pkg
    }.getOrDefault(pkg)

    private data class ResolvedTargetApp(val packageName: String, val label: String)
    private data class PillSlot(val containerId: Int, val iconId: Int, val labelId: Int)

    companion object {
        const val ACTION_START = "com.arrazyfathan.pocketrig.action.START_OFFLINE_VPN"
        const val ACTION_STOP = "com.arrazyfathan.pocketrig.action.STOP_OFFLINE_VPN"
        const val ACTION_REFRESH_NOTIFICATION = "com.arrazyfathan.pocketrig.action.REFRESH_OFFLINE_VPN_NOTIFICATION"
        const val EXTRA_TARGET_PACKAGES = "extra_target_packages"

        private const val LEGACY_NOTIFICATION_CHANNEL_ID = "pocket_rig_network_qa"
        private const val NOTIFICATION_CHANNEL_ID = "pocket_rig_network_qa_v2"
        private const val NOTIFICATION_ID = 4104
        private const val REQUEST_CODE_OPEN_APP = 4105
        private const val REQUEST_CODE_RESTORE_ONLINE = 4106
        private const val ICON_BITMAP_PX = 64
        private const val ICON_CORNER_RADIUS_PX = 16f

        private const val TUN_MTU = 1500
        private const val MAX_PACKET_SIZE = 32_767
        private const val LOOPBACK_IPV4 = "10.215.173.1"
        private const val ROUTE_IPV4_ALL = "0.0.0.0"
        private const val LOOPBACK_IPV6 = "fd00:1:fd00:1:fd00:1:fd00:1"
        private const val ROUTE_IPV6_ALL = "::"

        @Volatile
        private var liveMode: NetworkSimulationMode = NetworkSimulationMode.OFF

        val currentMode: NetworkSimulationMode
            get() = liveMode

        fun start(context: Context, packages: Set<String>) {
            val intent = Intent(context, RigNetworkGuardVpnService::class.java).apply {
                action = ACTION_START
                putStringArrayListExtra(EXTRA_TARGET_PACKAGES, ArrayList(packages))
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            if (liveMode == NetworkSimulationMode.OFF) return
            val intent = Intent(context, RigNetworkGuardVpnService::class.java).apply {
                action = ACTION_STOP
            }
            try {
                context.startService(intent)
            } catch (_: Exception) {
                // Ignore if service is no longer running
            }
        }

        fun refreshNotification(context: Context) {
            if (!liveMode.isActive) return
            val intent = Intent(context, RigNetworkGuardVpnService::class.java).apply {
                action = ACTION_REFRESH_NOTIFICATION
            }
            try {
                context.startService(intent)
            } catch (_: Exception) {
                // Ignore if service is no longer running
            }
        }
    }
}
