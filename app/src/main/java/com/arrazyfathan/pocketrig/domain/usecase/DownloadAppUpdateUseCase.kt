package com.arrazyfathan.pocketrig.domain.usecase

import com.arrazyfathan.pocketrig.domain.model.AppUpdateDownloadState
import com.arrazyfathan.pocketrig.domain.model.AppUpdateInfo
import com.arrazyfathan.pocketrig.domain.repository.AppUpdateRepository
import kotlinx.coroutines.flow.Flow

class DownloadAppUpdateUseCase(private val repository: AppUpdateRepository) {
    operator fun invoke(update: AppUpdateInfo): Flow<AppUpdateDownloadState> = repository.downloadUpdate(update)

    fun findCachedApkPath(update: AppUpdateInfo): String? = repository.findCachedApkPath(update)
}
