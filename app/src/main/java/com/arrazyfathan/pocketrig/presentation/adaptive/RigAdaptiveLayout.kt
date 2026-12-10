package com.arrazyfathan.pocketrig.presentation.adaptive

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import kotlin.math.roundToInt

/** Maximum sheet width for modal bottom sheets on unfolded foldables and tablets. */
val RigAdaptiveSheetMaxWidth = 560.dp

/** Maximum outer content container width on extra-wide tablet screens. */
val RigAdaptiveMaxContentWidth = 1240.dp

/** Width of the floating vertical navigation rail on Medium/Expanded windows. */
val RigVerticalNavRailWidth = 76.dp

/** Threshold in dp where Pocket Rig switches from compact single-column to two-pane layout. */
const val RIG_MEDIUM_WIDTH_DP = 600

/** Minimum height in dp required to activate the split tabletop posture layout. */
const val RIG_MIN_TABLETOP_HEIGHT_DP = 480

enum class RigLayoutMode {
    COMPACT,
    BENTO,
    TWO_PANE,
    TABLETOP
}

enum class RigHingeOrientation {
    VERTICAL,
    HORIZONTAL
}

@Immutable
data class RigHingeBounds(
    val leftPx: Int,
    val topPx: Int,
    val rightPx: Int,
    val bottomPx: Int,
    val orientation: RigHingeOrientation,
    val isSeparating: Boolean,
    val isHalfOpened: Boolean
)

@Immutable
data class RigAdaptiveInfo(
    val layoutMode: RigLayoutMode = RigLayoutMode.COMPACT,
    val windowWidthDp: Int = 411,
    val windowHeightDp: Int = 891,
    val isWideSheetLayout: Boolean = false,
    val isBookPosture: Boolean = false,
    val isTabletopPosture: Boolean = false,
    val hingeBounds: RigHingeBounds? = null
) {
    val usesVerticalNavRail: Boolean
        get() = layoutMode == RigLayoutMode.BENTO || layoutMode == RigLayoutMode.TWO_PANE
}

@Immutable
data class VerticalHingeSplit(
    val leftWidthPx: Int,
    val gutterPx: Int,
    val rightWidthPx: Int,
    val isHingeAligned: Boolean
)

@Immutable
data class HorizontalHingeSplit(
    val topHeightPx: Int,
    val hingeGapPx: Int,
    val bottomOffsetPx: Int,
    val bottomHeightPx: Int,
    val isHingeAligned: Boolean
)

val LocalRigAdaptiveInfo = staticCompositionLocalOf { RigAdaptiveInfo() }

/**
 * Pure Kotlin layout decision resolver combining window dimensions, Material 3 Adaptive
 * posture detection, and physical [FoldingFeature] hinge metrics.
 */
fun resolveRigLayoutDecision(
    windowWidthDp: Int,
    windowHeightDp: Int,
    isTabletopPosture: Boolean,
    hingeBounds: RigHingeBounds?
): RigAdaptiveInfo {
    val isHorizontalHalfFold =
        hingeBounds?.orientation == RigHingeOrientation.HORIZONTAL && hingeBounds.isHalfOpened
    val isVerticalBookOrSeparating =
        hingeBounds?.orientation == RigHingeOrientation.VERTICAL &&
            (hingeBounds.isHalfOpened || hingeBounds.isSeparating)
    val tabletopActive = (isTabletopPosture || isHorizontalHalfFold) &&
        windowHeightDp >= RIG_MIN_TABLETOP_HEIGHT_DP

    val layoutMode = when {
        tabletopActive -> RigLayoutMode.TABLETOP
        windowWidthDp >= RIG_MEDIUM_WIDTH_DP && isVerticalBookOrSeparating -> RigLayoutMode.TWO_PANE
        windowWidthDp >= RIG_MEDIUM_WIDTH_DP -> RigLayoutMode.BENTO
        else -> RigLayoutMode.COMPACT
    }

    return RigAdaptiveInfo(
        layoutMode = layoutMode,
        windowWidthDp = windowWidthDp,
        windowHeightDp = windowHeightDp,
        isWideSheetLayout = windowWidthDp >= RIG_MEDIUM_WIDTH_DP,
        isBookPosture = layoutMode == RigLayoutMode.TWO_PANE && hingeBounds?.isHalfOpened == true,
        isTabletopPosture = layoutMode == RigLayoutMode.TABLETOP,
        hingeBounds = hingeBounds
    )
}

/**
 * Computes left/right pane pixel widths for Two-Pane mode, snapping cleanly around any
 * physical vertical hinge in local container coordinates when both panes stay comfortable.
 */
