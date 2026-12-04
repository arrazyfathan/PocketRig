package dev.pocketrig.presentation.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.pocketrig.data.system.SystemSettingsDataSource
import dev.pocketrig.domain.model.RigProfile
import dev.pocketrig.domain.model.RigState
import dev.pocketrig.domain.repository.PocketRigRepository
import dev.pocketrig.domain.usecase.GrantPermissionUseCase
import dev.pocketrig.domain.usecase.ObserveRigStateUseCase
import dev.pocketrig.domain.usecase.SwitchRigProfileUseCase
import dev.pocketrig.domain.usecase.UpdateMotionScaleUseCase
import dev.pocketrig.domain.usecase.UpdateQaInspectorUseCase
import dev.pocketrig.domain.usecase.UpdateWorkstationUseCase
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
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PocketRigUiState(rig = observeRigState.current()),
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
            systemSettings.observeSettingChanges().collect {
                if (observeRigState.current().isAutoLockEnabled) {
                    updateMotionScale.enforce()
                }
                observeRigState.refresh()
            }
        }
    }

    fun onIntent(intent: PocketRigIntent) {
        when (intent) {
            is PocketRigIntent.SelectTab -> {
                _uiState.update { current -> current.copy(selectedTab = intent.tab) }
            }

            is PocketRigIntent.SelectProfile -> {
                if (!requirePermission()) return
                switchRigProfile(intent.profile)
                val msg = when (intent.profile) {
                    RigProfile.POCKET_SAFE -> "Pocket Safe • Dev Options & QA flags cleared"
                    RigProfile.DESK_RIG -> "Desk Rig • ADB & Stay Awake active"
                    RigProfile.QA_INSPECTOR -> "QA Rig • Touch indicators & 2.0x Slow-Mo active"
                }
                sendEffect(PocketRigEffect.ShowSnackbar(msg))
            }

            PocketRigIntent.TogglePrimaryMode -> {
                if (!requirePermission()) return
                val next = switchRigProfile.togglePocketAndDesk()
                sendEffect(PocketRigEffect.ShowSnackbar("Shifted to ${next.title}"))
            }

            PocketRigIntent.SafeExitToHome -> {
                if (!requirePermission()) return
                switchRigProfile(RigProfile.POCKET_SAFE)
                sendEffect(PocketRigEffect.NavigateToHome)
            }

            is PocketRigIntent.SetDeveloperOptions -> {
                if (!requirePermission()) return
                updateWorkstation.setDeveloperOptions(intent.enabled)
            }

            is PocketRigIntent.SetUsbDebugging -> {
                if (!requirePermission()) return
                updateWorkstation.setUsbDebugging(intent.enabled)
            }

            is PocketRigIntent.SetWirelessDebugging -> {
                if (!requirePermission()) return
                updateWorkstation.setWirelessDebugging(intent.enabled)
            }

            is PocketRigIntent.SetStayAwake -> {
                if (!requirePermission()) return
                updateWorkstation.setStayAwake(intent.enabled)
            }

            is PocketRigIntent.SetAutoStayAwake -> {
                updateWorkstation.setAutoStayAwake(intent.enabled)
            }

            is PocketRigIntent.SetRevertOnUsbUnplug -> {
                updateWorkstation.setRevertOnUsbUnplug(intent.enabled)
                val msg = if (intent.enabled) {
                    "USB Unplug Shield ON: Unplugging shifts to Pocket Safe"
                } else {
                    "USB Unplug Shield OFF"
                }
                sendEffect(PocketRigEffect.ShowSnackbar(msg))
            }

            is PocketRigIntent.SetRestoreAdb -> {
                updateWorkstation.setRestoreAdb(intent.enabled)
            }

            is PocketRigIntent.SelectAutoRevertMinutes -> {
                updateWorkstation.setAutoRevertMinutes(intent.minutes)
                val msg = if (intent.minutes == 0) {
                    "Auto-revert timer off"
                } else {
                    "Auto-revert to Pocket Safe set to ${intent.minutes}m"
                }
                sendEffect(PocketRigEffect.ShowSnackbar(msg))
            }

            is PocketRigIntent.SetShowTaps -> {
                if (!requirePermission()) return
                updateQaInspector.setShowTaps(intent.enabled)
            }

            is PocketRigIntent.SetPointerLocation -> {
                if (!requirePermission()) return
                updateQaInspector.setPointerLocation(intent.enabled)
            }

            is PocketRigIntent.SetForceRtl -> {
                if (!requirePermission()) return
                updateQaInspector.setForceRtl(intent.enabled)
            }

            is PocketRigIntent.SelectFontScale -> {
                if (!requirePermission()) return
                updateQaInspector.setFontScale(intent.scale)
            }

            is PocketRigIntent.SelectAnimationScale -> {
                if (!requirePermission()) return
                updateMotionScale.setTargetScale(intent.scale)
            }

            is PocketRigIntent.SetAutoLockScale -> {
                updateMotionScale.setAutoLockEnabled(intent.enabled)
            }

            is PocketRigIntent.SetPerChannelScaleEnabled -> {
                if (!requirePermission()) return
                updateMotionScale.setPerChannelEnabled(intent.enabled)
            }

            is PocketRigIntent.UpdateChannelScales -> {
                if (!requirePermission()) return
                updateMotionScale.setChannelScales(
                    window = intent.windowScale,
                    transition = intent.transitionScale,
                    animator = intent.animatorScale,
                )
            }

            is PocketRigIntent.SetDarkTheme -> {
                repository.setDarkTheme(intent.enabled)
            }

            is PocketRigIntent.SetDynamicColor -> {
                repository.setDynamicColor(intent.enabled)
            }

            PocketRigIntent.AttemptAutoGrant -> {
                sendEffect(
                    PocketRigEffect.CopyToClipboard(
                        label = "ADB Command",
                        text = RigState.ADB_GRANT_COMMAND,
                    ),
                )
                viewModelScope.launch {
                    val (_, message) = grantPermission()
                    sendEffect(PocketRigEffect.ShowSnackbar(message))
                }
            }

            PocketRigIntent.CopyAdbCommand -> {
                sendEffect(
                    PocketRigEffect.CopyToClipboard(
                        label = "ADB Command",
                        text = RigState.ADB_GRANT_COMMAND,
                    ),
                )
                sendEffect(PocketRigEffect.ShowSnackbar("ADB command copied to clipboard"))
            }

            is PocketRigIntent.RequestQuickTile -> {
                sendEffect(PocketRigEffect.PromptAddQuickTile(intent.type))
            }

            PocketRigIntent.Refresh -> {
                observeRigState.refresh()
            }
        }
    }

    private fun requirePermission(): Boolean {
        val current = observeRigState.current()
        if (!current.hasPermission) {
            observeRigState.refresh()
            sendEffect(
                PocketRigEffect.ShowSnackbar("Grant WRITE_SECURE_SETTINGS via ADB or Root first"),
            )
            return false
        }
        return true
    }

    private fun sendEffect(effect: PocketRigEffect) {
        _effects.trySend(effect)
    }
}
