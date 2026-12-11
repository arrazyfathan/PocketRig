package com.arrazyfathan.pocketrig.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.domain.model.RigColorTheme
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffect
import com.arrazyfathan.pocketrig.domain.model.RigSurfaceEffectsConfig
import com.arrazyfathan.pocketrig.domain.model.RigSurfacePreset
import com.arrazyfathan.pocketrig.domain.model.RigToastPosition
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigSurfaceEffects
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import com.arrazyfathan.pocketrig.presentation.theme.RigInkBase
import com.arrazyfathan.pocketrig.presentation.theme.RigLiquidGlassDarkInk
import com.arrazyfathan.pocketrig.presentation.theme.RigStatusSuccess
import com.arrazyfathan.pocketrig.presentation.theme.RigStatusWarning
import com.arrazyfathan.pocketrig.presentation.theme.RigToastDarkBg
import com.arrazyfathan.pocketrig.presentation.theme.RigToastLightBg
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass
import dev.chrisbanes.haze.glass.hazeGlassContainer
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class RigToastTone {
    SUCCESS,
    INFO,
    WARNING
}

@Immutable
data class RigToastMessage(
    val id: Long,
    val title: String,
    val description: String,
    val tone: RigToastTone = RigToastTone.INFO,
    val durationMs: Long = 3800L
)

@Stable
class RigToastController {
    private var nextId = 1L
    private val _toasts = mutableStateListOf<RigToastMessage>()
    val toasts: List<RigToastMessage> get() = _toasts

    fun show(title: String, description: String, tone: RigToastTone = RigToastTone.INFO, durationMs: Long = 3800L) {
        val toast = RigToastMessage(
            id = nextId++,
            title = title,
            description = description,
            tone = tone,
            durationMs = durationMs
        )
        _toasts.add(0, toast)
        while (_toasts.size > MAX_STACK_HISTORY) {
            _toasts.removeAt(_toasts.lastIndex)
        }
    }

    fun dismiss(id: Long) {
        _toasts.removeAll { it.id == id }
    }

    fun dismissAll() {
        _toasts.clear()
    }

    companion object {
        private const val MAX_STACK_HISTORY = 5
    }
}

@Composable
fun rememberRigToastController(): RigToastController = remember { RigToastController() }

/**
 * Sonner-inspired stacked toast notification host backed by Haze Glass Containers
 * (`Modifier.hazeGlassContainer`). Stacked toasts fuse into a unified frosted liquid glass
 * cluster and liquid-separate into floating squircle glass cards when expanded.
 */
