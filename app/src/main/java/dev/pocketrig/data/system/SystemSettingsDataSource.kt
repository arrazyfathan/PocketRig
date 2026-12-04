package dev.pocketrig.data.system

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.ConnectivityManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.net.Inet4Address
import kotlin.math.abs

class SystemSettingsDataSource(private val context: Context) {

    private val contentResolver get() = context.contentResolver

    fun hasSecureSettingsPermission(): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    fun observeSettingChanges(): Flow<Unit> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                trySend(Unit)
            }
        }
        contentResolver.registerContentObserver(Settings.Global.CONTENT_URI, true, observer)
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
                0,
            ) == 1
        }.getOrDefault(false)
        set(value) {
            if (hasSecureSettingsPermission()) {
                runCatching {
                    Settings.Global.putInt(
                        contentResolver,
                        Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                        if (value) 1 else 0,
                    )
                }
            }
        }

    var isUsbDebuggingEnabled: Boolean
        get() = runCatching {
            Settings.Global.getInt(contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
        }.getOrDefault(false)
        set(value) {
            if (hasSecureSettingsPermission()) {
                runCatching {
                    Settings.Global.putInt(
                        contentResolver,
                        Settings.Global.ADB_ENABLED,
                        if (value) 1 else 0,
                    )
                }
            }
        }

    var isWirelessDebuggingEnabled: Boolean
        get() = runCatching {
            Settings.Global.getInt(contentResolver, ADB_WIFI_ENABLED, 0) == 1
        }.getOrDefault(false)
        set(value) {
            if (hasSecureSettingsPermission()) {
                runCatching {
                    Settings.Global.putInt(
                        contentResolver,
                        ADB_WIFI_ENABLED,
                        if (value) 1 else 0,
                    )
                }
            }
        }

    var isStayAwakeOnChargeEnabled: Boolean
        get() = runCatching {
            Settings.Global.getInt(
                contentResolver,
                Settings.Global.STAY_ON_WHILE_PLUGGED_IN,
                0,
            ) != 0
        }.getOrDefault(false)
        set(value) {
            if (hasSecureSettingsPermission()) {
                runCatching {
                    Settings.Global.putInt(
                        contentResolver,
                        Settings.Global.STAY_ON_WHILE_PLUGGED_IN,
                        if (value) PLUGGED_USB_AC else 0,
                    )
                }
            }
        }

    var isShowTapsEnabled: Boolean
        get() = runCatching {
            Settings.System.getInt(contentResolver, KEY_SHOW_TOUCHES, 0) == 1
        }.getOrDefault(false)
        set(value) {
            if (hasSecureSettingsPermission()) {
                runCatching {
                    Settings.System.putInt(contentResolver, KEY_SHOW_TOUCHES, if (value) 1 else 0)
                }
            }
        }

    var isPointerLocationEnabled: Boolean
        get() = runCatching {
            Settings.System.getInt(contentResolver, KEY_POINTER_LOCATION, 0) == 1
        }.getOrDefault(false)
        set(value) {
            if (hasSecureSettingsPermission()) {
                runCatching {
                    Settings.System.putInt(
                        contentResolver,
                        KEY_POINTER_LOCATION,
                        if (value) 1 else 0,
                    )
                }
            }
        }

    var isForceRtlEnabled: Boolean
        get() = runCatching {
            Settings.Global.getInt(contentResolver, KEY_FORCE_RTL, 0) == 1
        }.getOrDefault(false)
        set(value) {
            if (hasSecureSettingsPermission()) {
                runCatching {
                    Settings.Global.putInt(contentResolver, KEY_FORCE_RTL, if (value) 1 else 0)
                }
            }
        }

    var fontScale: Float
        get() = runCatching {
            Settings.System.getFloat(contentResolver, Settings.System.FONT_SCALE, 1.0f)
        }.getOrDefault(1.0f)
        set(value) {
            if (hasSecureSettingsPermission()) {
                runCatching {
                    Settings.System.putFloat(contentResolver, Settings.System.FONT_SCALE, value)
                }
            }
        }

    val windowAnimationScale: Float
        get() = runCatching {
            Settings.Global.getFloat(
                contentResolver,
                Settings.Global.WINDOW_ANIMATION_SCALE,
                1.0f,
            )
        }.getOrDefault(1.0f)

    val transitionAnimationScale: Float
        get() = runCatching {
            Settings.Global.getFloat(
                contentResolver,
                Settings.Global.TRANSITION_ANIMATION_SCALE,
                1.0f,
            )
        }.getOrDefault(1.0f)

    val animatorDurationScale: Float
        get() = runCatching {
            Settings.Global.getFloat(
                contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f,
            )
        }.getOrDefault(1.0f)

    fun writeAnimationScales(
        windowTarget: Float,
        transitionTarget: Float,
        animatorTarget: Float,
    ): Boolean {
        if (!hasSecureSettingsPermission()) return false
        val desired = listOf(
            Settings.Global.WINDOW_ANIMATION_SCALE to windowTarget,
            Settings.Global.TRANSITION_ANIMATION_SCALE to transitionTarget,
            Settings.Global.ANIMATOR_DURATION_SCALE to animatorTarget,
        )
        var changed = false
        for ((key, target) in desired) {
            runCatching {
                val current = Settings.Global.getFloat(contentResolver, key, -1f)
                if (abs(current - target) > 0.001f) {
                    Settings.Global.putFloat(contentResolver, key, target)
                    changed = true
                }
            }
        }
        return changed
    }

    fun getLocalWifiIpAddress(): String? =
        runCatching {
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

        private const val PLUGGED_USB_AC =
            BatteryManager.BATTERY_PLUGGED_AC or BatteryManager.BATTERY_PLUGGED_USB
    }
}
