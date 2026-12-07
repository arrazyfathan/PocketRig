package com.arrazyfathan.pocketrig.presentation.mvi

import com.arrazyfathan.pocketrig.BuildConfig
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.AppUpdateCheckResult
import com.arrazyfathan.pocketrig.domain.model.AppUpdateDownloadState
import com.arrazyfathan.pocketrig.domain.usecase.CheckAppUpdateUseCase
import com.arrazyfathan.pocketrig.domain.usecase.DownloadAppUpdateUseCase
import com.arrazyfathan.pocketrig.presentation.components.RigToastTone
import com.arrazyfathan.pocketrig.presentation.util.UiText
import com.arrazyfathan.pocketrig.presentation.util.messageRes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Coordinates in-app GitHub Releases update checks, streaming APK downloads,
 * and banner/sheet visibility.
 */
class AppUpdateController(
    private val checkAppUpdate: CheckAppUpdateUseCase,
    private val downloadAppUpdate: DownloadAppUpdateUseCase
) {
    private val _state = MutableStateFlow(AppUpdateUiState())
    val state: StateFlow<AppUpdateUiState> = _state.asStateFlow()

    private var downloadJob: Job? = null

    fun checkForUpdates(scope: CoroutineScope, userInitiated: Boolean, emitEffect: (PocketRigEffect) -> Unit) {
        if (_state.value.isChecking) return
        _state.update { it.copy(isChecking = true) }

        scope.launch {
            when (val result = checkAppUpdate(BuildConfig.VERSION_NAME)) {
                is AppUpdateCheckResult.UpdateAvailable -> {
                    val latest = result.update
                    val existing = _state.value
                    val keepActiveDownload =
                        existing.availableUpdate?.versionName == latest.versionName &&
                            (
                                existing.downloadState is AppUpdateDownloadState.Downloading ||
                                    existing.downloadState is AppUpdateDownloadState.Verifying
                                )
                    val cachedPath = downloadAppUpdate.findCachedApkPath(latest)
                    val nextDownloadState = when {
                        keepActiveDownload -> existing.downloadState
                        cachedPath != null -> AppUpdateDownloadState.ReadyToInstall(cachedPath)
                        else -> AppUpdateDownloadState.Idle
                    }
                    val showSheet =
                        userInitiated || checkAppUpdate.getDismissedVersion() != latest.versionName

                    _state.update {
                        it.copy(
                            availableUpdate = latest,
                            isSheetVisible = showSheet,
                            isBannerVisible = !showSheet,
                            isChecking = false,
                            downloadState = nextDownloadState
                        )
                    }
                }

                AppUpdateCheckResult.UpToDate -> {
                    _state.value = AppUpdateUiState(isChecking = false)
                    if (userInitiated) {
                        emitEffect(
                            PocketRigEffect.ShowToast(
                                title = UiText.StringResource(R.string.toast_update_up_to_date_title),
                                description = UiText.StringResource(
                                    R.string.toast_update_up_to_date_desc,
                                    BuildConfig.VERSION_NAME
                                ),
                                tone = RigToastTone.SUCCESS
                            )
                        )
                    }
                }

                is AppUpdateCheckResult.Failed -> {
                    _state.update { it.copy(isChecking = false) }
                    if (userInitiated) {
                        emitEffect(
                            PocketRigEffect.ShowToast(
                                title = UiText.StringResource(R.string.toast_update_check_failed_title),
                                description = UiText.StringResource(result.error.messageRes()),
                                tone = RigToastTone.WARNING
                            )
                        )
                    }
                }
            }
        }
    }

    fun openSheet() {
        if (_state.value.availableUpdate == null) return
        _state.update { it.copy(isSheetVisible = true, isBannerVisible = false) }
    }

    fun dismissSheet() {
        val available = _state.value.availableUpdate ?: return
        checkAppUpdate.markVersionDismissed(available.versionName)
        _state.update { it.copy(isSheetVisible = false, isBannerVisible = true) }
    }

    fun startDownload(scope: CoroutineScope, emitEffect: (PocketRigEffect) -> Unit) {
        val available = _state.value.availableUpdate ?: return
        if (downloadJob?.isActive == true) return

        val cachedPath = downloadAppUpdate.findCachedApkPath(available)
        if (cachedPath != null) {
            _state.update { it.copy(downloadState = AppUpdateDownloadState.ReadyToInstall(cachedPath)) }
            emitEffect(PocketRigEffect.InstallApk(cachedPath))
            return
        }

        downloadJob = scope.launch {
            downloadAppUpdate(available).collect { downloadState ->
                _state.update { it.copy(downloadState = downloadState) }
                when (downloadState) {
                    is AppUpdateDownloadState.ReadyToInstall -> {
                        emitEffect(PocketRigEffect.InstallApk(downloadState.apkFilePath))
                    }

                    is AppUpdateDownloadState.Failed -> {
                        emitEffect(
                            PocketRigEffect.ShowToast(
                                title = UiText.StringResource(R.string.toast_update_download_failed_title),
                                description = UiText.StringResource(downloadState.error.messageRes()),
                                tone = RigToastTone.WARNING
                            )
                        )
                    }

                    else -> Unit
                }
            }
        }
    }

    fun cancelDownload(emitEffect: (PocketRigEffect) -> Unit) {
        downloadJob?.cancel()
        downloadJob = null
        val available = _state.value.availableUpdate ?: return
        checkAppUpdate.markVersionDismissed(available.versionName)
        _state.update {
            it.copy(
                isSheetVisible = false,
                isBannerVisible = true,
                downloadState = AppUpdateDownloadState.Idle
            )
        }
        emitEffect(
            PocketRigEffect.ShowToast(
                title = UiText.StringResource(R.string.toast_update_download_cancelled_title),
                description = UiText.StringResource(
                    R.string.toast_update_download_cancelled_desc,
                    available.versionName
                ),
                tone = RigToastTone.INFO
            )
        )
    }

    fun installDownloaded(scope: CoroutineScope, emitEffect: (PocketRigEffect) -> Unit) {
        val current = _state.value
        val readyPath = (current.downloadState as? AppUpdateDownloadState.ReadyToInstall)?.apkFilePath
            ?: current.availableUpdate?.let(downloadAppUpdate::findCachedApkPath)
        if (readyPath != null) {
            emitEffect(PocketRigEffect.InstallApk(readyPath))
        } else {
            startDownload(scope, emitEffect)
        }
    }
}