@Composable
fun RigToastStackHost(
    hazeState: HazeState,
    controller: RigToastController,
    position: RigToastPosition,
    modifier: Modifier = Modifier,
    initialExpanded: Boolean = false
) {
    val visibleToasts = controller.toasts.take(3)
    var isExpanded by remember { mutableStateOf(initialExpanded) }
    val itemHeightsPx = remember { mutableStateMapOf<Long, Int>() }
    val density = LocalDensity.current

    LaunchedEffect(visibleToasts.size) {
        if (visibleToasts.size <= 1) {
            isExpanded = false
        }
        val activeIds = visibleToasts.map { it.id }.toSet()
        itemHeightsPx.keys.retainAll(activeIds)
    }

    if (visibleToasts.isEmpty()) return

    val defaultCardHeightPx = with(density) { 64.dp.roundToPx() }
    val expandedGapPx = with(density) { 16.dp.roundToPx() }
    val collapsedStepPx = with(density) { 11.dp.roundToPx() }
    val isTop = position == RigToastPosition.TOP

    val stackAlignment = if (isTop) Alignment.TopCenter else Alignment.BottomCenter

    // Compute exact measured container height so every card stays inside hit-test bounds
    val totalHeightPx = if (isExpanded) {
        visibleToasts.sumOf { itemHeightsPx[it.id] ?: defaultCardHeightPx } +
            (visibleToasts.size - 1).coerceAtLeast(0) * expandedGapPx
    } else {
        val frontHeight = itemHeightsPx[visibleToasts.first().id] ?: defaultCardHeightPx
        frontHeight + (visibleToasts.size - 1).coerceAtLeast(0) * collapsedStepPx
    }
    val targetHeightDp = with(density) { totalHeightPx.toDp() }
    val animatedContainerHeightDp by animateDpAsState(
        targetValue = targetHeightDp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "toastHostHeight"
    )

    // Share one remembered GlassStyle instance across all members so hazeGlassContainer
    // can seamlessly merge overlapping stacked cards and split them on expand.
    val palette = LocalRigPalette.current
    val toastEffect = LocalRigSurfaceEffects.current.toast
    val useDarkGlass = palette.isDark
    val cardShape = remember { ContinuousRoundedCornerShape(22.dp) }
    val toastGlassStyle = rememberFrostedLiquidGlassStyle(
        shape = cardShape,
        tintAlpha = if (useDarkGlass) 0.76f else 0.74f,
        isDark = useDarkGlass
    )
    val toastBlurStyle = rememberFrostedBlurStyle(
        tintAlpha = if (useDarkGlass) 0.78f else 0.76f,
        isDark = useDarkGlass
    )
    val containerTransitionSpec = remember {
        spring<Float>(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessMediumLow
        )
    }

    Box(
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .heightIn(min = animatedContainerHeightDp.coerceAtLeast(0.dp))
            .then(
                if (toastEffect == RigSurfaceEffect.LIQUID_GLASS) {
                    Modifier.hazeGlassContainer(
                        mergeDistance = 12.dp,
                        memberTransitionSpec = containerTransitionSpec
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = stackAlignment
    ) {
        // Render oldest -> newest so index 0 (front toast) sits visually and interactively on top
        visibleToasts.asReversed().forEach { toast ->
            val stackIndex = visibleToasts.indexOfFirst { it.id == toast.id }.coerceAtLeast(0)
            val expandedOffsetPx = (0 until stackIndex).sumOf { idx ->
                (itemHeightsPx[visibleToasts[idx].id] ?: defaultCardHeightPx) + expandedGapPx
            }
            val targetOffsetPx = if (isExpanded) expandedOffsetPx else stackIndex * collapsedStepPx
            val signedOffsetDp = with(density) {
                (if (isTop) targetOffsetPx else -targetOffsetPx).toDp()
            }

            key(toast.id) {
                RigToastCard(
                    hazeState = hazeState,
                    toastEffect = toastEffect,
                    cardShape = cardShape,
                    glassStyle = toastGlassStyle,
                    blurStyle = toastBlurStyle,
                    useDarkGlass = useDarkGlass,
                    toast = toast,
                    stackIndex = stackIndex,
                    totalVisible = visibleToasts.size,
                    isExpanded = isExpanded,
                    targetStackOffsetDp = signedOffsetDp,
                    position = position,
                    onHeightMeasured = { measuredPx ->
                        if (measuredPx > 0 && itemHeightsPx[toast.id] != measuredPx) {
                            itemHeightsPx[toast.id] = measuredPx
                        }
                    },
                    onToggleExpand = {
                        if (visibleToasts.size > 1) {
                            isExpanded = !isExpanded
                        }
                    },
                    onDismiss = { controller.dismiss(toast.id) }
                )
            }
        }
    }
}

@Composable
private fun RigToastCard(
    hazeState: HazeState,
    toastEffect: RigSurfaceEffect,
    cardShape: ContinuousRoundedCornerShape,
    glassStyle: GlassStyle,
    blurStyle: HazeBlurStyle,
    useDarkGlass: Boolean,
    toast: RigToastMessage,
    stackIndex: Int,
    totalVisible: Int,
    isExpanded: Boolean,
    targetStackOffsetDp: androidx.compose.ui.unit.Dp,
    position: RigToastPosition,
    onHeightMeasured: (Int) -> Unit,
    onToggleExpand: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRigPalette.current
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestOnDismiss by rememberUpdatedState(onDismiss)
    val latestOnToggleExpand by rememberUpdatedState(onToggleExpand)

    val isTop = position == RigToastPosition.TOP
    val isInspection = LocalInspectionMode.current

    // Enter / exit transition (starts from scale 0.94 + edge slide — never scale 0)
    val enterOffsetPx = with(density) { (if (isTop) -36.dp else 36.dp).toPx() }
    val enterProgress = remember(toast.id) { Animatable(if (isInspection) 1f else 0f) }
    var isDismissing by remember(toast.id) { mutableStateOf(false) }

    // Drag gesture state
    val dragX = remember(toast.id) { Animatable(0f) }
    val dragY = remember(toast.id) { Animatable(0f) }
    var isDragging by remember(toast.id) { mutableStateOf(false) }
    var dragStartTimeMs by remember(toast.id) { mutableLongStateOf(0L) }

    LaunchedEffect(toast.id) {
        if (!isInspection) {
            enterProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.84f,
                    stiffness = 460f
                )
            )
        }
    }

    // Auto-dismiss timer: pauses while dragging or expanded.
    // IMPORTANT: `isDismissing` is intentionally NOT a key here so setting it true does not cancel the exit animation.
    LaunchedEffect(toast.id, isDragging, isExpanded) {
        if (isInspection) return@LaunchedEffect
        if (!isDragging && !isExpanded && !isDismissing) {
            delay(toast.durationMs.milliseconds)
            if (!isDismissing) {
                isDismissing = true
                enterProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
                )
                latestOnDismiss()
            }
        }
    }

    // Stacked depth vs expanded fan-out targets:
    // For translucent Glass/Blur modes, keep glass surface alpha uniform (1f) and fade back-card inner content out
    // while collapsed so underlying text/icons never bleed through. For opaque Material cards, fade depth normally.
    val isTranslucentMode = toastEffect != RigSurfaceEffect.MATERIAL
    val targetScale = if (isExpanded) 1f else (1f - stackIndex * 0.045f).coerceAtLeast(0.90f)
    val targetStackAlpha = if (isTranslucentMode || isExpanded) {
        1f
    } else {
        (1f - stackIndex * 0.16f).coerceAtLeast(0.66f)
    }
    val targetContentAlpha = if (!isTranslucentMode || isExpanded || stackIndex == 0) 1f else 0f

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "toastStackScale"
    )
    val animatedStackOffsetDp by animateDpAsState(
        targetValue = targetStackOffsetDp,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow),
        label = "toastStackOffset"
    )
    val animatedStackAlpha by animateFloatAsState(
        targetValue = targetStackAlpha,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "toastStackAlpha"
    )
    val animatedContentAlpha by animateFloatAsState(
        targetValue = targetContentAlpha,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "toastContentAlpha"
    )

    val horizontalDismissThresholdPx = with(density) { 80.dp.toPx() }
    val verticalDismissThresholdPx = with(density) { 38.dp.toPx() }
    val flingOutX = with(density) { 360.dp.toPx() }
    val flingOutY = with(density) { 120.dp.toPx() }
    val stackOffsetPx = with(density) { animatedStackOffsetDp.toPx() }

    val canSwipe = (stackIndex == 0 || isExpanded) && !isDismissing
    val cardInteractionSource = remember(toast.id) { MutableInteractionSource() }

    // Polarity: Glass/Blur match theme (dark smoked glass on dark themes, frosted white on light themes);
    // Material Solid uses inverted high-contrast cards (#F6F7FC on dark themes, #121521 on light themes).
    val useWhiteInk = if (isTranslucentMode) useDarkGlass else !useDarkGlass
    val titleColor = if (useWhiteInk) Color.White else RigLiquidGlassDarkInk
    val descColor = if (useWhiteInk) Color.White.copy(alpha = 0.74f) else RigLiquidGlassDarkInk.copy(alpha = 0.68f)
    val badgeBgColor = if (useWhiteInk) Color.White.copy(alpha = 0.14f) else RigLiquidGlassDarkInk.copy(alpha = 0.09f)
    val badgeTextColor = if (useWhiteInk) Color.White.copy(alpha = 0.84f) else RigLiquidGlassDarkInk.copy(alpha = 0.76f)

    val surfaceModifier = buildToastSurfaceModifier(
        toastEffect = toastEffect,
        hazeState = hazeState,
        cardShape = cardShape,
        glassStyle = glassStyle,
        blurStyle = blurStyle,
        interactionSource = cardInteractionSource,
        useDarkGlass = useDarkGlass,
        isFrontCard = stackIndex == 0
    )

    val (toneBg, toneIconTint, toneIcon) = when (toast.tone) {
        RigToastTone.SUCCESS -> Triple(RigStatusSuccess, Color.White, RigIcons.ShieldCheck)
        RigToastTone.INFO -> Triple(palette.primaryAccent, palette.onPrimaryAccent, RigIcons.Bolt)
        RigToastTone.WARNING -> Triple(RigStatusWarning, Color.White, Icons.Filled.Warning)
    }

    val swipeFade = 1f - (
        (abs(dragX.value) / (horizontalDismissThresholdPx * 2.2f))
            .coerceAtLeast(
                ((if (isTop) -dragY.value else dragY.value) / (verticalDismissThresholdPx * 2.2f))
                    .coerceAtLeast(0f)
            )
        ).coerceIn(0f, 0.85f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { size -> onHeightMeasured(size.height) }
            // Move actual layout bounds for stacked/expanded offsets so every card's hit-testing
            // and hazeGlassContainer merge geometry match its visual position
            .offset { IntOffset(0, stackOffsetPx.roundToInt()) }
            .graphicsLayer {
                val progress = enterProgress.value
                val entryScale = 0.94f + 0.06f * progress
                scaleX = animatedScale * entryScale
                scaleY = animatedScale * entryScale
                translationX = dragX.value
                translationY = (1f - progress) * enterOffsetPx + dragY.value
                rotationZ = (dragX.value / 110f).coerceIn(-4f, 4f)
                alpha = (animatedStackAlpha * progress * swipeFade).coerceIn(0f, 1f)
            }
            .then(surfaceModifier)
            .pointerInput(toast.id, position, canSwipe) {
                if (!canSwipe) return@pointerInput
                detectDragGestures(
                    onDragStart = {
                        isDragging = true
                        dragStartTimeMs = System.currentTimeMillis()
                    },
                    onDragCancel = {
                        isDragging = false
                        scope.launch {
                            launch {
                                dragX.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.78f, stiffness = 480f)
                                )
                            }
                            launch {
                                dragY.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.78f, stiffness = 480f)
                                )
                            }
                        }
                    },
                    onDragEnd = {
                        isDragging = false
                        if (isDismissing) return@detectDragGestures
                        val elapsedMs = (System.currentTimeMillis() - dragStartTimeMs).coerceAtLeast(16L)
                        val curX = dragX.value
                        val curY = dragY.value
                        val dismissVertical = if (isTop) -curY else curY
                        val totalDist = hypot(curX.toDouble(), dismissVertical.coerceAtLeast(0f).toDouble()).toFloat()
                        val velocityPxPerMs = totalDist / elapsedMs

                        val shouldDismissHorizontal =
                            abs(curX) >= horizontalDismissThresholdPx ||
                                (abs(curX) > abs(curY) && abs(curX) > 24f && velocityPxPerMs >= 0.42f)
                        val shouldDismissVertical =
                            dismissVertical >= verticalDismissThresholdPx ||
                                (dismissVertical > abs(curX) && dismissVertical > 18f && velocityPxPerMs >= 0.38f)

                        if (shouldDismissHorizontal || shouldDismissVertical) {
                            isDismissing = true
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            scope.launch {
                                if (shouldDismissHorizontal) {
                                    val dir = if (curX == 0f) 1f else sign(curX)
                                    launch {
                                        dragX.animateTo(
                                            targetValue = dir * flingOutX,
                                            animationSpec = tween(190, easing = FastOutSlowInEasing)
                                        )
                                    }
                                    enterProgress.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(190, easing = FastOutSlowInEasing)
                                    )
                                } else {
                                    val dirY = if (isTop) -1f else 1f
                                    launch {
                                        dragY.animateTo(
                                            targetValue = dirY * flingOutY,
                                            animationSpec = tween(190, easing = FastOutSlowInEasing)
                                        )
                                    }
                                    enterProgress.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(190, easing = FastOutSlowInEasing)
                                    )
                                }
                                latestOnDismiss()
                            }
                        } else {
                            scope.launch {
                                launch {
                                    dragX.animateTo(
                                        0f,
                                        spring(dampingRatio = 0.78f, stiffness = 480f)
                                    )
                                }
                                launch {
                                    dragY.animateTo(
                                        0f,
                                        spring(dampingRatio = 0.78f, stiffness = 480f)
                                    )
                                }
                            }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch(start = CoroutineStart.UNDISPATCHED) {
                            dragX.snapTo(dragX.value + dragAmount.x)
                            val proposedY = dragY.value + dragAmount.y
                            // Apply rubber-band damping when pulling away from dismiss edge
                            val isPullingOpposite = if (isTop) proposedY > 0f else proposedY < 0f
                            val dampedY = if (isPullingOpposite) {
                                dragY.value + dragAmount.y * 0.22f
                            } else {
                                proposedY
                            }
                            dragY.snapTo(dampedY)
                        }
                    }
                )
            }
            .clickable(
                interactionSource = cardInteractionSource,
                indication = null,
                onClick = { latestOnToggleExpand() }
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = animatedContentAlpha },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(toneBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = toneIcon,
                    contentDescription = null,
                    tint = toneIconTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = toast.title,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = toast.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = descColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (stackIndex == 0 && !isExpanded && totalVisible > 1) {
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(badgeBgColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "+${totalVisible - 1}",
                        style = MonoTelemetryStyle,
                        color = badgeTextColor
                    )
                }
            }
        }
    }
}

