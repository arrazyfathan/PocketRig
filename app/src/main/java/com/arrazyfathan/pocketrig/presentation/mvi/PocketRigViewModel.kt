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
import com.arrazyfathan.pocketrig.presentation.components.RigToastTone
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
                val (title, desc, tone) = when (intent.profile) {
                    RigProfile.POCKET_SAFE -> Triple(
                        "Pocket Safe Active",
                        "Developer Options, ADB & QA overlays are hidden for banking apps.",
                        RigToastTone.SUCCESS,
                    )
                    RigProfile.DESK_RIG -> Triple(
                        "Desk Rig Active",
                        "USB Debugging & Stay Awake are enabled for coding.",
                        RigToastTone.INFO,
                    )
                    RigProfile.QA_INSPECTOR -> Triple(
                        "QA Inspector Active",
                        "Show Taps & 2.0x slow-motion transitions are on.",
                        RigToastTone.WARNING,
                    )
                }
                sendEffect(PocketRigEffect.ShowToast(title, desc, tone))
            }

            PocketRigIntent.TogglePrimaryMode -> {
                if (!requirePermission()) return
                val next = switchRigProfile.togglePocketAndDesk()
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = "${next.title} Active",
                        description = if (next == RigProfile.DESK_RIG) {
                            "USB Debugging & Stay Awake enabled."
                        } else {
                            "Developer Options turned off — banking ready."
                        },
                        tone = if (next == RigProfile.POCKET_SAFE) RigToastTone.SUCCESS else RigToastTone.INFO,
                    ),
                )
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
                sendEffect(
                    if (intent.enabled) {
                        PocketRigEffect.ShowToast(
                            title = "USB Unplug Protection On",
                            description = "Unplugging USB automatically switches back to Pocket Safe.",
                            tone = RigToastTone.SUCCESS,
                        )
                    } else {
                        PocketRigEffect.ShowToast(
                            title = "USB Unplug Protection Off",
                            description = "Developer Options will stay as-is when you unplug USB.",
                            tone = RigToastTone.INFO,
                        )
                    },
                )
            }

            is PocketRigIntent.SetRestoreAdb -> {
                updateWorkstation.setRestoreAdb(intent.enabled)
            }

            is PocketRigIntent.SelectAutoRevertMinutes -> {
                updateWorkstation.setAutoRevertMinutes(intent.minutes)
                val (title, desc) = when {
                    intent.minutes <= 0 -> "Auto-Return Turned Off" to "Pocket Rig will stay in your selected mode."
                    intent.minutes == 1 -> "Auto-Return Set (1m)" to "Will switch back to Pocket Safe in 1 minute."
                    intent.minutes < 60 -> "Auto-Return Set (${intent.minutes}m)" to "Will switch back to Pocket Safe in ${intent.minutes} minutes."
                    intent.minutes % 60 == 0 -> {
                        val h = intent.minutes / 60
                        "Auto-Return Set (${h}h)" to "Will switch back to Pocket Safe in $h ${if (h == 1) "hour" else "hours"}."
                    }
                    else -> {
                        val h = intent.minutes / 60
                        val m = intent.minutes % 60
                        "Auto-Return Set (${h}h ${m}m)" to "Will switch back to Pocket Safe in ${h}h ${m}m."
                    }
                }
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = title,
                        description = desc,
                        tone = if (intent.minutes > 0) RigToastTone.SUCCESS else RigToastTone.INFO,
                    ),
                )
            }

            is PocketRigIntent.SetShowTaps -> {
                if (!observeRigState.current().hasWriteSettingsPermission) {
                    sendEffect(
                        PocketRigEffect.ShowToast(
                            title = "Permission Required",
                            description = "Allow 'Modify system settings' once to toggle Show Touch Taps.",
                            tone = RigToastTone.WARNING,
                        ),
                    )
                    sendEffect(PocketRigEffect.LaunchWriteSettingsScreen)
                    return
                }
                val ok = updateQaInspector.setShowTaps(intent.enabled)
                if (!ok) {
                    sendEffect(
                        PocketRigEffect.ShowToast(
                            title = "Restricted by Android",
                            description = "Opening Developer Options to toggle Show Taps manually.",
                            tone = RigToastTone.WARNING,
                        ),
                    )
                    sendEffect(PocketRigEffect.LaunchDeveloperOptions)
                }
            }

            is PocketRigIntent.SetPointerLocation -> {
                if (!observeRigState.current().hasWriteSettingsPermission) {
                    sendEffect(
                        PocketRigEffect.ShowToast(
                            title = "Permission Required",
                            description = "Allow 'Modify system settings' once to toggle Pointer Coordinates.",
                            tone = RigToastTone.WARNING,
                        ),
                    )
                    sendEffect(PocketRigEffect.LaunchWriteSettingsScreen)
                    return
                }
                val ok = updateQaInspector.setPointerLocation(intent.enabled)
                if (!ok) {
                    sendEffect(
                        PocketRigEffect.ShowToast(
                            title = "Restricted by Android",
                            description = "Opening Developer Options to toggle Pointer Coordinates manually.",
                            tone = RigToastTone.WARNING,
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
                        PocketRigEffect.ShowToast(
                            title = if (intent.enabled) "Force RTL Enabled" else "Force RTL Disabled",
                            description = if (intent.enabled) {
                                "Switch or reopen apps to preview mirrored layouts."
                            } else {
                                "Screen layouts restored to Left-to-Right."
                            },
                            tone = if (intent.enabled) RigToastTone.WARNING else RigToastTone.SUCCESS,
                        ),
                    )
                }
            }

            is PocketRigIntent.SelectFontScale -> {
                if (!observeRigState.current().hasWriteSettingsPermission) {
                    sendEffect(
                        PocketRigEffect.ShowToast(
                            title = "Permission Required",
                            description = "Allow 'Modify system settings' once to change system text size.",
                            tone = RigToastTone.WARNING,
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
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = "QA Overlays Reset",
                        description = "Touch taps, pointer coordinates, RTL & text size restored.",
                        tone = RigToastTone.SUCCESS,
                    ),
                )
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
                    PocketRigEffect.ShowToast(
                        title = "${intent.theme.label} Theme Applied",
                        description = "Colors updated instantly without restarting Pocket Rig.",
                        tone = RigToastTone.SUCCESS,
                    ),
                )
            }

            is PocketRigIntent.SelectAppIconTheme -> {
                repository.setAppIconTheme(intent.theme)
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = "Updating App Icon",
                        description = "Switching launcher icon to ${intent.theme.label}…",
                        tone = RigToastTone.INFO,
                    ),
                )
            }

            is PocketRigIntent.SelectToastPosition -> {
                repository.setToastPosition(intent.position)
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = "Toast Position: ${intent.position.label}",
                        description = "Notifications now appear at the ${intent.position.label.lowercase()} of the screen. Swipe to dismiss.",
                        tone = RigToastTone.INFO,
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
                    val (granted, message) = grantPermission()
                    sendEffect(
                        PocketRigEffect.ShowToast(
                            title = if (granted) "Permission Granted" else "Setup Command Copied",
                            description = message,
                            tone = if (granted) RigToastTone.SUCCESS else RigToastTone.WARNING,
                        ),
                    )
                }
            }

            PocketRigIntent.CopyAdbCommand -> {
                sendEffect(
                    PocketRigEffect.CopyToClipboard(
                        label = "ADB Command",
                        text = RigState.ADB_GRANT_COMMAND,
                    ),
                )
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = "ADB Command Copied",
                        description = "Run it once in your computer's terminal or Shizuku.",
                        tone = RigToastTone.SUCCESS,
                    ),
                )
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
                    sendEffect(
                        PocketRigEffect.ShowToast(
                            title = "Wireless ADB Copied",
                            description = cmd,
                            tone = RigToastTone.SUCCESS,
                        ),
                    )
                } else {
                    sendEffect(
                        PocketRigEffect.ShowToast(
                            title = "No Wi-Fi Connection",
                            description = "Connect to Wi-Fi first to copy your wireless ADB address.",
                            tone = RigToastTone.WARNING,
                        ),
                    )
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
                PocketRigEffect.ShowToast(
                    title = "ADB Permission Needed",
                    description = "Grant WRITE_SECURE_SETTINGS via ADB or Root first.",
                    tone = RigToastTone.WARNING,
                ),
            )
            return false
        }
        return true
    }

    private fun sendEffect(effect: PocketRigEffect) {
        _effects.trySend(effect)
    }
}
