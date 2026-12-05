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
    private val grantPermission: GrantPermissionUseCase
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

            is PocketRigIntent.SelectProfile -> handleSelectProfile(intent.profile)

            PocketRigIntent.TogglePrimaryMode -> handleTogglePrimaryMode()

            PocketRigIntent.SafeExitToHome -> handleSafeExitToHome()

            is PocketRigIntent.SetShowTaps -> handleShowTaps(intent.enabled)

            is PocketRigIntent.SetPointerLocation -> handlePointerLocation(intent.enabled)

            is PocketRigIntent.SetForceRtl -> handleForceRtl(intent.enabled)

            is PocketRigIntent.SelectFontScale -> handleSelectFontScale(intent.scale)

            PocketRigIntent.ResetQaOverlays -> handleResetQaOverlays()

            else -> if (!handleWorkstationAndMotionIntent(intent)) {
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
            val (title, desc, tone) = when (profile) {
                RigProfile.POCKET_SAFE -> Triple(
                    "Pocket Safe Active",
                    "Developer Options, ADB & QA overlays are hidden for banking apps.",
                    RigToastTone.SUCCESS
                )

                RigProfile.DESK_RIG -> Triple(
                    "Desk Rig Active",
                    "USB Debugging & Stay Awake are enabled for coding.",
                    RigToastTone.INFO
                )

                RigProfile.QA_INSPECTOR -> Triple(
                    "QA Inspector Active",
                    "Show Taps & 2.0x slow-motion transitions are on.",
                    RigToastTone.WARNING
                )
            }
            sendEffect(PocketRigEffect.ShowToast(title, desc, tone))
        }
    }

    private fun handleTogglePrimaryMode() {
        withSecurePermission {
            val next = switchRigProfile.togglePocketAndDesk()
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = "${next.title} Active",
                    description = if (next == RigProfile.DESK_RIG) {
                        "USB Debugging & Stay Awake enabled."
                    } else {
                        "Developer Options turned off — banking ready."
                    },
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
                    title = "USB Unplug Protection On",
                    description = "Unplugging USB automatically switches back to Pocket Safe.",
                    tone = RigToastTone.SUCCESS
                )
            } else {
                PocketRigEffect.ShowToast(
                    title = "USB Unplug Protection Off",
                    description = "Developer Options will stay as-is when you unplug USB.",
                    tone = RigToastTone.INFO
                )
            }
        )
    }

    private fun handleAutoRevertMinutes(minutes: Int) {
        updateWorkstation.setAutoRevertMinutes(minutes)
        val (title, desc) = when {
            minutes <= 0 -> "Auto-Return Turned Off" to "Pocket Rig will stay in your selected mode."

            minutes == 1 -> "Auto-Return Set (1m)" to "Will switch back to Pocket Safe in 1 minute."

            minutes < 60 -> "Auto-Return Set (${minutes}m)" to "Will switch back to Pocket Safe in $minutes minutes."

            minutes % 60 == 0 -> {
                val h = minutes / 60
                val unit = if (h == 1) "hour" else "hours"
                "Auto-Return Set (${h}h)" to "Will switch back to Pocket Safe in $h $unit."
            }

            else -> {
                val h = minutes / 60
                val m = minutes % 60
                "Auto-Return Set (${h}h ${m}m)" to "Will switch back to Pocket Safe in ${h}h ${m}m."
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
        if (!requireWriteSettings("toggle Show Touch Taps")) return
        if (!updateQaInspector.setShowTaps(enabled)) {
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = "Restricted by Android",
                    description = "Opening Developer Options to toggle Show Taps manually.",
                    tone = RigToastTone.WARNING
                )
            )
            sendEffect(PocketRigEffect.LaunchDeveloperOptions)
        }
    }

    private fun handlePointerLocation(enabled: Boolean) {
        if (!requireWriteSettings("toggle Pointer Coordinates")) return
        if (!updateQaInspector.setPointerLocation(enabled)) {
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = "Restricted by Android",
                    description = "Opening Developer Options to toggle Pointer Coordinates manually.",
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
                        title = if (enabled) "Force RTL Enabled" else "Force RTL Disabled",
                        description = if (enabled) {
                            "Switch or reopen apps to preview mirrored layouts."
                        } else {
                            "Screen layouts restored to Left-to-Right."
                        },
                        tone = if (enabled) RigToastTone.WARNING else RigToastTone.SUCCESS
                    )
                )
            }
        }
    }

    private fun handleSelectFontScale(scale: Float) {
        if (!requireWriteSettings("change system text size")) return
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
        }
        sendEffect(
            PocketRigEffect.ShowToast(
                title = "QA Overlays Reset",
                description = "Touch taps, pointer coordinates, RTL & text size restored.",
                tone = RigToastTone.SUCCESS
            )
        )
    }

    private fun handleAppearanceAndSystemIntent(intent: PocketRigIntent) {
        when (intent) {
            is PocketRigIntent.SetDarkTheme -> repository.setDarkTheme(intent.enabled)

            is PocketRigIntent.SetDynamicColor -> repository.setDynamicColor(intent.enabled)

            is PocketRigIntent.SelectColorTheme -> {
                repository.setColorTheme(intent.theme)
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = "${intent.theme.label} Theme Applied",
                        description = "Colors updated instantly without restarting Pocket Rig.",
                        tone = RigToastTone.SUCCESS
                    )
                )
            }

            is PocketRigIntent.SelectAppIconTheme -> {
                repository.setAppIconTheme(intent.theme)
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = "Updating App Icon",
                        description = "Switching launcher icon to ${intent.theme.label}…",
                        tone = RigToastTone.INFO
                    )
                )
            }

            is PocketRigIntent.SelectToastPosition -> {
                repository.setToastPosition(intent.position)
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = "Toast Position: ${intent.position.label}",
                        description = "Notifications now appear at the ${intent.position.label.lowercase()} " +
                            "of the screen. Swipe to dismiss.",
                        tone = RigToastTone.INFO
                    )
                )
            }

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
                label = "ADB Command",
                text = RigState.ADB_GRANT_COMMAND
            )
        )
        viewModelScope.launch {
            val (granted, message) = grantPermission()
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = if (granted) "Permission Granted" else "Setup Command Copied",
                    description = message,
                    tone = if (granted) RigToastTone.SUCCESS else RigToastTone.WARNING
                )
            )
        }
    }

    private fun handleCopyAdbCommand() {
        sendEffect(
            PocketRigEffect.CopyToClipboard(
                label = "ADB Command",
                text = RigState.ADB_GRANT_COMMAND
            )
        )
        sendEffect(
            PocketRigEffect.ShowToast(
                title = "ADB Command Copied",
                description = "Run it once in your computer's terminal or Shizuku.",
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
                    label = "Wireless ADB",
                    text = cmd
                )
            )
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = "Wireless ADB Copied",
                    description = cmd,
                    tone = RigToastTone.SUCCESS
                )
            )
        } else {
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = "No Wi-Fi Connection",
                    description = "Connect to Wi-Fi first to copy your wireless ADB address.",
                    tone = RigToastTone.WARNING
                )
            )
        }
    }

    private fun requireWriteSettings(actionDescription: String): Boolean {
        if (observeRigState.current().hasWriteSettingsPermission) return true
        sendEffect(
            PocketRigEffect.ShowToast(
                title = "Permission Required",
                description = "Allow 'Modify system settings' once to $actionDescription.",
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
                    title = "ADB Permission Needed",
                    description = "Grant WRITE_SECURE_SETTINGS via ADB or Root first.",
                    tone = RigToastTone.WARNING
                )
            )
            return
        }
        action()
    }

    private fun sendEffect(effect: PocketRigEffect) {
        _effects.trySend(effect)
    }
}
