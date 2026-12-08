package com.arrazyfathan.pocketrig.domain.model

/**
 * Android Display Daltonizer (Color Correction) modes mapped to
 * `Settings.Secure.accessibility_display_daltonizer` integer codes.
 */
enum class RigColorVisionMode(val daltonizerCode: Int?) {
    OFF(daltonizerCode = null),
    MONOCHROMACY(daltonizerCode = 0),
    PROTANOMALY(daltonizerCode = 11),
    DEUTERANOMALY(daltonizerCode = 12),
    TRITANOMALY(daltonizerCode = 13);

    val isEnabled: Boolean
        get() = this != OFF

    companion object {
        fun fromSystemSettings(enabled: Boolean, code: Int): RigColorVisionMode {
            if (!enabled) return OFF
            return entries.firstOrNull { it.daltonizerCode == code } ?: OFF
        }
    }
}