private fun buildToastSurfaceModifier(
    toastEffect: RigSurfaceEffect,
    hazeState: HazeState,
    cardShape: ContinuousRoundedCornerShape,
    glassStyle: GlassStyle,
    blurStyle: HazeBlurStyle,
    interactionSource: MutableInteractionSource,
    useDarkGlass: Boolean,
    isFrontCard: Boolean
): Modifier = when (toastEffect) {
    RigSurfaceEffect.LIQUID_GLASS -> Modifier.hazeGlass(
        input = HazeInput.Sources(hazeState),
        style = glassStyle,
        interactionSource = interactionSource
    )

    RigSurfaceEffect.BLUR -> {
        val blurBorder = if (useDarkGlass) Color.White.copy(alpha = 0.20f) else RigInkBase.copy(alpha = 0.125f)
        Modifier
            .shadow(
                elevation = if (isFrontCard) 12.dp else 5.dp,
                shape = cardShape,
                ambientColor = Color.Black.copy(alpha = 0.16f),
                spotColor = Color.Black.copy(alpha = 0.22f)
            )
            .clip(cardShape)
            .hazeBlur(
                input = HazeInput.Sources(hazeState),
                style = blurStyle
            )
            .border(width = 0.75.dp, color = blurBorder, shape = cardShape)
    }

    RigSurfaceEffect.MATERIAL -> {
        val cardBg = if (useDarkGlass) RigToastLightBg else RigToastDarkBg
        val cardBorder = if (useDarkGlass) RigInkBase.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.16f)
        Modifier
            .shadow(
                elevation = if (isFrontCard) 14.dp else 6.dp,
                shape = cardShape,
                ambientColor = Color.Black.copy(alpha = 0.24f),
                spotColor = Color.Black.copy(alpha = 0.30f)
            )
            .clip(cardShape)
            .background(cardBg)
            .border(width = 1.dp, color = cardBorder, shape = cardShape)
    }
}

