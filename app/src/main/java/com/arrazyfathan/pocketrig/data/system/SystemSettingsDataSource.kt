package com.arrazyfathan.pocketrig.data.system

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.ConnectivityManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import com.arrazyfathan.pocketrig.domain.model.RigColorVisionMode
import java.net.Inet4Address
import kotlin.math.abs
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class SystemSettingsDataSource(private val context: Context) {

    private val contentResolver get() = context.contentResolver

    fun hasSecureSettingsPermission(): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    fun hasWriteSettingsPermission(): Boolean = runCatching { Settings.System.canWrite(context) }.getOrDefault(false)

    fun observeSettingChanges(): Flow<Unit> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                trySend(Unit)
            }
        }
        contentResolver.registerContentObserver(Settings.Global.CONTENT_URI, true, observer)
        contentResolver.registerContentObserver(Settings.Secure.CONTENT_URI, true, observer)
        contentResolver.registerContentObserver(Settings.System.CONTENT_URI, true, observer)
        awaitClose {
            contentResolver.unregisterContentObserver(observer)
        }
    }

    var isDevOptionsEnabled: Boolean
        get() = runCatching {
            Settings.Global.getInt(
                contentResolver,
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                0
            ) == 1
        }.getOrDefault(false)
        set(value) {
            if (hasSecureSettingsPermission()) {
                try {
                    Settings.Global.putInt(
                        contentResolver,
                        Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                        if (value) 1 else 0
                    )
                } catch (_: Exception) {
                    // Ignore security/platform write failures
                }
            }
        }

    var isUsbDebuggingEnabled: Boolean
        get() = runCatching {
            Settings.Global.getInt(contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
        }.getOrDefault(false)
        set(value) {
            if (hasSecureSettingsPermission()) {
                try {
                    Settings.Global.putInt(
                        contentResolver,
                        Settings.Global.ADB_ENABLED,
                        if (value) 1 else 0
                    )
                } catch (_: Exception) {
                    // Ignore security/platform write failures
                }
            }
        }

    var isWirelessDebuggingEnabled: Boolean
        get() = runCatching {
            Settings.Global.getInt(contentResolver, ADB_WIFI_ENABLED, 0) == 1
        }.getOrDefault(false)
        set(value) {
            if (hasSecureSettingsPermission()) {
                try {
                    Settings.Global.putInt(
                        contentResolver,
                        ADB_WIFI_ENABLED,
                        if (value) 1 else 0
                    )
                } catch (_: Exception) {
                    // Ignore security/platform write failures
                }
            }
        }

    var isStayAwakeOnChargeEnabled: Boolean
        get() = runCatching {
            Settings.Global.getInt(
                contentResolver,
                Settings.Global.STAY_ON_WHILE_PLUGGED_IN,
                0
            ) != 0
        }.getOrDefault(false)
        set(value) {
            if (hasSecureSettingsPermission()) {
                try {
                    Settings.Global.putInt(
                        contentResolver,
                        Settings.Global.STAY_ON_WHILE_PLUGGED_IN,
                        if (value) PLUGGED_USB_AC else 0
                    )
                } catch (_: Exception) {
                    // Ignore security/platform write failures
                }
            }
        }

    var isShowTapsEnabled: Boolean
        get() = runCatching {
            Settings.System.getInt(contentResolver, KEY_SHOW_TOUCHES, 0) == 1
        }.getOrDefault(false)
        set(value) {
            writeSystemInt(KEY_SHOW_TOUCHES, if (value) 1 else 0)
        }

    var isPointerLocationEnabled: Boolean
        get() = runCatching {
            Settings.System.getInt(contentResolver, KEY_POINTER_LOCATION, 0) == 1
        }.getOrDefault(false)
        set(value) {
            writeSystemInt(KEY_POINTER_LOCATION, if (value) 1 else 0)
        }

    var isForceRtlEnabled: Boolean
        get() = runCatching {
            Settings.Global.getInt(contentResolver, KEY_FORCE_RTL, 0) == 1
        }.getOrDefault(false)
        set(value) {
            writeForceRtl(value)
        }

    var isDontKeepActivitiesEnabled: Boolean
        get() = runCatching {
            Settings.Global.getInt(contentResolver, Settings.Global.ALWAYS_FINISH_ACTIVITIES, 0) == 1
        }.getOrDefault(false)
        set(value) {
            writeDontKeepActivities(value)
        }

    var isShowBackgroundAnrsEnabled: Boolean
        get() = runCatching {
            Settings.Secure.getInt(contentResolver, KEY_ANR_SHOW_BACKGROUND, 0) == 1
        }.getOrDefault(false)
        set(value) {
            writeShowBackgroundAnrs(value)
        }

    var colorVisionMode: RigColorVisionMode
        get() {
            val enabled = runCatching {
                Settings.Secure.getInt(contentResolver, KEY_DALTONIZER_ENABLED, 0) == 1
            }.getOrDefault(false)
            val code = runCatching {
                Settings.Secure.getInt(contentResolver, KEY_DALTONIZER_MODE, -1)
            }.getOrDefault(-1)
            return RigColorVisionMode.fromSystemSettings(enabled = enabled, code = code)
        }
        set(value) {
            writeColorVisionMode(value)
        }

    var isHighContrastTextEnabled: Boolean
        get() = runCatching {
            Settings.Secure.getInt(contentResolver, KEY_HIGH_TEXT_CONTRAST, 0) == 1
        }.getOrDefault(false)
        set(value) {
            writeHighContrastText(value)
        }

    var isBoldTextEnabled: Boolean
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                Settings.Secure.getInt(contentResolver, KEY_FONT_WEIGHT_ADJUSTMENT, 0) > 0
            }.getOrDefault(false)
        } else {
            false
        }
        set(value) {
            writeBoldText(value)
        }

    var fontScale: Float
        get() = runCatching {
            Settings.System.getFloat(contentResolver, Settings.System.FONT_SCALE, 1.0f)
        }.getOrDefault(1.0f)
        set(value) {
            writeSystemFloat(Settings.System.FONT_SCALE, value)
        }

    fun writeShowTaps(enabled: Boolean): Boolean = writeSystemInt(KEY_SHOW_TOUCHES, if (enabled) 1 else 0)

    fun writePointerLocation(enabled: Boolean): Boolean = writeSystemInt(KEY_POINTER_LOCATION, if (enabled) 1 else 0)

    fun writeForceRtl(enabled: Boolean): Boolean {
        val intVal = if (enabled) 1 else 0
        var written = false
        if (hasSecureSettingsPermission()) {
            written = runCatching {
                Settings.Global.putInt(contentResolver, KEY_FORCE_RTL, intVal)
            }.getOrDefault(false)
        }
        // Also update runtime system property via root if available so layout flips immediately
        runRootCommand("setprop $KEY_FORCE_RTL $intVal")
        return written
    }

    fun writeDontKeepActivities(enabled: Boolean): Boolean {
        if (!hasSecureSettingsPermission()) return false
        return try {
            Settings.Global.putInt(
                contentResolver,
                Settings.Global.ALWAYS_FINISH_ACTIVITIES,
                if (enabled) 1 else 0
            )
        } catch (_: Exception) {
            false
        }
    }

    fun writeShowBackgroundAnrs(enabled: Boolean): Boolean {
        if (!hasSecureSettingsPermission()) return false
        return try {
            Settings.Secure.putInt(
                contentResolver,
                KEY_ANR_SHOW_BACKGROUND,
                if (enabled) 1 else 0
            )
        } catch (_: Exception) {
            false
        }
    }

    fun writeColorVisionMode(mode: RigColorVisionMode): Boolean {
        if (!hasSecureSettingsPermission()) return false
        return try {
            val code = mode.daltonizerCode
            if (code == null) {
                Settings.Secure.putInt(contentResolver, KEY_DALTONIZER_ENABLED, 0)
            } else {
                val wroteMode = Settings.Secure.putInt(contentResolver, KEY_DALTONIZER_MODE, code)
                val wroteEnabled = Settings.Secure.putInt(contentResolver, KEY_DALTONIZER_ENABLED, 1)
                wroteMode && wroteEnabled
            }
        } catch (_: Exception) {
            false
        }
    }

    fun writeHighContrastText(enabled: Boolean): Boolean {
        if (!hasSecureSettingsPermission()) return false
        return try {
            Settings.Secure.putInt(
                contentResolver,
                KEY_HIGH_TEXT_CONTRAST,
                if (enabled) 1 else 0
            )
        } catch (_: Exception) {
            false
        }
    }

    fun writeBoldText(enabled: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !hasSecureSettingsPermission()) return false
        return try {
            Settings.Secure.putInt(
                contentResolver,
                KEY_FONT_WEIGHT_ADJUSTMENT,
                if (enabled) BOLD_FONT_WEIGHT_ADJUSTMENT else 0
            )
        } catch (_: Exception) {
            false
        }
    }

    fun writeFontScale(scale: Float): Boolean = writeSystemFloat(Settings.System.FONT_SCALE, scale)

    private fun writeSystemInt(key: String, value: Int): Boolean {
        if (hasWriteSettingsPermission()) {
            val wroteDirect = runCatching {
                Settings.System.putInt(contentResolver, key, value)
            }.getOrDefault(false)
            if (wroteDirect &&
                runCatching { Settings.System.getInt(contentResolver, key, -1) == value }.getOrDefault(false)
            ) {
                return true
            }
        }
        // Fallback for Android 10+ protected system keys (show_touches / pointer_location) via Root
        if (runRootCommand("settings put system $key $value")) {
            return runCatching { Settings.System.getInt(contentResolver, key, -1) == value }.getOrDefault(true)
        }
        return false
    }

    private fun writeSystemFloat(key: String, value: Float): Boolean {
        if (hasWriteSettingsPermission()) {
            val wroteDirect = runCatching {
                Settings.System.putFloat(contentResolver, key, value)
            }.getOrDefault(false)
            if (wroteDirect) return true
        }
        return runRootCommand("settings put system $key $value")
    }

    private fun runRootCommand(command: String): Boolean = runCatching {
        val process = ProcessBuilder("su", "-c", command)
            .redirectErrorStream(true)
            .start()
        process.waitFor() == 0
    }.getOrDefault(false)

    val windowAnimationScale: Float
        get() = runCatching {
            Settings.Global.getFloat(
                contentResolver,
                Settings.Global.WINDOW_ANIMATION_SCALE,
                1.0f
            )
        }.getOrDefault(1.0f)

    val transitionAnimationScale: Float
        get() = runCatching {
            Settings.Global.getFloat(
                contentResolver,
                Settings.Global.TRANSITION_ANIMATION_SCALE,
                1.0f
            )
        }.getOrDefault(1.0f)

    val animatorDurationScale: Float
        get() = runCatching {
            Settings.Global.getFloat(
                contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
            )
        }.getOrDefault(1.0f)

    fun writeAnimationScales(windowTarget: Float, transitionTarget: Float, animatorTarget: Float): Boolean {
        if (!hasSecureSettingsPermission()) return false
        val desired = listOf(
            Settings.Global.WINDOW_ANIMATION_SCALE to windowTarget,
            Settings.Global.TRANSITION_ANIMATION_SCALE to transitionTarget,
            Settings.Global.ANIMATOR_DURATION_SCALE to animatorTarget
        )
        var changed = false
        for ([key, target] in desired) {
            try {
                val current = Settings.Global.getFloat(contentResolver, key, -1f)
                if (abs(current - target) > 0.001f) {
                    Settings.Global.putFloat(contentResolver, key, target)
                    changed = true
                }
            } catch (_: Exception) {
                // Ignore individual channel write failures
            }
        }
        return changed
    }

    fun getLocalWifiIpAddress(): String? = runCatching {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return null
        val activeNetwork = cm.activeNetwork ?: return null
        val linkProps = cm.getLinkProperties(activeNetwork) ?: return null
        linkProps.linkAddresses
            .map { it.address }
            .firstOrNull { it is Inet4Address && !it.isLoopbackAddress }
            ?.hostAddress
    }.getOrNull()

    companion object {
        const val ADB_WIFI_ENABLED = "adb_wifi_enabled"
        const val KEY_SHOW_TOUCHES = "show_touches"
        const val KEY_POINTER_LOCATION = "pointer_location"
        const val KEY_FORCE_RTL = "debug.force_rtl"
        const val KEY_ANR_SHOW_BACKGROUND = "anr_show_background"
        const val KEY_DALTONIZER_ENABLED = "accessibility_display_daltonizer_enabled"
        const val KEY_DALTONIZER_MODE = "accessibility_display_daltonizer"
        const val KEY_HIGH_TEXT_CONTRAST = "high_text_contrast_enabled"
        const val KEY_FONT_WEIGHT_ADJUSTMENT = "font_weight_adjustment"

        private const val BOLD_FONT_WEIGHT_ADJUSTMENT = 300
        private const val PLUGGED_USB_AC =
            BatteryManager.BATTERY_PLUGGED_AC or BatteryManager.BATTERY_PLUGGED_USB
    }
}
