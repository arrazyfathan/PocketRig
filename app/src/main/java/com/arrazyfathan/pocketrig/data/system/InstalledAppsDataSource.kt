package com.arrazyfathan.pocketrig.data.system

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.arrazyfathan.pocketrig.domain.model.TargetAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Discovers launchable user apps via [Intent.ACTION_MAIN] + [Intent.CATEGORY_LAUNCHER]
 * (scoped via `<queries>` in AndroidManifest.xml — zero QUERY_ALL_PACKAGES permission).
 */
class InstalledAppsDataSource(private val context: Context) {

    suspend fun getLaunchableApps(): List<TargetAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val selfPackage = context.packageName
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }

        val seenPackages = HashSet<String>()
        val apps = ArrayList<TargetAppInfo>(resolved.size)

        for (info in resolved) {
            val activityInfo = info.activityInfo ?: continue
            val pkg = activityInfo.packageName ?: continue
            if (pkg == selfPackage || !seenPackages.add(pkg)) continue

            val appInfo = activityInfo.applicationInfo
            val label = runCatching { info.loadLabel(pm).toString() }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: pkg
            val isDebuggable = appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

            apps.add(
                TargetAppInfo(
                    packageName = pkg,
                    label = label,
                    isDebuggable = isDebuggable
                )
            )
        }

        apps.sortedWith(compareBy<TargetAppInfo>({ !it.isDebuggable }, { it.label.lowercase() }))
    }
}
