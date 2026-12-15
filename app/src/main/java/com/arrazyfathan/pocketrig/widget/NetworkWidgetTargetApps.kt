package com.arrazyfathan.pocketrig.widget

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.os.Build
import android.view.WindowManager
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlin.math.max
import kotlin.math.sqrt

internal const val MAX_WIDGET_APP_ICONS = 4
private const val TARGET_ICON_SIZE_PX = 48
private const val MIN_ICON_SIZE_PX = 24
private const val BYTES_PER_ARGB_PIXEL = 4L
private const val ICON_CORNER_RATIO = 0.25f
private const val MEMORY_CAP_MULTIPLIER = 6L
private const val ICON_BUDGET_DIVISOR = 4L

internal data class NetworkWidgetTargetApp(val packageName: String, val label: String, val iconBitmap: Bitmap?)

internal data class NetworkWidgetTargetsSummary(
    val labels: List<String> = emptyList(),
    val icons: List<NetworkWidgetTargetApp> = emptyList(),
    val totalCount: Int = 0
) {
    val firstLabel: String?
        get() = labels.firstOrNull()
}

internal fun computeTargetOverflowCount(totalCount: Int, visibleIconSlots: Int): Int =
    (totalCount - visibleIconSlots.coerceAtLeast(0)).coerceAtLeast(0)

internal fun calculateWidgetMemoryCapBytes(context: Context): Long {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val bounds = runCatching {
            context.getSystemService(WindowManager::class.java)?.currentWindowMetrics?.bounds
        }.getOrNull()
        if (bounds != null && bounds.width() > 0 && bounds.height() > 0) {
            return MEMORY_CAP_MULTIPLIER * bounds.width().toLong() * bounds.height().toLong()
        }
    }
    val dm = context.resources.displayMetrics
    val width = max(1, dm.widthPixels).toLong()
    val height = max(1, dm.heightPixels).toLong()
    return MEMORY_CAP_MULTIPLIER * width * height
}

internal fun resolveSafeWidgetIconSizePx(memoryCapBytes: Long, maxIcons: Int): Int {
    val safeSlots = max(1, maxIcons).toLong()
    val perIconBudget = (memoryCapBytes / ICON_BUDGET_DIVISOR) / safeSlots
    val maxSide = sqrt((perIconBudget / BYTES_PER_ARGB_PIXEL).coerceAtLeast(1L).toDouble()).toInt()
    return TARGET_ICON_SIZE_PX.coerceAtMost(maxSide.coerceAtLeast(MIN_ICON_SIZE_PX))
}

internal fun resolveNetworkWidgetTargetApps(
    context: Context,
    packages: Set<String>,
    maxIcons: Int = MAX_WIDGET_APP_ICONS
): NetworkWidgetTargetsSummary {
    if (packages.isEmpty()) return NetworkWidgetTargetsSummary()

    val pm = context.packageManager
    val sorted = packages
        .map { pkg -> pkg to resolveTargetAppLabel(pm, pkg) }
        .sortedBy { (_, label) -> label.lowercase() }

    val iconSizePx = resolveSafeWidgetIconSizePx(
        memoryCapBytes = calculateWidgetMemoryCapBytes(context),
        maxIcons = maxIcons
    )

    val visibleApps = sorted.take(maxIcons).map { (pkg, label) ->
        NetworkWidgetTargetApp(
            packageName = pkg,
            label = label,
            iconBitmap = loadRoundedWidgetAppIcon(pm, pkg, iconSizePx)
        )
    }

    return NetworkWidgetTargetsSummary(
        labels = sorted.map { (_, label) -> label },
        icons = visibleApps,
        totalCount = sorted.size
    )
}

private fun resolveTargetAppLabel(pm: PackageManager, packageName: String): String = runCatching {
    val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0L))
    } else {
        @Suppress("DEPRECATION")
        pm.getApplicationInfo(packageName, 0)
    }
    pm.getApplicationLabel(appInfo).toString().takeIf { it.isNotBlank() } ?: packageName
}.getOrDefault(packageName)

private fun loadRoundedWidgetAppIcon(pm: PackageManager, packageName: String, sizePx: Int): Bitmap? = runCatching {
    val raw = pm.getApplicationIcon(packageName).toBitmap(sizePx, sizePx)
    val output = createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(output)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val rect = Rect(0, 0, sizePx, sizePx)
    val rectF = RectF(rect)
    val cornerRadius = sizePx * ICON_CORNER_RATIO
    canvas.drawRoundRect(rectF, cornerRadius, cornerRadius, paint)
    paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
    canvas.drawBitmap(raw, rect, rect, paint)
    output
}.getOrNull()
