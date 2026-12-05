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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.arrazyfathan.pocketrig.domain.model.RigToastPosition
import com.arrazyfathan.pocketrig.presentation.theme.LocalRigPalette
import com.arrazyfathan.pocketrig.presentation.theme.MonoTelemetryStyle
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sign

enum class RigToastTone {
    SUCCESS,
    INFO,
    WARNING,
}

@Immutable
data class RigToastMessage(
    val id: Long,
    val title: String,
    val description: String,
    val tone: RigToastTone = RigToastTone.INFO,
    val durationMs: Long = 3800L,
)

@Stable
class RigToastController {
    private var nextId = 1L
    private val _toasts = mutableStateListOf<RigToastMessage>()
    val toasts: List<RigToastMessage> get() = _toasts

    fun show(
        title: String,
        description: String,
        tone: RigToastTone = RigToastTone.INFO,
        durationMs: Long = 3800L,
    ) {
        val toast = RigToastMessage(
            id = nextId++,
            title = title,
            description = description,
            tone = tone,
            durationMs = durationMs,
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
 * Sonner-inspired stacked toast notification host with title, description, depth scaling,
 * tap-to-expand, momentum-based swipe-to-dismiss, and Top / Bottom screen anchoring.
 */
@Composable
fun RigToastStackHost(
    controller: RigToastController,
    position: RigToastPosition,
    modifier: Modifier = Modifier,
) {
    val visibleToasts = controller.toasts.take(3)
    var isExpanded by remember { mutableStateOf(false) }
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
    val expandedGapPx = with(density) { 8.dp.roundToPx() }
    val collapsedStepPx = with(density) { 10.dp.roundToPx() }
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
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "toastHostHeight",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = animatedContainerHeightDp.coerceAtLeast(0.dp)),
        contentAlignment = stackAlignment,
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
                    onDismiss = { controller.dismiss(toast.id) },
                )
            }
        }
    }
}

