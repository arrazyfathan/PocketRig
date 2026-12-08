package com.arrazyfathan.pocketrig.presentation.mvi

import androidx.annotation.StringRes
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigColorVisionMode
import com.arrazyfathan.pocketrig.domain.usecase.ObserveRigStateUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateNetworkQaUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateQaInspectorUseCase
import com.arrazyfathan.pocketrig.presentation.components.RigToastTone
import com.arrazyfathan.pocketrig.presentation.util.UiText
import com.arrazyfathan.pocketrig.presentation.util.descRes
import com.arrazyfathan.pocketrig.presentation.util.labelRes

/**
 * Focused intent handler for QA Inspector, Accessibility / Vision QA, and Network QA controls,
 * keeping [PocketRigViewModel] concise and modular.
 */
class QaInspectorIntentHandler(
    private val observeRigState: ObserveRigStateUseCase,
    private val updateQaInspector: UpdateQaInspectorUseCase,
    private val updateNetworkQa: UpdateNetworkQaUseCase
) {
    private var hasPromptedNotificationPermission = false

    fun handle(
        intent: PocketRigIntent,
        withSecurePermission: (() -> Unit) -> Unit,
        sendEffect: (PocketRigEffect) -> Unit
    ): Boolean {
        when (intent) {
            is PocketRigIntent.SetShowTaps -> handleShowTaps(intent.enabled, sendEffect)

            is PocketRigIntent.SetPointerLocation -> handlePointerLocation(intent.enabled, sendEffect)

            is PocketRigIntent.SetForceRtl -> handleForceRtl(intent.enabled, withSecurePermission, sendEffect)

            is PocketRigIntent.SetDontKeepActivities ->
                handleDontKeepActivities(intent.enabled, withSecurePermission, sendEffect)

            is PocketRigIntent.SetShowBackgroundAnrs ->
                handleShowBackgroundAnrs(intent.enabled, withSecurePermission, sendEffect)

            is PocketRigIntent.SelectColorVisionMode ->
                handleSelectColorVisionMode(intent.mode, withSecurePermission, sendEffect)

            is PocketRigIntent.SetHighContrastText ->
                handleHighContrastText(intent.enabled, withSecurePermission, sendEffect)

            is PocketRigIntent.SetBoldText -> handleBoldText(intent.enabled, withSecurePermission, sendEffect)

            is PocketRigIntent.SelectFontScale -> handleSelectFontScale(intent.scale, sendEffect)

            PocketRigIntent.ResetQaOverlays -> handleResetQaOverlays(sendEffect)

            is PocketRigIntent.ToggleTargetNetworkPackage -> handleToggleTargetPackage(intent.packageName)

            PocketRigIntent.ClearTargetNetworkPackages -> updateNetworkQa.setTargetPackages(emptySet())

            is PocketRigIntent.SetOfflineNetworkSimulation ->
                handleSetOfflineNetworkSimulation(intent.enabled, sendEffect)

            is PocketRigIntent.OnVpnConsentResult -> handleVpnConsentResult(intent.granted, sendEffect)

            PocketRigIntent.RequestNotificationPermission -> handleRequestNotificationPermission(sendEffect)

            is PocketRigIntent.OnNotificationPermissionResult ->
                handleNotificationPermissionResult(intent.continueOfflineStart, sendEffect)

            else -> return false
        }
        return true
    }

    private fun handleShowTaps(enabled: Boolean, sendEffect: (PocketRigEffect) -> Unit) {
        if (!requireWriteSettings(R.string.toast_write_settings_show_taps_desc, sendEffect)) return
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

    private fun handlePointerLocation(enabled: Boolean, sendEffect: (PocketRigEffect) -> Unit) {
        if (!requireWriteSettings(R.string.toast_write_settings_pointer_desc, sendEffect)) return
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

    private fun handleForceRtl(
        enabled: Boolean,
        withSecurePermission: (() -> Unit) -> Unit,
        sendEffect: (PocketRigEffect) -> Unit
    ) {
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

    private fun handleDontKeepActivities(
        enabled: Boolean,
        withSecurePermission: (() -> Unit) -> Unit,
        sendEffect: (PocketRigEffect) -> Unit
    ) {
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

    private fun handleShowBackgroundAnrs(
        enabled: Boolean,
        withSecurePermission: (() -> Unit) -> Unit,
        sendEffect: (PocketRigEffect) -> Unit
    ) {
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

    private fun handleSelectColorVisionMode(
        mode: RigColorVisionMode,
        withSecurePermission: (() -> Unit) -> Unit,
        sendEffect: (PocketRigEffect) -> Unit
    ) {
        withSecurePermission {
            if (updateQaInspector.setColorVisionMode(mode)) {
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = UiText.StringResource(
                            if (mode.isEnabled) {
                                R.string.toast_color_vision_on_title
                            } else {
                                R.string.toast_color_vision_off_title
                            },
                            UiText.StringResource(mode.labelRes())
                        ),
                        description = UiText.StringResource(mode.descRes()),
                        tone = if (mode.isEnabled) RigToastTone.INFO else RigToastTone.SUCCESS
                    )
                )
            }
        }
    }

    private fun handleHighContrastText(
        enabled: Boolean,
        withSecurePermission: (() -> Unit) -> Unit,
        sendEffect: (PocketRigEffect) -> Unit
    ) {
        withSecurePermission {
            if (updateQaInspector.setHighContrastText(enabled)) {
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = UiText.StringResource(
                            if (enabled) {
                                R.string.toast_high_contrast_on_title
                            } else {
                                R.string.toast_high_contrast_off_title
                            }
                        ),
                        description = UiText.StringResource(
                            if (enabled) {
                                R.string.toast_high_contrast_on_desc
                            } else {
                                R.string.toast_high_contrast_off_desc
                            }
                        ),
                        tone = if (enabled) RigToastTone.INFO else RigToastTone.SUCCESS
                    )
                )
            }
        }
    }

    private fun handleBoldText(
        enabled: Boolean,
        withSecurePermission: (() -> Unit) -> Unit,
        sendEffect: (PocketRigEffect) -> Unit
    ) {
        withSecurePermission {
            if (updateQaInspector.setBoldText(enabled)) {
                sendEffect(
                    PocketRigEffect.ShowToast(
                        title = UiText.StringResource(
                            if (enabled) {
                                R.string.toast_bold_text_on_title
                            } else {
                                R.string.toast_bold_text_off_title
                            }
                        ),
                        description = UiText.StringResource(
                            if (enabled) {
                                R.string.toast_bold_text_on_desc
                            } else {
                                R.string.toast_bold_text_off_desc
                            }
                        ),
                        tone = if (enabled) RigToastTone.INFO else RigToastTone.SUCCESS
                    )
                )
            }
        }
    }

    private fun handleSelectFontScale(scale: Float, sendEffect: (PocketRigEffect) -> Unit) {
        if (!requireWriteSettings(R.string.toast_write_settings_font_desc, sendEffect)) return
        updateQaInspector.setFontScale(scale)
    }

    private fun handleResetQaOverlays(sendEffect: (PocketRigEffect) -> Unit) {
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
            updateQaInspector.setColorVisionMode(RigColorVisionMode.OFF)
            updateQaInspector.setHighContrastText(false)
            updateQaInspector.setBoldText(false)
        }
        updateNetworkQa.stopOfflineSimulation()
        sendEffect(
            PocketRigEffect.ShowToast(
                title = UiText.StringResource(R.string.toast_qa_reset_title),
                description = UiText.StringResource(R.string.toast_qa_reset_desc),
                tone = RigToastTone.SUCCESS
            )
        )
    }

    private fun handleToggleTargetPackage(packageName: String) {
        val current = observeRigState.current().targetNetworkPackages
        val updated = if (packageName in current) current - packageName else current + packageName
        updateNetworkQa.setTargetPackages(updated)
    }

    private fun handleSetOfflineNetworkSimulation(enabled: Boolean, sendEffect: (PocketRigEffect) -> Unit) {
        if (!enabled) {
            updateNetworkQa.stopOfflineSimulation()
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(R.string.toast_network_offline_off_title),
                    description = UiText.StringResource(R.string.toast_network_offline_off_desc),
                    tone = RigToastTone.INFO
                )
            )
            return
        }

        val current = observeRigState.current()
        if (current.targetNetworkPackages.isEmpty()) {
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(R.string.toast_network_select_app_title),
                    description = UiText.StringResource(R.string.toast_network_select_app_desc),
                    tone = RigToastTone.WARNING
                )
            )
            return
        }

        if (!current.hasNotificationPermission && !hasPromptedNotificationPermission) {
            hasPromptedNotificationPermission = true
            sendEffect(PocketRigEffect.RequestNotificationPermission(continueOfflineStart = true))
            return
        }

        proceedStartOfflineSimulation(sendEffect)
    }

    private fun handleRequestNotificationPermission(sendEffect: (PocketRigEffect) -> Unit) {
        if (!hasPromptedNotificationPermission) {
            hasPromptedNotificationPermission = true
            sendEffect(PocketRigEffect.RequestNotificationPermission(continueOfflineStart = false))
        } else {
            sendEffect(PocketRigEffect.LaunchNotificationSettings)
        }
    }

    private fun handleNotificationPermissionResult(
        continueOfflineStart: Boolean,
        sendEffect: (PocketRigEffect) -> Unit
    ) {
        observeRigState.refresh()
        if (continueOfflineStart) {
            proceedStartOfflineSimulation(sendEffect)
        }
    }

    private fun proceedStartOfflineSimulation(sendEffect: (PocketRigEffect) -> Unit) {
        if (updateNetworkQa.needsVpnConsent()) {
            sendEffect(PocketRigEffect.RequestVpnConsent)
            return
        }

        if (updateNetworkQa.startOfflineSimulation()) {
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(R.string.toast_network_offline_on_title),
                    description = UiText.StringResource(R.string.toast_network_offline_on_desc),
                    tone = RigToastTone.WARNING
                )
            )
        } else {
            sendEffect(PocketRigEffect.RequestVpnConsent)
        }
    }

    private fun handleVpnConsentResult(granted: Boolean, sendEffect: (PocketRigEffect) -> Unit) {
        if (!granted) {
            updateNetworkQa.stopOfflineSimulation()
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(R.string.toast_network_vpn_denied_title),
                    description = UiText.StringResource(R.string.toast_network_vpn_denied_desc),
                    tone = RigToastTone.WARNING
                )
            )
            return
        }

        if (updateNetworkQa.startOfflineSimulation()) {
            sendEffect(
                PocketRigEffect.ShowToast(
                    title = UiText.StringResource(R.string.toast_network_offline_on_title),
                    description = UiText.StringResource(R.string.toast_network_offline_on_desc),
                    tone = RigToastTone.WARNING
                )
            )
        }
    }

    private fun requireWriteSettings(@StringRes descriptionRes: Int, sendEffect: (PocketRigEffect) -> Unit): Boolean {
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
}
