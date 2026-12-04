package com.arrazyfathan.pocketrig.presentation.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arrazyfathan.pocketrig.data.system.SystemSettingsDataSource
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import com.arrazyfathan.pocketrig.domain.usecase.GrantPermissionUseCase
import com.arrazyfathan.pocketrig.domain.usecase.ObserveRigStateUseCase
import com.arrazyfathan.pocketrig.domain.usecase.SwitchRigProfileUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateMotionScaleUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateQaInspectorUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateWorkstationUseCase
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
                    RigProfile.POCKET_SAFE -> "Pocket Safe is on — Developer Options & QA overlays are hidden"
                    RigProfile.DESK_RIG -> "Desk Rig is on — USB Debugging & Stay Awake are active"
                    RigProfile.QA_INSPECTOR -> "QA Inspector is on — Show Taps & 2.0x Slow-Mo are active"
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
                    "USB Unplug Protection ON — unplugging switches back to Pocket Safe"
                } else {
                    "USB Unplug Protection turned off"
                }
                sendEffect(PocketRigEffect.ShowSnackbar(msg))
            }

            is PocketRigIntent.SetRestoreAdb -> {
                updateWorkstation.setRestoreAdb(intent.enabled)
            }

            is PocketRigIntent.SelectAutoRevertMinutes -> {
                updateWorkstation.setAutoRevertMinutes(intent.minutes)
                val msg = if (intent.minutes == 0) {
                    "Auto-return timer turned off"
                } else {
                    "Pocket Rig will return to Pocket Safe in ${intent.minutes} minutes"
                }
                sendEffect(PocketRigEffect.ShowSnackbar(msg))
            }

            is PocketRigIntent.SetShowTaps -> {
                if (!observeRigState.current().hasWriteSettingsPermission) {
                    sendEffect(
                        PocketRigEffect.ShowSnackbar(
                            "Allow 'Modify system settings' once to toggle Show Touch Taps",
                        ),
                    )
                    sendEffect(PocketRigEffect.LaunchWriteSettingsScreen)
                    return
                }
                val ok = updateQaInspector.setShowTaps(intent.enabled)
                if (!ok) {
                    sendEffect(
                        PocketRigEffect.ShowSnackbar(
                            "Android restricts Show Taps for non-root apps — opening Developer Options",
                        ),
                    )
                    sendEffect(PocketRigEffect.LaunchDeveloperOptions)
                }
            }

            is PocketRigIntent.SetPointerLocation -> {
                if (!observeRigState.current().hasWriteSettingsPermission) {
                    sendEffect(
                        PocketRigEffect.ShowSnackbar(
                            "Allow 'Modify system settings' once to toggle Pointer Coordinates",
                        ),
                    )
                    sendEffect(PocketRigEffect.LaunchWriteSettingsScreen)
                    return
                }
                val ok = updateQaInspector.setPointerLocation(intent.enabled)
                if (!ok) {
                    sendEffect(
                        PocketRigEffect.ShowSnackbar(
                            "Android restricts Pointer Coordinates for non-root apps — opening Developer Options",
                        ),
                    )
                    sendEffect(PocketRigEffect.LaunchDeveloperOptions)
                }
            }

            is PocketRigIntent.SetForceRtl -> {
                if (!requirePermission()) return
                val ok = updateQaInspector.setForceRtl(intent.enabled)
                if (ok) {
                    sendEffect(
                        PocketRigEffect.ShowSnackbar(
                            if (intent.enabled) {
                                "Force RTL enabled — switch or reopen apps to see mirrored layouts"
                            } else {
                                "Force RTL disabled — layouts restored to Left-to-Right"
                            },
                        ),
                    )
                }
            }

            is PocketRigIntent.SelectFontScale -> {
                if (!observeRigState.current().hasWriteSettingsPermission) {
                    sendEffect(
                        PocketRigEffect.ShowSnackbar(
                            "Allow 'Modify system settings' once to change system text size",
                        ),
                    )
                    sendEffect(PocketRigEffect.LaunchWriteSettingsScreen)
                    return
                }
                updateQaInspector.setFontScale(intent.scale)
            }

            PocketRigIntent.ResetQaOverlays -> {
                val current = observeRigState.current()
                if (current.hasWriteSettingsPermission) {
                    updateQaInspector.setShowTaps(false)
                    updateQaInspector.setPointerLocation(false)
                    updateQaInspector.setFontScale(1.0f)
                }
                if (current.hasPermission) {
                    updateQaInspector.setForceRtl(false)
                }
                sendEffect(PocketRigEffect.ShowSnackbar("All QA overlays & text size reset"))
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

            is PocketRigIntent.SelectColorTheme -> {
                repository.setColorTheme(intent.theme)
                sendEffect(
                    PocketRigEffect.ShowSnackbar(
                        "Theme changed to ${intent.theme.label}",
                    ),
                )
            }

            is PocketRigIntent.SelectAppIconTheme -> {
                repository.setAppIconTheme(intent.theme)
                sendEffect(
                    PocketRigEffect.ShowSnackbar(
                        "Updating home screen icon to ${intent.theme.label}…",
                    ),
                )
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

            PocketRigIntent.CopyWirelessAdbCommand -> {
                val ip = observeRigState.current().localIpAddress
                if (ip != null) {
                    val cmd = "adb connect $ip:"
                    sendEffect(
                        PocketRigEffect.CopyToClipboard(
                            label = "Wireless ADB",
                            text = cmd,
                        ),
                    )
                    sendEffect(PocketRigEffect.ShowSnackbar("Copied: $cmd"))
                } else {
                    sendEffect(PocketRigEffect.ShowSnackbar("Connect to Wi-Fi to copy ADB IP"))
                }
            }

            is PocketRigIntent.RequestQuickTile -> {
                sendEffect(PocketRigEffect.PromptAddQuickTile(intent.type))
            }

            is PocketRigIntent.RequestPinWidget -> {
                sendEffect(PocketRigEffect.PromptPinWidget(intent.type))
            }

            PocketRigIntent.OpenWriteSettingsPermission -> {
                sendEffect(PocketRigEffect.LaunchWriteSettingsScreen)
            }

            PocketRigIntent.OpenDeveloperOptions -> {
                sendEffect(PocketRigEffect.LaunchDeveloperOptions)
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
