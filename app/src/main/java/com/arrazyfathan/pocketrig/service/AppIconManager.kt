package com.arrazyfathan.pocketrig.service

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme

object AppIconManager {

    fun applyThemeIcon(context: Context, selectedTheme: RigColorTheme) {
        val pm = context.packageManager
        val packageName = context.packageName
        val targetAlias = ComponentName(packageName, selectedTheme.aliasClassName)

        // Enable target alias first so launcher always sees an active entry
        try {
            if (pm.getComponentEnabledSetting(targetAlias) != PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                pm.setComponentEnabledSetting(
                    targetAlias,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
        } catch (_: Exception) {
            // Ignore PackageManager errors on unsupported OEM launchers
        }

        // Disable all other theme aliases
        RigColorTheme.entries.forEach { theme ->
            if (theme == selectedTheme) return@forEach
            val alias = ComponentName(packageName, theme.aliasClassName)
            try {
                val current = pm.getComponentEnabledSetting(alias)
                if (current != PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                    pm.setComponentEnabledSetting(
                        alias,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            } catch (_: Exception) {
                // Ignore PackageManager errors on unsupported OEM launchers
            }
        }
    }
}
