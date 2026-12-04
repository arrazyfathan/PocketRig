package com.arrazyfathan.pocketrig.data.system

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PermissionGranterDataSource(
    private val context: Context,
    private val systemSettings: SystemSettingsDataSource,
) {
    fun isShizukuInstalled(): Boolean =
        runCatching {
            context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
            true
        }.getOrDefault(false)

    suspend fun attemptSelfGrant(): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            if (systemSettings.hasSecureSettingsPermission()) {
                return@withContext true to "WRITE_SECURE_SETTINGS is already granted!"
            }

            val grantCmd = "pm grant ${context.packageName} android.permission.WRITE_SECURE_SETTINGS"

            // 1. Try Root (su -c)
            runCatching {
                val process = ProcessBuilder("su", "-c", grantCmd)
                    .redirectErrorStream(true)
                    .start()
                val exitCode = process.waitFor()
                if (exitCode == 0 && systemSettings.hasSecureSettingsPermission()) {
                    return@withContext true to "Granted WRITE_SECURE_SETTINGS via Root (su)"
                }
            }

            // 2. Try local shell
            runCatching {
                val process = ProcessBuilder("sh", "-c", grantCmd)
                    .redirectErrorStream(true)
                    .start()
                val exitCode = process.waitFor()
                if (exitCode == 0 && systemSettings.hasSecureSettingsPermission()) {
                    return@withContext true to "Granted WRITE_SECURE_SETTINGS via local shell"
                }
            }

            if (isShizukuInstalled()) {
                return@withContext false to
                    "Shizuku detected! Run the copied command in Shizuku / aShell / rish, or via PC ADB."
            }

            false to "Root not available. Command copied — run it once via PC ADB or Wireless ADB."
        }

    companion object {
        private const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
    }
}
