package com.arrazyfathan.pocketrig.domain.repository

import com.arrazyfathan.pocketrig.domain.model.AppUpdateCheckResult
import com.arrazyfathan.pocketrig.domain.model.AppUpdateDownloadState
import com.arrazyfathan.pocketrig.domain.model.AppUpdateInfo
import kotlinx.coroutines.flow.Flow

interface AppUpdateRepository {
    suspend fun checkForUpdate(currentVersionName: String): AppUpdateCheckResult
    fun downloadUpdate(update: AppUpdateInfo): Flow<AppUpdateDownloadState>
    fun getDismissedVersion(): String?
    fun setDismissedVersion(versionName: String?)
    fun findCachedApkPath(update: AppUpdateInfo): String?
    fun cleanupOldCachedApks(keepFileName: String? = null)
}
