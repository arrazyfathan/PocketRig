package com.arrazyfathan.pocketrig.presentation.mvi

import androidx.annotation.StringRes
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigColorVisionMode
import com.arrazyfathan.pocketrig.domain.usecase.ObserveRigStateUseCase
import com.arrazyfathan.pocketrig.domain.usecase.UpdateQaInspectorUseCase
import com.arrazyfathan.pocketrig.presentation.components.RigToastTone
import com.arrazyfathan.pocketrig.presentation.util.UiText
import com.arrazyfathan.pocketrig.presentation.util.descRes
import com.arrazyfathan.pocketrig.presentation.util.labelRes

/**
 * Focused intent handler for QA Inspector & Accessibility / Vision QA controls,
 * keeping [PocketRigViewModel] concise and modular.
 */
class QaInspectorIntentHandler(
    private val observeRigState: ObserveRigStateUseCase,
    private val updateQaInspector: UpdateQaInspectorUseCase
) {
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
        sendEffect(
            PocketRigEffect.ShowToast(
                title = UiText.StringResource(R.string.toast_qa_reset_title),
                description = UiText.StringResource(R.string.toast_qa_reset_desc),
                tone = RigToastTone.SUCCESS
            )
        )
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
