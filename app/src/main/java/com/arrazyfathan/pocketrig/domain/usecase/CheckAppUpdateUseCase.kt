package com.arrazyfathan.pocketrig.domain.usecase

import com.arrazyfathan.pocketrig.domain.model.AppUpdateCheckResult
import com.arrazyfathan.pocketrig.domain.repository.AppUpdateRepository

class CheckAppUpdateUseCase(private val repository: AppUpdateRepository) {
    suspend operator fun invoke(currentVersionName: String): AppUpdateCheckResult =
        repository.checkForUpdate(currentVersionName)

    fun getDismissedVersion(): String? = repository.getDismissedVersion()

    fun markVersionDismissed(versionName: String?) {
        repository.setDismissedVersion(versionName)
    }
}
