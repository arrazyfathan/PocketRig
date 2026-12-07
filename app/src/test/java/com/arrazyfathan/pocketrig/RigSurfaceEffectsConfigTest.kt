package com.arrazyfathan.pocketrig

import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffect
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffectsConfig
import com.arrazyfathan.pocketrig.domain.model.RigSurfacePreset
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RigSurfaceEffectsConfigTest {

    @Test
    fun `fresh install default matches Balanced preset`() {
        val defaultConfig = RigSurfaceEffectsConfig.DEFAULT

        assertEquals(RigSurfacePreset.BALANCED, defaultConfig.activePreset)
        assertEquals(RigSurfaceEffect.BLUR, defaultConfig.topBar)
        assertEquals(RigSurfaceEffect.LIQUID_GLASS, defaultConfig.bottomNav)
        assertEquals(RigSurfaceEffect.BLUR, defaultConfig.toast)
        assertEquals(RigSurfaceEffect.MATERIAL, defaultConfig.cards)
        assertTrue(defaultConfig.requiresFeedHazeSource)
    }

    @Test
    fun `fromKey resolves known keys and falls back safely`() {
        assertEquals(RigSurfaceEffect.LIQUID_GLASS, RigSurfaceEffect.fromKey("liquid_glass"))
        assertEquals(RigSurfaceEffect.BLUR, RigSurfaceEffect.fromKey("blur"))
        assertEquals(RigSurfaceEffect.MATERIAL, RigSurfaceEffect.fromKey("material"))
        assertEquals(
            RigSurfaceEffect.MATERIAL,
            RigSurfaceEffect.fromKey("unknown_key", default = RigSurfaceEffect.MATERIAL)
        )
        assertEquals(
            RigSurfaceEffect.LIQUID_GLASS,
            RigSurfaceEffect.fromKey(null, default = RigSurfaceEffect.LIQUID_GLASS)
        )
    }

    @Test
    fun `presets round-trip through activePreset and custom mix returns null`() {
        RigSurfacePreset.entries.forEach { preset ->
            val config = RigSurfaceEffectsConfig.forPreset(preset)
            assertEquals(preset, config.activePreset)
        }

        val custom = RigSurfaceEffectsConfig.forPreset(RigSurfacePreset.PERFORMANCE)
            .withTarget(RigSurfaceTarget.TOAST, RigSurfaceEffect.LIQUID_GLASS)
        assertNull(custom.activePreset)
        assertEquals(RigSurfaceEffect.LIQUID_GLASS, custom.effectFor(RigSurfaceTarget.TOAST))
        assertEquals(RigSurfaceEffect.MATERIAL, custom.effectFor(RigSurfaceTarget.BOTTOM_NAV))
        assertEquals(RigSurfaceEffect.MATERIAL, custom.effectFor(RigSurfaceTarget.TOP_BAR))
        assertEquals(RigSurfaceEffect.MATERIAL, custom.effectFor(RigSurfaceTarget.CARDS))
    }

    @Test
    fun `requiresFeedHazeSource disables capture when all overlay surfaces use Material`() {
        val performance = RigSurfaceEffectsConfig.forPreset(RigSurfacePreset.PERFORMANCE)
        assertFalse(performance.requiresFeedHazeSource)

        val cardsGlassOnly = performance.withTarget(RigSurfaceTarget.CARDS, RigSurfaceEffect.LIQUID_GLASS)
        assertFalse(cardsGlassOnly.requiresFeedHazeSource)

        val navBlur = performance.withTarget(RigSurfaceTarget.BOTTOM_NAV, RigSurfaceEffect.BLUR)
        assertTrue(navBlur.requiresFeedHazeSource)

        val topBarGlass = performance.withTarget(RigSurfaceTarget.TOP_BAR, RigSurfaceEffect.LIQUID_GLASS)
        assertTrue(topBarGlass.requiresFeedHazeSource)

        val toastBlur = performance.withTarget(RigSurfaceTarget.TOAST, RigSurfaceEffect.BLUR)
        assertTrue(toastBlur.requiresFeedHazeSource)
    }
}