fun computeVerticalHingeSplit(
    containerWidthPx: Int,
    localHingeLeftPx: Float?,
    localHingeRightPx: Float?,
    minPaneWidthPx: Int,
    hingeClearancePx: Int,
    defaultGutterPx: Int,
    defaultLeftFraction: Float = 0.43f
): VerticalHingeSplit {
    if (containerWidthPx <= 0) {
        return VerticalHingeSplit(0, 0, 0, isHingeAligned = false)
    }

    if (localHingeLeftPx != null && localHingeRightPx != null) {
        val leftCandidate = (localHingeLeftPx - hingeClearancePx).roundToInt()
        val rightStart = (localHingeRightPx + hingeClearancePx).roundToInt()
        val rightCandidate = containerWidthPx - rightStart
        if (leftCandidate >= minPaneWidthPx && rightCandidate >= minPaneWidthPx) {
            return VerticalHingeSplit(
                leftWidthPx = leftCandidate,
                gutterPx = (rightStart - leftCandidate).coerceAtLeast(defaultGutterPx),
                rightWidthPx = rightCandidate,
                isHingeAligned = true
            )
        }
    }

    val usableWidth = (containerWidthPx - defaultGutterPx).coerceAtLeast(0)
    val leftWidth = (usableWidth * defaultLeftFraction).roundToInt()
    val rightWidth = (usableWidth - leftWidth).coerceAtLeast(0)
    return VerticalHingeSplit(
        leftWidthPx = leftWidth,
        gutterPx = defaultGutterPx,
        rightWidthPx = rightWidth,
        isHingeAligned = false
    )
}

/**
 * Computes top/bottom pane pixel metrics for Tabletop half-fold posture using local container
 * coordinates of the physical horizontal hinge (never assuming a blind 50/50 split).
 */
fun computeHorizontalHingeSplit(
    containerHeightPx: Int,
    localHingeTopPx: Float?,
    localHingeBottomPx: Float?,
    minTopHeightPx: Int,
    minBottomHeightPx: Int,
    hingeClearancePx: Int,
    defaultTopFraction: Float = 0.44f
): HorizontalHingeSplit {
    if (containerHeightPx <= 0) {
        return HorizontalHingeSplit(0, 0, 0, 0, isHingeAligned = false)
    }

    if (localHingeTopPx != null && localHingeBottomPx != null) {
        val topCandidate = (localHingeTopPx - hingeClearancePx).roundToInt()
        val bottomStart = (localHingeBottomPx + hingeClearancePx).roundToInt()
        val bottomCandidate = containerHeightPx - bottomStart
        if (topCandidate >= minTopHeightPx && bottomCandidate >= minBottomHeightPx) {
            return HorizontalHingeSplit(
                topHeightPx = topCandidate,
                hingeGapPx = (bottomStart - topCandidate).coerceAtLeast(0),
                bottomOffsetPx = bottomStart,
                bottomHeightPx = bottomCandidate,
                isHingeAligned = true
            )
        }
    }

    val gap = hingeClearancePx * 2
    val usableHeight = (containerHeightPx - gap).coerceAtLeast(0)
    val topHeight = (usableHeight * defaultTopFraction).roundToInt()
    val bottomOffset = topHeight + gap
    val bottomHeight = (containerHeightPx - bottomOffset).coerceAtLeast(0)
    return HorizontalHingeSplit(
        topHeightPx = topHeight,
        hingeGapPx = gap,
        bottomOffsetPx = bottomOffset,
        bottomHeightPx = bottomHeight,
        isHingeAligned = false
    )
}

/**
 * Observes both Material 3 Adaptive [currentWindowAdaptiveInfo] and Jetpack WindowManager
 * [FoldingFeature] layout info to produce live foldable-aware [RigAdaptiveInfo].
 */
@Composable
fun rememberRigAdaptiveInfo(): RigAdaptiveInfo {
    val configuration = LocalConfiguration.current
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    val foldingFeature by produceState<FoldingFeature?>(initialValue = null, key1 = activity) {
        if (activity == null) {
            value = null
            return@produceState
        }
        WindowInfoTracker.getOrCreate(activity)
            .windowLayoutInfo(activity)
            .collect { layoutInfo ->
                value = layoutInfo.displayFeatures
                    .filterIsInstance<FoldingFeature>()
                    .firstOrNull()
            }
    }

    val hingeBounds = remember(foldingFeature) {
        foldingFeature?.toRigHingeBounds()
    }

    val windowWidthDp = configuration.screenWidthDp
    val windowHeightDp = configuration.screenHeightDp
    val isTabletop = adaptiveInfo.windowPosture.isTabletop

    return remember(windowWidthDp, windowHeightDp, isTabletop, hingeBounds) {
        resolveRigLayoutDecision(
            windowWidthDp = windowWidthDp,
            windowHeightDp = windowHeightDp,
            isTabletopPosture = isTabletop,
            hingeBounds = hingeBounds
        )
    }
}

private fun FoldingFeature.toRigHingeBounds(): RigHingeBounds = RigHingeBounds(
    leftPx = bounds.left,
    topPx = bounds.top,
    rightPx = bounds.right,
    bottomPx = bounds.bottom,
    orientation = if (orientation == FoldingFeature.Orientation.VERTICAL) {
        RigHingeOrientation.VERTICAL
    } else {
        RigHingeOrientation.HORIZONTAL
    },
    isSeparating = isSeparating,
    isHalfOpened = state == FoldingFeature.State.HALF_OPENED
)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
