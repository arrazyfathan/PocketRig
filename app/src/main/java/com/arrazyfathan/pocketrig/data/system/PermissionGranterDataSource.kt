package com.arrazyfathan.pocketrig.data.system

import android.content.Context
import com.arrazyfathan.pocketrig.domain.model.PermissionGrantResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PermissionGranterDataSource(private val context: Context, private val systemSettings: SystemSettingsDataSource) {
    fun isShizukuInstalled(): Boolean = runCatching {
        context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
        true
    }.getOrDefault(false)

    suspend fun attemptSelfGrant(): PermissionGrantResult = withContext(Dispatchers.IO) {
        if (systemSettings.hasSecureSettingsPermission()) {
            return@withContext PermissionGrantResult.ALREADY_GRANTED
        }

        val grantCmd = "pm grant ${context.packageName} android.permission.WRITE_SECURE_SETTINGS"

        // 1. Try Root (su -c)
        try {
            val process = ProcessBuilder("su", "-c", grantCmd)
                .redirectErrorStream(true)
                .start()
            val exitCode = process.waitFor()
            if (exitCode == 0 && systemSettings.hasSecureSettingsPermission()) {
                return@withContext PermissionGrantResult.GRANTED_VIA_ROOT
            }
        } catch (_: Exception) {
            // Root binary unavailable or denied
        }

        // 2. Try local shell
        try {
            val process = ProcessBuilder("sh", "-c", grantCmd)
                .redirectErrorStream(true)
                .start()
            val exitCode = process.waitFor()
            if (exitCode == 0 && systemSettings.hasSecureSettingsPermission()) {
                return@withContext PermissionGrantResult.GRANTED_VIA_SHELL
            }
        } catch (_: Exception) {
            // Local shell lacks grant privilege
        }

        if (isShizukuInstalled()) {
            return@withContext PermissionGrantResult.SHIZUKU_DETECTED
        }

        PermissionGrantResult.ROOT_UNAVAILABLE
    }

    companion object {
        private const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
    }
}
