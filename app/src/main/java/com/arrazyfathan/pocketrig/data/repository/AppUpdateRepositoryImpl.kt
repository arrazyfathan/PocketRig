package com.arrazyfathan.pocketrig.data.repository

import com.arrazyfathan.pocketrig.data.local.RigPreferencesDataSource
import com.arrazyfathan.pocketrig.data.remote.GitHubReleaseDataSource
import com.arrazyfathan.pocketrig.domain.model.AppUpdateCheckResult
import com.arrazyfathan.pocketrig.domain.model.AppUpdateDownloadState
import com.arrazyfathan.pocketrig.domain.model.AppUpdateError
import com.arrazyfathan.pocketrig.domain.model.AppUpdateInfo
import com.arrazyfathan.pocketrig.domain.model.SemVerComparator
import com.arrazyfathan.pocketrig.domain.repository.AppUpdateRepository
import kotlinx.coroutines.flow.Flow

class AppUpdateRepositoryImpl(
    private val releaseDataSource: GitHubReleaseDataSource,
    private val prefs: RigPreferencesDataSource
) : AppUpdateRepository {

    override suspend fun checkForUpdate(currentVersionName: String): AppUpdateCheckResult {
        val result = releaseDataSource.fetchLatestRelease()
        if (result.isFailure) {
            return AppUpdateCheckResult.Failed(AppUpdateError.NETWORK)
        }
        val latest = result.getOrNull() ?: return AppUpdateCheckResult.Failed(AppUpdateError.NO_APK_ASSET)
        return if (SemVerComparator.isNewer(candidate = latest.versionName, current = currentVersionName)) {
            AppUpdateCheckResult.UpdateAvailable(latest)
        } else {
            releaseDataSource.cleanupOldCachedApks()
            AppUpdateCheckResult.UpToDate
        }
    }

    override fun downloadUpdate(update: AppUpdateInfo): Flow<AppUpdateDownloadState> =
        releaseDataSource.downloadAndVerifyApk(update)

    override fun getDismissedVersion(): String? = prefs.dismissedUpdateVersion

    override fun setDismissedVersion(versionName: String?) {
        prefs.dismissedUpdateVersion = versionName
    }

    override fun findCachedApkPath(update: AppUpdateInfo): String? = releaseDataSource.findCachedApkPath(update)

    override fun cleanupOldCachedApks(keepFileName: String?) {
        releaseDataSource.cleanupOldCachedApks(keepFileName)
    }
}
