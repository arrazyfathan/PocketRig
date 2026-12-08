package com.arrazyfathan.pocketrig.presentation.util

import android.app.Activity
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import com.arrazyfathan.pocketrig.domain.model.DeviceTelemetry

@Suppress("DEPRECATION") // WindowManager.defaultDisplay is the activity display on API 26–29.
internal fun Activity.readDeviceTelemetry(): DeviceTelemetry {
    val configuration = resources.configuration
    val activityDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        display
    } else {
        windowManager.defaultDisplay
    }
    val activeDisplay = activityDisplay
        ?: getSystemService(DisplayManager::class.java)?.getDisplay(Display.DEFAULT_DISPLAY)
    val manufacturer = Build.MANUFACTURER
    val model = Build.MODEL
    val deviceModel = if (model.equals(manufacturer, ignoreCase = true) ||
        model.startsWith("$manufacturer ", ignoreCase = true)
    ) {
        model
    } else {
        "$manufacturer $model".trim()
    }

    return DeviceTelemetry(
        deviceModel = deviceModel,
        androidRelease = Build.VERSION.RELEASE,
        apiLevel = Build.VERSION.SDK_INT,
        widthDp = configuration.screenWidthDp,
        heightDp = configuration.screenHeightDp,
        smallestWidthDp = configuration.smallestScreenWidthDp,
        densityDpi = resources.displayMetrics.densityDpi,
        refreshRateHz = activeDisplay?.refreshRate?.takeIf { it.isFinite() && it > 0f }
    )
}