@Composable
private fun rememberPreviewToastController(): RigToastController {
    val warningTitle = stringResource(R.string.permission_banner_title)
    val warningDesc = stringResource(R.string.toast_usb_unplug_on_desc)
    val infoTitle = stringResource(R.string.toast_desk_rig_title)
    val infoDesc = stringResource(R.string.toast_desk_rig_desc)
    val successTitle = stringResource(R.string.toast_pocket_safe_title)
    val successDesc = stringResource(R.string.toast_pocket_safe_desc)
    return remember(warningTitle, infoTitle, successTitle) {
        RigToastController().apply {
            show(title = warningTitle, description = warningDesc, tone = RigToastTone.WARNING)
            show(title = infoTitle, description = infoDesc, tone = RigToastTone.INFO)
            show(title = successTitle, description = successDesc, tone = RigToastTone.SUCCESS)
        }
    }
}

@Preview(showBackground = true, name = "Toast Stack · Collapsed Top (Liquid Glass)")
@Composable
private fun RigToastStackCollapsedTopPreview() {
    ComponentPreviewCanvas(
        colorTheme = RigColorTheme.COBALT,
        surfaceEffects = RigSurfaceEffectsConfig.forPreset(RigSurfacePreset.MAX_GLASS)
    ) { hazeState ->
        RigToastStackHost(
            hazeState = hazeState,
            controller = rememberPreviewToastController(),
            position = RigToastPosition.TOP
        )
    }
}

@Preview(showBackground = true, name = "Toast Stack · Expanded Top (Obsidian Blur)")
@Composable
private fun RigToastStackExpandedTopPreview() {
    ComponentPreviewCanvas(
        colorTheme = RigColorTheme.OBSIDIAN,
        surfaceEffects = RigSurfaceEffectsConfig.forPreset(RigSurfacePreset.ALL_BLUR)
    ) { hazeState ->
        RigToastStackHost(
            hazeState = hazeState,
            controller = rememberPreviewToastController(),
            position = RigToastPosition.TOP,
            initialExpanded = true
        )
    }
}

@Preview(showBackground = true, name = "Toast Stack · Bottom Material (Ceramic)")
@Composable
private fun RigToastStackMaterialBottomPreview() {
    ComponentPreviewCanvas(
        colorTheme = RigColorTheme.CERAMIC,
        surfaceEffects = RigSurfaceEffectsConfig.forPreset(RigSurfacePreset.PERFORMANCE)
    ) { hazeState ->
        RigToastStackHost(
            hazeState = hazeState,
            controller = rememberPreviewToastController(),
            position = RigToastPosition.BOTTOM
        )
    }
}
