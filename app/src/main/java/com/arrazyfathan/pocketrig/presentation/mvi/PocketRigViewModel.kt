package com.arrazyfathan.pocketrig.presentation.mvi

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.data.system.SystemSettingsDataSource
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.model.RigToastPosition
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import com.arrazyfathan.pocketrig.domain.usecase.GrantPermissionUseCase
import com.arrazyfathan.pocketrig.domain.usecase.ObserveRigStateUseCase
import com.arrazyfathan.pocketrig.domain.usecase.SwitchRigProfileUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateMotionScaleUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateQaInspectorUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateWorkstationUseCase
import com.arrazyfathan.pocketrig.presentation.components.RigToastTone
import com.arrazyfathan.pocketrig.presentation.util.UiText
import com.arrazyfathan.pocketrig.presentation.util.descRes
import com.arrazyfathan.pocketrig.presentation.util.formatDurationShortUiText
import com.arrazyfathan.pocketrig.presentation.util.labelRes
import com.arrazyfathan.pocketrig.presentation.util.messageRes
import com.arrazyfathan.pocketrig.presentation.util.titleRes
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PocketRigViewModel(
    private val repository: PocketRigRepository,
    private val systemSettings: SystemSettingsDataSource,
    private val observeRigState: ObserveRigStateUseCase,
    private val switchRigProfile: SwitchRigProfileUseCase,
    private val updateWorkstation: UpdateWorkstationUseCase,
    private val updateQaInspector: UpdateQaInspectorUseCase,
    private val updateMotionScale: UpdateMotionScaleUseCase,
    private val grantPermission: GrantPermissionUseCase,
    private val updateController: AppUpdateController
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        PocketRigUiState(rig = observeRigState.current())
    )
    val uiState: StateFlow<PocketRigUiState> = _uiState.asStateFlow()

    private val _effects = Channel<PocketRigEffect>(Channel.BUFFERED)
    val effects: Flow<PocketRigEffect> = _effects.receiveAsFlow()

    init {
        if (observeRigState.current().isAutoLockEnabled) {
            updateMotionScale.enforce()
        }

        viewModelScope.launch {
            observeRigState().collect { rigState ->
                _uiState.update { current -> current.copy(rig = rigState) }
            }
        }

        viewModelScope.launch {
            updateController.state.collect { updateState ->
                _uiState.update { current -> current.copy(update = updateState) }
            }
        }

        viewModelScope.launch {
            systemSettings.observeSettingChanges().collect {
                if (observeRigState.current().isAutoLockEnabled) {
                    updateMotionScale.enforce()
                }
                observeRigState.refresh()
            }
        }

        updateController.checkForUpdates(
            scope = viewModelScope,
            userInitiated = false,
            emitEffect = ::sendEffect
        )
    }

    fun onIntent(intent: PocketRigIntent) {
        when (intent) {
            is PocketRigIntent.SelectTab -> {
                _uiState.update { current -> current.copy(selectedTab = intent.tab) }
            }

            is PocketRigIntent.SelectProfile -> handleSelectProfile(intent.profile)

            PocketRigIntent.TogglePrimaryMode -> handleTogglePrimaryMode()

            PocketRigIntent.SafeExitToHome -> handleSafeExitToHome()

            is PocketRigIntent.SetShowTaps -> handleShowTaps(intent.enabled)

            is PocketRigIntent.SetPointerLocation -> handlePointerLocation(intent.enabled)

            is PocketRigIntent.SetForceRtl -> handleForceRtl(intent.enabled)

            is PocketRigIntent.SetDontKeepActivities -> handleDontKeepActivities(intent.enabled)

            is PocketRigIntent.SetShowBackgroundAnrs -> handleShowBackgroundAnrs(intent.enabled)

            is PocketRigIntent.SelectFontScale -> handleSelectFontScale(intent.scale)

            PocketRigIntent.ResetQaOverlays -> handleResetQaOverlays()

            else -> if (!handleWorkstationAndMotionIntent(intent) && !handleUpdateIntent(intent)) {
                handleAppearanceAndSystemIntent(intent)
            }
        }
    }

    private fun handleWorkstationAndMotionIntent(intent: PocketRigIntent): Boolean {
        when (intent) {
            is PocketRigIntent.SetDeveloperOptions -> withSecurePermission {
                updateWorkstation.setDeveloperOptions(intent.enabled)
            }

            is PocketRigIntent.SetUsbDebugging -> withSecurePermission {
                updateWorkstation.setUsbDebugging(intent.enabled)
            }

            is PocketRigIntent.SetWirelessDebugging -> withSecurePermission {
                updateWorkstation.setWirelessDebugging(intent.enabled)
            }

            is PocketRigIntent.SetStayAwake -> withSecurePermission {
                updateWorkstation.setStayAwake(intent.enabled)
            }

            is PocketRigIntent.SetAutoStayAwake -> updateWorkstation.setAutoStayAwake(intent.enabled)

            is PocketRigIntent.SetRevertOnUsbUnplug -> handleRevertOnUsbUnplug(intent.enabled)

            is PocketRigIntent.SetRestoreAdb -> updateWorkstation.setRestoreAdb(intent.enabled)

            is PocketRigIntent.SelectAutoRevertMinutes -> handleAutoRevertMinutes(intent.minutes)

            is PocketRigIntent.SelectAnimationScale -> withSecurePermission {
                updateMotionScale.setTargetScale(intent.scale)
            }

            is PocketRigIntent.SetAutoLockScale -> updateMotionScale.setAutoLockEnabled(intent.enabled)

            is PocketRigIntent.SetPerChannelScaleEnabled -> withSecurePermission {
                updateMotionScale.setPerChannelEnabled(intent.enabled)
            }

            is PocketRigIntent.UpdateChannelScales -> withSecurePermission {
                updateMotionScale.setChannelScales(
                    window = intent.windowScale,
                    transition = intent.transitionScale,
                    animator = intent.animatorScale
                )
            }

            else -> return false
        }
        return true
    }

    private fun handleSelectProfile(profile: RigProfile) {
        withSecurePermission {
            switchRigProfile(profile)
            val (titleRes, descRes, tone) = when (profile) {
                RigProfile.POCKET_SAFE -> Triple(
                    R.string.toast_pocket_safe_title,
                    R.string.toast_pocket_safe_desc,
                    RigToastTone.SUCCESS
                )

                RigProfile.DESK_RIG -> Triple(
                    R.string.toast_desk_rig_title,
                    R.string.toast_desk_rig_desc,
                    RigToastTone.INFO
                )

                RigProfile.QA_INSPECTOR -> Triple(
                    R.string.toast_qa_inspector_title,
                    R.string.toast_qa_inspector_desc,
                    RigToastTone.WARNING
                )
            }
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(titleRes),
                    description = UiText.StringResource(descRes),
                    tone = tone
                )
            )
        }
    }

    private fun handleTogglePrimaryMode() {
        withSecurePermission {
            val next = switchRigProfile.togglePocketAndDesk()
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(
                        R.string.toast_profile_active_title,
                        UiText.StringResource(next.titleRes())
                    ),
                    description = UiText.StringResource(
                        if (next == RigProfile.DESK_RIG) {
                            R.string.toast_toggle_desk_desc
                        } else {
                            R.string.toast_toggle_pocket_desc
                        }
                    ),
                    tone = if (next == RigProfile.POCKET_SAFE) RigToastTone.SUCCESS else RigToastTone.INFO
                )
            )
        }
    }

    private fun handleSafeExitToHome() {
        withSecurePermission {
            switchRigProfile(RigProfile.POCKET_SAFE)
            sendEffect(PocketRigEffect.NavigateToHome)
        }
    }

    private fun handleRevertOnUsbUnplug(enabled: Boolean) {
        updateWorkstation.setRevertOnUsbUnplug(enabled)
        sendEffect(
            if (enabled) {
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(R.string.toast_usb_unplug_on_title),
                    description = UiText.StringResource(R.string.toast_usb_unplug_on_desc),
                    tone = RigToastTone.SUCCESS
                )
            } else {
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(R.string.toast_usb_unplug_off_title),
                    description = UiText.StringResource(R.string.toast_usb_unplug_off_desc),
                    tone = RigToastTone.INFO
                )
            }
        )
    }

    private fun handleAutoRevertMinutes(minutes: Int) {
        updateWorkstation.setAutoRevertMinutes(minutes)
        val (title, desc) = when {
            minutes <= 0 -> {
                UiText.StringResource(R.string.toast_auto_return_off_title) to
                    UiText.StringResource(R.string.toast_auto_return_off_desc)
            }

            minutes < 60 -> {
                UiText.StringResource(R.string.toast_auto_return_set_title, formatDurationShortUiText(minutes)) to
                    UiText.StringResource(
                        R.string.toast_auto_return_set_desc,
                        UiText.PluralResource(R.plurals.duration_minutes, minutes)
                    )
            }

            minutes % 60 == 0 -> {
                val hours = minutes / 60
                UiText.StringResource(R.string.toast_auto_return_set_title, formatDurationShortUiText(minutes)) to
                    UiText.StringResource(
                        R.string.toast_auto_return_set_desc,
                        UiText.PluralResource(R.plurals.duration_hours, hours)
                    )
            }

            else -> {
                val shortLabel = formatDurationShortUiText(minutes)
                UiText.StringResource(R.string.toast_auto_return_set_title, shortLabel) to
                    UiText.StringResource(R.string.toast_auto_return_set_desc, shortLabel)
            }
        }
        sendEffect(
            PocketRigEffect.ShowToast(
                title = title,
                description = desc,
                tone = if (minutes > 0) RigToastTone.SUCCESS else RigToastTone.INFO
            )
        )
    }

    private fun handleShowTaps(enabled: Boolean) {
        if (!requireWriteSettings(R.string.toast_write_settings_show_taps_desc)) return
        if (!updateQaInspector.setShowTaps(enabled)) {
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(R.string.toast_restricted_title),
                    description = UiText.StringResource(R.string.toast_restricted_show_taps_desc),
                    tone = RigToastTone.WARNING
                )
            )
            sendEffect(PocketRigEffect.LaunchDeveloperOptions)
        }
    }

    private fun handlePointerLocation(enabled: Boolean) {
        if (!requireWriteSettings(R.string.toast_write_settings_pointer_desc)) return
        if (!updateQaInspector.setPointerLocation(enabled)) {
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(R.string.toast_restricted_title),
                    description = UiText.StringResource(R.string.toast_restricted_pointer_desc),
                    tone = RigToastTone.WARNING
                )
            )
            sendEffect(PocketRigEffect.LaunchDeveloperOptions)
        }
    }

    private fun handleForceRtl(enabled: Boolean) {
        withSecurePermission {
            if (updateQaInspector.setForceRtl(enabled)) {
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = UiText.StringResource(
                            if (enabled) R.string.toast_rtl_enabled_title else R.string.toast_rtl_disabled_title
                        ),
                        description = UiText.StringResource(
                            if (enabled) R.string.toast_rtl_enabled_desc else R.string.toast_rtl_disabled_desc
                        ),
                        tone = if (enabled) RigToastTone.WARNING else RigToastTone.SUCCESS
                    )
                )
            }
        }
    }

    private fun handleDontKeepActivities(enabled: Boolean) {
        withSecurePermission {
            if (updateQaInspector.setDontKeepActivities(enabled)) {
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = UiText.StringResource(
                            if (enabled) {
                                R.string.toast_dont_keep_activities_on_title
                            } else {
                                R.string.toast_dont_keep_activities_off_title
                            }
                        ),
                        description = UiText.StringResource(
                            if (enabled) {
                                R.string.toast_dont_keep_activities_on_desc
                            } else {
                                R.string.toast_dont_keep_activities_off_desc
                            }
                        ),
                        tone = if (enabled) RigToastTone.WARNING else RigToastTone.SUCCESS
                    )
                )
            }
        }
    }

    private fun handleShowBackgroundAnrs(enabled: Boolean) {
        withSecurePermission {
            if (updateQaInspector.setShowBackgroundAnrs(enabled)) {
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = UiText.StringResource(
                            if (enabled) {
                                R.string.toast_background_anrs_on_title
                            } else {
                                R.string.toast_background_anrs_off_title
                            }
                        ),
                        description = UiText.StringResource(
                            if (enabled) {
                                R.string.toast_background_anrs_on_desc
                            } else {
                                R.string.toast_background_anrs_off_desc
                            }
                        ),
                        tone = if (enabled) RigToastTone.WARNING else RigToastTone.SUCCESS
                    )
                )
            }
        }
    }

    private fun handleSelectFontScale(scale: Float) {
        if (!requireWriteSettings(R.string.toast_write_settings_font_desc)) return
        updateQaInspector.setFontScale(scale)
    }

    private fun handleResetQaOverlays() {
        val current = observeRigState.current()
        if (current.hasWriteSettingsPermission) {
            updateQaInspector.setShowTaps(false)
            updateQaInspector.setPointerLocation(false)
            updateQaInspector.setFontScale(1.0f)
        }
        if (current.hasPermission) {
            updateQaInspector.setForceRtl(false)
            updateQaInspector.setDontKeepActivities(false)
            updateQaInspector.setShowBackgroundAnrs(false)
        }
        sendEffect(
            PocketRigEffect.ShowToast(
                title = UiText.StringResource(R.string.toast_qa_reset_title),
                description = UiText.StringResource(R.string.toast_qa_reset_desc),
                tone = RigToastTone.SUCCESS
            )
        )
    }

    private fun handleAppearanceAndSystemIntent(intent: PocketRigIntent) {
        if (!handleAppearanceIntent(intent)) {
            handleSystemIntent(intent)
        }
    }

    private fun handleAppearanceIntent(intent: PocketRigIntent): Boolean {
        when (intent) {
            is PocketRigIntent.SetDarkTheme -> repository.setDarkTheme(intent.enabled)

            is PocketRigIntent.SetDynamicColor -> repository.setDynamicColor(intent.enabled)

            is PocketRigIntent.SelectColorTheme -> {
                repository.setColorTheme(intent.theme)
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = UiText.StringResource(
                            R.string.toast_theme_applied_title,
                            UiText.StringResource(intent.theme.labelRes())
                        ),
                        description = UiText.StringResource(R.string.toast_theme_applied_desc),
                        tone = RigToastTone.SUCCESS
                    )
                )
            }

            is PocketRigIntent.SelectAppIconTheme -> {
                repository.setAppIconTheme(intent.theme)
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = UiText.StringResource(R.string.toast_icon_updating_title),
                        description = UiText.StringResource(
                            R.string.toast_icon_updating_desc,
                            UiText.StringResource(intent.theme.labelRes())
                        ),
                        tone = RigToastTone.INFO
                    )
                )
            }

            is PocketRigIntent.SelectToastPosition -> {
                repository.setToastPosition(intent.position)
                val descRes = when (intent.position) {
                    RigToastPosition.TOP -> R.string.toast_position_updated_top_desc
                    RigToastPosition.BOTTOM -> R.string.toast_position_updated_bottom_desc
                }
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = UiText.StringResource(
                            R.string.toast_position_updated_title,
                            UiText.StringResource(intent.position.labelRes())
                        ),
                        description = UiText.StringResource(descRes),
                        tone = RigToastTone.INFO
                    )
                )
            }

            is PocketRigIntent.SelectSurfacePreset -> {
                repository.applySurfacePreset(intent.preset)
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = UiText.StringResource(
                            R.string.toast_surface_preset_title,
                            UiText.StringResource(intent.preset.labelRes())
                        ),
                        description = UiText.StringResource(intent.preset.descRes()),
                        tone = RigToastTone.SUCCESS
                    )
                )
            }

            is PocketRigIntent.SetSurfaceEffect -> {
                repository.setSurfaceEffect(intent.target, intent.effect)
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = UiText.StringResource(
                            R.string.toast_surface_updated_title,
                            UiText.StringResource(intent.target.labelRes())
                        ),
                        description = UiText.StringResource(
                            R.string.toast_surface_updated_desc,
                            UiText.StringResource(intent.effect.labelRes())
                        ),
                        tone = RigToastTone.INFO
                    )
                )
            }

            else -> return false
        }
        return true
    }

    private fun handleSystemIntent(intent: PocketRigIntent) {
        when (intent) {
            PocketRigIntent.AttemptAutoGrant -> handleAttemptAutoGrant()
            PocketRigIntent.CopyAdbCommand -> handleCopyAdbCommand()
            PocketRigIntent.CopyWirelessAdbCommand -> handleCopyWirelessAdb()
            is PocketRigIntent.RequestQuickTile -> sendEffect(PocketRigEffect.PromptAddQuickTile(intent.type))
            is PocketRigIntent.RequestPinWidget -> sendEffect(PocketRigEffect.PromptPinWidget(intent.type))
            PocketRigIntent.OpenWriteSettingsPermission -> sendEffect(PocketRigEffect.LaunchWriteSettingsScreen)
            PocketRigIntent.OpenDeveloperOptions -> sendEffect(PocketRigEffect.LaunchDeveloperOptions)
            PocketRigIntent.Refresh -> observeRigState.refresh()
            else -> Unit
        }
    }

    private fun handleAttemptAutoGrant() {
        sendEffect(
            PocketRigEffect.CopyToClipboard(
                label = UiText.StringResource(R.string.clipboard_label_adb),
                text = RigState.ADB_GRANT_COMMAND
            )
        )
        viewModelScope.launch {
            val result = grantPermission()
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(
                        if (result.isGranted) {
                            R.string.toast_permission_granted_title
                        } else {
                            R.string.toast_setup_command_copied_title
                        }
                    ),
                    description = UiText.StringResource(result.messageRes()),
                    tone = if (result.isGranted) RigToastTone.SUCCESS else RigToastTone.WARNING
                )
            )
        }
    }

    private fun handleCopyAdbCommand() {
        sendEffect(
            PocketRigEffect.CopyToClipboard(
                label = UiText.StringResource(R.string.clipboard_label_adb),
                text = RigState.ADB_GRANT_COMMAND
            )
        )
        sendEffect(
            PocketRigEffect.ShowToast(
                title = UiText.StringResource(R.string.toast_adb_copied_title),
                description = UiText.StringResource(R.string.toast_adb_copied_desc),
                tone = RigToastTone.SUCCESS
            )
        )
    }

    private fun handleCopyWirelessAdb() {
        val ip = observeRigState.current().localIpAddress
        if (ip != null) {
            val cmd = "adb connect $ip:"
            sendEffect(
                PocketRigEffect.CopyToClipboard(
                    label = UiText.StringResource(R.string.clipboard_label_wireless_adb),
                    text = cmd
                )
            )
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(R.string.toast_wireless_adb_copied_title),
                    description = UiText.DynamicString(cmd),
                    tone = RigToastTone.SUCCESS
                )
            )
        } else {
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(R.string.toast_no_wifi_title),
                    description = UiText.StringResource(R.string.toast_no_wifi_desc),
                    tone = RigToastTone.WARNING
                )
            )
        }
    }

    private fun requireWriteSettings(@StringRes descriptionRes: Int): Boolean {
        if (observeRigState.current().hasWriteSettingsPermission) return true
        sendEffect(
            PocketRigEffect.ShowToast(
                title = UiText.StringResource(R.string.toast_write_settings_required_title),
                description = UiText.StringResource(descriptionRes),
                tone = RigToastTone.WARNING
            )
        )
        sendEffect(PocketRigEffect.LaunchWriteSettingsScreen)
        return false
    }

    private inline fun withSecurePermission(action: () -> Unit) {
        if (!observeRigState.current().hasPermission) {
            observeRigState.refresh()
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(R.string.toast_adb_permission_needed_title),
                    description = UiText.StringResource(R.string.toast_adb_permission_needed_desc),
                    tone = RigToastTone.WARNING
                )
            )
            return
        }
        action()
    }

    private fun handleUpdateIntent(intent: PocketRigIntent): Boolean {
        when (intent) {
            is PocketRigIntent.CheckForUpdates -> {
                updateController.checkForUpdates(viewModelScope, intent.userInitiated, ::sendEffect)
            }

            PocketRigIntent.OpenUpdateSheet -> updateController.openSheet()

            PocketRigIntent.DismissUpdateSheet -> updateController.dismissSheet()

            PocketRigIntent.StartUpdateDownload -> {
                updateController.startDownload(viewModelScope, ::sendEffect)
            }

            PocketRigIntent.CancelUpdateDownload -> updateController.cancelDownload(::sendEffect)

            PocketRigIntent.InstallDownloadedUpdate -> {
                updateController.installDownloaded(viewModelScope, ::sendEffect)
            }

            else -> return false
        }
        return true
    }

    private fun sendEffect(effect: PocketRigEffect) {
        _effects.trySend(effect)
    }
}
