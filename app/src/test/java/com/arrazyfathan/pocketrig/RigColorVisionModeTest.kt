package com.arrazyfathan.pocketrig

import com.arrazyfathan.pocketrig.domain.model.RigColorVisionMode
import com.arrazyfathan.pocketrig.domain.model.RigState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RigColorVisionModeTest {

    @Test
    fun `fromSystemSettings maps Daltonizer codes when enabled and returns OFF when disabled`() {
        assertNull(RigColorVisionMode.OFF.daltonizerCode)
        assertFalse(RigColorVisionMode.OFF.isEnabled)

        assertEquals(
            RigColorVisionMode.OFF,
            RigColorVisionMode.fromSystemSettings(enabled = false, code = 0)
        )
        assertEquals(
            RigColorVisionMode.OFF,
            RigColorVisionMode.fromSystemSettings(enabled = false, code = 12)
        )
        assertEquals(
            RigColorVisionMode.MONOCHROMACY,
            RigColorVisionMode.fromSystemSettings(enabled = true, code = 0)
        )
        assertEquals(
            RigColorVisionMode.PROTANOMALY,
            RigColorVisionMode.fromSystemSettings(enabled = true, code = 11)
        )
        assertEquals(
            RigColorVisionMode.DEUTERANOMALY,
            RigColorVisionMode.fromSystemSettings(enabled = true, code = 12)
        )
        assertEquals(
            RigColorVisionMode.TRITANOMALY,
            RigColorVisionMode.fromSystemSettings(enabled = true, code = 13)
        )
        assertEquals(
            RigColorVisionMode.OFF,
            RigColorVisionMode.fromSystemSettings(enabled = true, code = 999)
        )
    }

    @Test
    fun `hasActiveQaControls reflects active accessibility and vision flags`() {
        val clean = RigState()
        assertFalse(clean.hasActiveQaControls)

        assertTrue(clean.copy(colorVisionMode = RigColorVisionMode.MONOCHROMACY).hasActiveQaControls)
        assertTrue(clean.copy(colorVisionMode = RigColorVisionMode.DEUTERANOMALY).hasActiveQaControls)
        assertTrue(clean.copy(isHighContrastTextEnabled = true).hasActiveQaControls)
        assertTrue(clean.copy(isBoldTextEnabled = true).hasActiveQaControls)

        val reset = clean.copy(
            colorVisionMode = RigColorVisionMode.OFF,
            isHighContrastTextEnabled = false,
            isBoldTextEnabled = false,
            fontScale = 1.0f
        )
        assertFalse(reset.hasActiveQaControls)
    }
}
