package com.arrazyfathan.pocketrig

import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.model.RigSectionTab
import com.arrazyfathan.pocketrig.domain.model.RigState
import com.arrazyfathan.pocketrig.presentation.mvi.PocketRigUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PocketRigMviTest {

    @Test
    fun `RigState nextScaleInCycle advances through daily and slow-mo QA presets and wraps`() {
        val scales = RigState.AVAILABLE_SCALES
        assertEquals(listOf(0.0f, 0.25f, 0.5f, 1.0f, 2.0f, 5.0f), scales)

        assertEquals(0.25f, RigState.nextScaleInCycle(0.0f, scales), 0.001f)
        assertEquals(0.5f, RigState.nextScaleInCycle(0.25f, scales), 0.001f)
        assertEquals(1.0f, RigState.nextScaleInCycle(0.5f, scales), 0.001f)
        assertEquals(2.0f, RigState.nextScaleInCycle(1.0f, scales), 0.001f)
        assertEquals(5.0f, RigState.nextScaleInCycle(2.0f, scales), 0.001f)
        assertEquals(0.0f, RigState.nextScaleInCycle(5.0f, scales), 0.001f)
    }

    @Test
    fun `RigProfile nextInCycle transitions POCKET_SAFE to DESK_RIG to QA_INSPECTOR`() {
        assertEquals(RigProfile.DESK_RIG, RigProfile.POCKET_SAFE.nextInCycle())
        assertEquals(RigProfile.QA_INSPECTOR, RigProfile.DESK_RIG.nextInCycle())
        assertEquals(RigProfile.POCKET_SAFE, RigProfile.QA_INSPECTOR.nextInCycle())
    }

    @Test
    fun `resolveChannelTargets uses uniform scale when perChannelEnabled is false`() {
        val (win, trans, anim) = RigState.resolveChannelTargets(
            perChannelEnabled = false,
            uniformTarget = 0.5f,
            windowTarget = 0.25f,
            transitionTarget = 0.35f,
            animatorTarget = 1.0f
        )
        assertEquals(0.5f, win, 0.001f)
        assertEquals(0.5f, trans, 0.001f)
        assertEquals(0.5f, anim, 0.001f)
    }

    @Test
    fun `resolveChannelTargets uses independent scales when perChannelEnabled is true`() {
        val (win, trans, anim) = RigState.resolveChannelTargets(
            perChannelEnabled = true,
            uniformTarget = 0.5f,
            windowTarget = 0.25f,
            transitionTarget = 0.5f,
            animatorTarget = 2.0f
        )
        assertEquals(0.25f, win, 0.001f)
        assertEquals(0.5f, trans, 0.001f)
        assertEquals(2.0f, anim, 0.001f)
    }

    @Test
    fun `default PocketRigUiState starts in POCKET_SAFE and WORKSTATION tab`() {
        val defaultState = PocketRigUiState()
        assertEquals(RigProfile.POCKET_SAFE, defaultState.rig.activeProfile)
        assertEquals(RigSectionTab.WORKSTATION, defaultState.selectedTab)
        assertTrue(defaultState.rig.isAutoLockEnabled)
        assertEquals(
            "adb shell pm grant com.arrazyfathan.pocketrig android.permission.WRITE_SECURE_SETTINGS",
            RigState.ADB_GRANT_COMMAND
        )
        assertFalse(defaultState.rig.isDontKeepActivitiesEnabled)
        assertFalse(defaultState.rig.isShowBackgroundAnrsEnabled)
        assertFalse(defaultState.rig.hasActiveQaControls)
    }

    @Test
    fun `hasActiveQaControls reflects Lifecycle and ANR Stress flags`() {
        assertFalse(RigState().hasActiveQaControls)
        assertTrue(RigState(isDontKeepActivitiesEnabled = true).hasActiveQaControls)
        assertTrue(RigState(isShowBackgroundAnrsEnabled = true).hasActiveQaControls)
    }
}