@Composable
private fun RigToastCard(
    toast: RigToastMessage,
    stackIndex: Int,
    totalVisible: Int,
    isExpanded: Boolean,
    targetStackOffsetDp: androidx.compose.ui.unit.Dp,
    position: RigToastPosition,
    onHeightMeasured: (Int) -> Unit,
    onToggleExpand: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalRigPalette.current
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val latestOnDismiss by rememberUpdatedState(onDismiss)
    val latestOnToggleExpand by rememberUpdatedState(onToggleExpand)

    val isTop = position == RigToastPosition.TOP

    // Enter / exit transition (starts from scale 0.94 + edge slide — never scale 0)
    val enterOffsetPx = with(density) { (if (isTop) -36.dp else 36.dp).toPx() }
    val enterProgress = remember(toast.id) { Animatable(0f) }
    var isDismissing by remember(toast.id) { mutableStateOf(false) }

    // Drag gesture state
    val dragX = remember(toast.id) { Animatable(0f) }
    val dragY = remember(toast.id) { Animatable(0f) }
    var isDragging by remember(toast.id) { mutableStateOf(false) }
    var dragStartTimeMs by remember(toast.id) { mutableLongStateOf(0L) }

    LaunchedEffect(toast.id) {
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.84f,
                stiffness = 460f,
            ),
        )
    }

    // Auto-dismiss timer: pauses while dragging or expanded.
    // IMPORTANT: `isDismissing` is intentionally NOT a key here so setting it true does not cancel the exit animation.
    LaunchedEffect(toast.id, isDragging, isExpanded) {
        if (!isDragging && !isExpanded && !isDismissing) {
            delay(toast.durationMs)
            if (!isDismissing) {
                isDismissing = true
                enterProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                )
                latestOnDismiss()
            }
        }
    }

    // Stacked depth vs expanded fan-out targets
    val targetScale = if (isExpanded) 1f else (1f - stackIndex * 0.055f).coerceAtLeast(0.86f)
    val targetStackAlpha = if (isExpanded) 1f else (1f - stackIndex * 0.16f).coerceAtLeast(0.62f)

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "toastStackScale",
    )
    val animatedStackOffsetDp by animateDpAsState(
        targetValue = targetStackOffsetDp,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow),
        label = "toastStackOffset",
    )
    val animatedStackAlpha by animateFloatAsState(
        targetValue = targetStackAlpha,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "toastStackAlpha",
    )

    val horizontalDismissThresholdPx = with(density) { 80.dp.toPx() }
    val verticalDismissThresholdPx = with(density) { 38.dp.toPx() }
    val flingOutX = with(density) { 360.dp.toPx() }
    val flingOutY = with(density) { 120.dp.toPx() }
    val stackOffsetPx = with(density) { animatedStackOffsetDp.toPx() }

    val canSwipe = (stackIndex == 0 || isExpanded) && !isDismissing

    // High-contrast theme-adapted card polarity
    val useLightCard = palette.isDark
    val cardBg = if (useLightCard) Color(0xFFF6F7FC) else Color(0xFF121521)
    val titleColor = if (useLightCard) Color(0xFF0E1018) else Color.White
    val descColor = if (useLightCard) Color(0xFF5D6175) else Color.White.copy(alpha = 0.72f)
    val cardBorder = if (useLightCard) {
        Color(0x1F0E1018)
    } else {
        Color.White.copy(alpha = 0.16f)
    }

    val (toneBg, toneIconTint, toneIcon) = when (toast.tone) {
        RigToastTone.SUCCESS -> Triple(Color(0xFF00C86F), Color.White, RigIcons.ShieldCheck)
        RigToastTone.INFO -> Triple(palette.primaryAccent, palette.onPrimaryAccent, RigIcons.Bolt)
        RigToastTone.WARNING -> Triple(Color(0xFFFF6B35), Color.White, Icons.Filled.Warning)
    }

    val cardShape = RoundedCornerShape(22.dp)

    val swipeFade = 1f - (
        (abs(dragX.value) / (horizontalDismissThresholdPx * 2.2f))
            .coerceAtLeast(
                ((if (isTop) -dragY.value else dragY.value) / (verticalDismissThresholdPx * 2.2f))
                    .coerceAtLeast(0f),
            )
        ).coerceIn(0f, 0.85f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { size -> onHeightMeasured(size.height) }
            // Move actual layout bounds for stacked/expanded offsets so every card's hit-testing matches its position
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
            .shadow(
                elevation = if (stackIndex == 0) 14.dp else 6.dp,
                shape = cardShape,
                ambientColor = Color.Black.copy(alpha = 0.24f),
                spotColor = Color.Black.copy(alpha = 0.30f),
            )
            .clip(cardShape)
            .background(cardBg)
            .border(width = 1.dp, color = cardBorder, shape = cardShape)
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
                                    spring(dampingRatio = 0.78f, stiffness = 480f),
                                )
                            }
                            launch {
                                dragY.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.78f, stiffness = 480f),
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
                                            animationSpec = tween(190, easing = FastOutSlowInEasing),
                                        )
                                    }
                                    enterProgress.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(190, easing = FastOutSlowInEasing),
                                    )
                                } else {
                                    val dirY = if (isTop) -1f else 1f
                                    launch {
                                        dragY.animateTo(
                                            targetValue = dirY * flingOutY,
                                            animationSpec = tween(190, easing = FastOutSlowInEasing),
                                        )
                                    }
                                    enterProgress.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(190, easing = FastOutSlowInEasing),
                                    )
                                }
                                latestOnDismiss()
                            }
                        } else {
                            scope.launch {
                                launch {
                                    dragX.animateTo(
                                        0f,
                                        spring(dampingRatio = 0.78f, stiffness = 480f),
                                    )
                                }
                                launch {
                                    dragY.animateTo(
                                        0f,
                                        spring(dampingRatio = 0.78f, stiffness = 480f),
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
                    },
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { latestOnToggleExpand() },
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(toneBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = toneIcon,
                    contentDescription = null,
                    tint = toneIconTint,
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = toast.title,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = toast.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = descColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (stackIndex == 0 && !isExpanded && totalVisible > 1) {
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (useLightCard) Color(0x140E1018) else Color.White.copy(alpha = 0.12f),
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "+${totalVisible - 1}",
                        style = MonoTelemetryStyle,
                        color = descColor,
                    )
                }
            }
        }
    }
}
