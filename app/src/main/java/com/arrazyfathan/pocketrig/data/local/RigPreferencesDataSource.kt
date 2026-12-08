package com.arrazyfathan.pocketrig.data.local

import android.content.Context
import android.content.SharedPreferences
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffect
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffectsConfig
import com.arrazyfathan.pocketrig.domain.model.RigToastPosition

class RigPreferencesDataSource(context: Context) {

    private val prefs: SharedPreferences =
        context.createDeviceProtectedStorageContext()
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isDarkThemeEnabled: Boolean
        get() = prefs.getBoolean(KEY_DARK_THEME, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK_THEME, value).apply()

    var isDynamicColorEnabled: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC_COLOR, false)
        set(value) = prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, value).apply()

    var colorTheme: RigColorTheme
        get() = RigColorTheme.fromKey(prefs.getString(KEY_COLOR_THEME, RigColorTheme.COBALT.key))
        set(value) = prefs.edit().putString(KEY_COLOR_THEME, value.key).apply()

    var appIconTheme: RigColorTheme
        get() = RigColorTheme.fromKey(prefs.getString(KEY_APP_ICON_THEME, RigColorTheme.COBALT.key))
        set(value) = prefs.edit().putString(KEY_APP_ICON_THEME, value.key).apply()

    var toastPosition: RigToastPosition
        get() = RigToastPosition.fromKey(prefs.getString(KEY_TOAST_POSITION, RigToastPosition.TOP.key))
        set(value) = prefs.edit().putString(KEY_TOAST_POSITION, value.key).apply()

    var surfaceEffects: RigSurfaceEffectsConfig
        get() {
            val defaults = RigSurfaceEffectsConfig.DEFAULT
            return RigSurfaceEffectsConfig(
                topBar = RigSurfaceEffect.fromKey(
                    prefs.getString(KEY_SURFACE_EFFECT_TOP_BAR, defaults.topBar.key),
                    default = defaults.topBar
                ),
                bottomNav = RigSurfaceEffect.fromKey(
                    prefs.getString(KEY_SURFACE_EFFECT_BOTTOM_NAV, defaults.bottomNav.key),
                    default = defaults.bottomNav
                ),
                toast = RigSurfaceEffect.fromKey(
                    prefs.getString(KEY_SURFACE_EFFECT_TOAST, defaults.toast.key),
                    default = defaults.toast
                ),
                cards = RigSurfaceEffect.fromKey(
                    prefs.getString(KEY_SURFACE_EFFECT_CARDS, defaults.cards.key),
                    default = defaults.cards
                )
            )
        }
        set(value) {
            prefs.edit()
                .putString(KEY_SURFACE_EFFECT_TOP_BAR, value.topBar.key)
                .putString(KEY_SURFACE_EFFECT_BOTTOM_NAV, value.bottomNav.key)
                .putString(KEY_SURFACE_EFFECT_TOAST, value.toast.key)
                .putString(KEY_SURFACE_EFFECT_CARDS, value.cards.key)
                .apply()
        }

    var isAutoLockEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_LOCK, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_LOCK, value).apply()

    var targetScale: Float
        get() = prefs.getFloat(KEY_TARGET_SCALE, 0.5f)
        set(value) {
            val editor = prefs.edit()
                .putFloat(KEY_TARGET_SCALE, value)
                .putFloat(KEY_TARGET_WINDOW_SCALE, value)
                .putFloat(KEY_TARGET_TRANSITION_SCALE, value)
                .putFloat(KEY_TARGET_ANIMATOR_SCALE, value)
            if (value <= 1.0f) {
                editor.putFloat(KEY_DAILY_SCALE, value)
            }
            editor.apply()
        }

    var dailyPreferredScale: Float
        get() = prefs.getFloat(KEY_DAILY_SCALE, 0.5f)
        set(value) = prefs.edit().putFloat(KEY_DAILY_SCALE, value).apply()

    var isPerChannelScaleEnabled: Boolean
        get() = prefs.getBoolean(KEY_PER_CHANNEL_ENABLED, false)
        set(value) {
            val uniform = targetScale
            val editor = prefs.edit().putBoolean(KEY_PER_CHANNEL_ENABLED, value)
            if (!value) {
                editor
                    .putFloat(KEY_TARGET_WINDOW_SCALE, uniform)
                    .putFloat(KEY_TARGET_TRANSITION_SCALE, uniform)
                    .putFloat(KEY_TARGET_ANIMATOR_SCALE, uniform)
            }
            editor.apply()
        }

    var targetWindowScale: Float
        get() = prefs.getFloat(KEY_TARGET_WINDOW_SCALE, targetScale)
        set(value) = prefs.edit().putFloat(KEY_TARGET_WINDOW_SCALE, value).apply()

    var targetTransitionScale: Float
        get() = prefs.getFloat(KEY_TARGET_TRANSITION_SCALE, targetScale)
        set(value) = prefs.edit().putFloat(KEY_TARGET_TRANSITION_SCALE, value).apply()

    var targetAnimatorScale: Float
        get() = prefs.getFloat(KEY_TARGET_ANIMATOR_SCALE, targetScale)
        set(value) = prefs.edit().putFloat(KEY_TARGET_ANIMATOR_SCALE, value).apply()

    fun setChannelScales(window: Float, transition: Float, animator: Float) {
        prefs.edit()
            .putBoolean(KEY_PER_CHANNEL_ENABLED, true)
            .putFloat(KEY_TARGET_WINDOW_SCALE, window)
            .putFloat(KEY_TARGET_TRANSITION_SCALE, transition)
            .putFloat(KEY_TARGET_ANIMATOR_SCALE, animator)
            .apply()
    }

    var isRestoreAdbEnabled: Boolean
        get() = prefs.getBoolean(KEY_RESTORE_ADB, true)
        set(value) = prefs.edit().putBoolean(KEY_RESTORE_ADB, value).apply()

    var isAutoStayAwakeEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_STAY_AWAKE, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_STAY_AWAKE, value).apply()

    var isRevertOnUsbUnplugEnabled: Boolean
        get() = prefs.getBoolean(KEY_REVERT_ON_USB_UNPLUG, false)
        set(value) = prefs.edit().putBoolean(KEY_REVERT_ON_USB_UNPLUG, value).apply()

    var autoRevertMinutes: Int
        get() = prefs.getInt(KEY_AUTO_REVERT_MINUTES, 0)
        set(value) = prefs.edit().putInt(KEY_AUTO_REVERT_MINUTES, value).apply()

    var autoRevertDeadlineMillis: Long
        get() = prefs.getLong(KEY_AUTO_REVERT_DEADLINE, 0L)
        set(value) = prefs.edit().putLong(KEY_AUTO_REVERT_DEADLINE, value).apply()

    var dismissedUpdateVersion: String?
        get() = prefs.getString(KEY_DISMISSED_UPDATE_VERSION, null)
        set(value) = prefs.edit().putString(KEY_DISMISSED_UPDATE_VERSION, value).apply()

    var targetNetworkPackages: Set<String>
        get() = prefs.getStringSet(KEY_TARGET_NETWORK_PACKAGES, emptySet())
            ?.filter { it.isNotBlank() }
            ?.toSet()
            .orEmpty()
        set(value) = prefs.edit()
            .putStringSet(KEY_TARGET_NETWORK_PACKAGES, value.filter { it.isNotBlank() }.toSet())
            .apply()

    var recentNetworkPackages: List<String>
        get() = prefs.getString(KEY_RECENT_NETWORK_PACKAGES, "")
            .orEmpty()
            .split(RECENT_PACKAGES_DELIMITER)
            .filter { it.isNotBlank() }
        set(value) {
            val normalized = value
                .filter { it.isNotBlank() }
                .distinct()
                .take(MAX_RECENT_NETWORK_PACKAGES)
            prefs.edit()
                .putString(KEY_RECENT_NETWORK_PACKAGES, normalized.joinToString(RECENT_PACKAGES_DELIMITER))
                .apply()
        }

    fun recordRecentNetworkPackages(packages: Collection<String>) {
        if (packages.isEmpty()) return
        val merged = buildList {
            addAll(packages.filter { it.isNotBlank() })
            addAll(recentNetworkPackages)
        }
        recentNetworkPackages = merged
    }

    companion object {
        private const val PREFS_NAME = "pocket_rig_prefs"
        private const val KEY_AUTO_LOCK = "auto_lock_enabled"
        private const val KEY_TARGET_SCALE = "target_scale"
        private const val KEY_DAILY_SCALE = "daily_preferred_scale"
        private const val KEY_PER_CHANNEL_ENABLED = "per_channel_scale_enabled"
        private const val KEY_TARGET_WINDOW_SCALE = "target_window_scale"
        private const val KEY_TARGET_TRANSITION_SCALE = "target_transition_scale"
        private const val KEY_TARGET_ANIMATOR_SCALE = "target_animator_scale"
        private const val KEY_RESTORE_ADB = "restore_adb_with_dev"
        private const val KEY_AUTO_STAY_AWAKE = "auto_stay_awake_with_dev"
        private const val KEY_REVERT_ON_USB_UNPLUG = "revert_on_usb_unplug"
        private const val KEY_DARK_THEME = "dark_theme_enabled"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color_enabled"
        private const val KEY_COLOR_THEME = "color_theme"
        private const val KEY_APP_ICON_THEME = "app_icon_theme"
        private const val KEY_TOAST_POSITION = "toast_position"
        private const val KEY_SURFACE_EFFECT_TOP_BAR = "surface_effect_top_bar"
        private const val KEY_SURFACE_EFFECT_BOTTOM_NAV = "surface_effect_bottom_nav"
        private const val KEY_SURFACE_EFFECT_TOAST = "surface_effect_toast"
        private const val KEY_SURFACE_EFFECT_CARDS = "surface_effect_cards"
        private const val KEY_AUTO_REVERT_MINUTES = "auto_revert_minutes"
        private const val KEY_AUTO_REVERT_DEADLINE = "auto_revert_deadline_ms"
        private const val KEY_DISMISSED_UPDATE_VERSION = "dismissed_update_version"
        private const val KEY_TARGET_NETWORK_PACKAGES = "target_network_packages"
        private const val KEY_RECENT_NETWORK_PACKAGES = "recent_network_packages"
        private const val RECENT_PACKAGES_DELIMITER = ","
        private const val MAX_RECENT_NETWORK_PACKAGES = 8
    }
}
