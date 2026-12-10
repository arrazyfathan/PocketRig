package com.arrazyfathan.pocketrig.presentation.adaptive

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RigAdaptiveLayoutTest {

    @Test
    fun `compact phone cover screen resolves to COMPACT mode`() {
        val info = resolveRigLayoutDecision(
            windowWidthDp = 411,
            windowHeightDp = 891,
            isTabletopPosture = false,
            hingeBounds = null
        )

        assertEquals(RigLayoutMode.COMPACT, info.layoutMode)
        assertFalse(info.isWideSheetLayout)
        assertFalse(info.isBookPosture)
        assertFalse(info.isTabletopPosture)
    }

    @Test
    fun `unfolded flat foldable resolves to BENTO with wide sheet layout and vertical rail`() {
        val info = resolveRigLayoutDecision(
            windowWidthDp = 673,
            windowHeightDp = 841,
            isTabletopPosture = false,
            hingeBounds = RigHingeBounds(
                leftPx = 1080,
                topPx = 0,
                rightPx = 1080,
                bottomPx = 2208,
                orientation = RigHingeOrientation.VERTICAL,
                isSeparating = false,
                isHalfOpened = false
            )
        )

        assertEquals(RigLayoutMode.BENTO, info.layoutMode)
        assertTrue(info.usesVerticalNavRail)
        assertTrue(info.isWideSheetLayout)
        assertFalse(info.isBookPosture)
        assertFalse(info.isTabletopPosture)
    }

    @Test
    fun `vertical half-opened foldable resolves to TWO_PANE in book posture`() {
        val info = resolveRigLayoutDecision(
            windowWidthDp = 740,
            windowHeightDp = 841,
            isTabletopPosture = false,
            hingeBounds = RigHingeBounds(
                leftPx = 1080,
                topPx = 0,
                rightPx = 1120,
                bottomPx = 2208,
                orientation = RigHingeOrientation.VERTICAL,
                isSeparating = true,
                isHalfOpened = true
            )
        )

        assertEquals(RigLayoutMode.TWO_PANE, info.layoutMode)
        assertTrue(info.isBookPosture)
        assertFalse(info.isTabletopPosture)
    }

    @Test
    fun `horizontal half-opened foldable resolves to TABLETOP posture`() {
        val info = resolveRigLayoutDecision(
            windowWidthDp = 841,
            windowHeightDp = 673,
            isTabletopPosture = true,
            hingeBounds = RigHingeBounds(
                leftPx = 0,
                topPx = 1020,
                rightPx = 2208,
                bottomPx = 1060,
                orientation = RigHingeOrientation.HORIZONTAL,
                isSeparating = true,
                isHalfOpened = true
            )
        )

        assertEquals(RigLayoutMode.TABLETOP, info.layoutMode)
        assertTrue(info.isTabletopPosture)
        assertFalse(info.isBookPosture)
    }

    @Test
    fun `vertical hinge split snaps cleanly around local hinge with nav rail offset`() {
        // Container starts after a 240px left nav rail; hinge falls at local x = 840..880
        val split = computeVerticalHingeSplit(
            containerWidthPx = 1920,
            localHingeLeftPx = 840f,
            localHingeRightPx = 880f,
            minPaneWidthPx = 600,
            hingeClearancePx = 36,
            defaultGutterPx = 54
        )

        assertTrue(split.isHingeAligned)
        assertEquals(804, split.leftWidthPx)
        assertEquals(112, split.gutterPx)
        assertEquals(1004, split.rightWidthPx)
    }

    @Test
    fun `vertical hinge split falls back to balanced ratio when hinge is too close to edge`() {
        val split = computeVerticalHingeSplit(
            containerWidthPx = 1920,
            localHingeLeftPx = 300f,
            localHingeRightPx = 320f,
            minPaneWidthPx = 600,
            hingeClearancePx = 36,
            defaultGutterPx = 54,
            defaultLeftFraction = 0.43f
        )

        assertFalse(split.isHingeAligned)
        assertEquals(54, split.gutterPx)
        assertEquals(1920 - 54, split.leftWidthPx + split.rightWidthPx)
    }

    @Test
    fun `horizontal hinge split respects local top bar offset instead of blind 50-50`() {
        // Top bar takes 200px, so hinge in content container is at local y = 820..860 of 1800px
        val split = computeHorizontalHingeSplit(
            containerHeightPx = 1800,
            localHingeTopPx = 820f,
            localHingeBottomPx = 860f,
            minTopHeightPx = 500,
            minBottomHeightPx = 500,
            hingeClearancePx = 24
        )

        assertTrue(split.isHingeAligned)
        assertEquals(796, split.topHeightPx)
        assertEquals(884, split.bottomOffsetPx)
        assertEquals(916, split.bottomHeightPx)
    }
}
