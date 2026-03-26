package com.prod.designkit.components.swipe

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.prod.designkit.tokens.ComponentDefaults
import kotlinx.coroutines.launch
import kotlin.math.min

@Composable
fun <T> DesignKitSwipeStack(
    items: List<T>,
    key: (T) -> Any,
    onSwiped: (index: Int, direction: SwipeDirection) -> Unit,
    modifier: Modifier = Modifier,
    controller: SwipeStackController? = null,
    visibleBehindCards: Int = ComponentDefaults.SwipeCard.defaultVisibleBehindCards,
    onEmpty: () -> Unit = {},
    content: @Composable (item: T, swipeProgress: Float) -> Unit
) {
    val density = LocalDensity.current
    val screenWidthPx = with(density) {
        LocalConfiguration.current.screenWidthDp.dp.toPx()
    }
    val stackOffsetYPx = with(density) {
        ComponentDefaults.SwipeCard.stackOffsetY.toPx()
    }

    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val state = rememberSwipeCardState(screenWidthPx)
    var isDismissing by remember { mutableStateOf(false) }

    suspend fun advanceCard(direction: SwipeDirection) {
        val remaining = items.size - currentIndex
        if (remaining <= 0) return

        isDismissing = true
        state.swipeTo(direction)

        onSwiped(currentIndex, direction)
        val hadBuffer = (remaining - 2) >= visibleBehindCards
        currentIndex++
        isDismissing = false
        state.reset(animate = hadBuffer)

        if (currentIndex >= items.size) {
            onEmpty()
        }
    }

    LaunchedEffect(controller) {
        controller?.dismissFlow?.collect { direction ->
            advanceCard(direction)
        }
    }

    val remaining = items.size - currentIndex
    val hasCurrentCard = remaining > 0
    val renderBehindCount = min(visibleBehindCards + 1, remaining - 1)
        .coerceAtLeast(0)

    val topReserve = ComponentDefaults.SwipeCard.stackOffsetY * visibleBehindCards

    Box(
        modifier = modifier.padding(top = topReserve),
        contentAlignment = Alignment.Center
    ) {
        BehindCardStack(
            items = items,
            key = key,
            currentIndex = currentIndex,
            renderBehindCount = renderBehindCount,
            maxVisibleIndex = visibleBehindCards - 1,
            state = state,
            stackOffsetYPx = stackOffsetYPx,
            content = content
        )

        if (hasCurrentCard) {
            val currentItem = items[currentIndex]

            key(key(currentItem)) {
                TopCard(
                    state = state,
                    onSwipeComplete = { velocityX ->
                        if (isDismissing) return@TopCard
                        scope.launch {
                            val dir = state.performFling(velocityX)
                            if (dir != null) {
                                onSwiped(currentIndex, dir)
                                val hadBuffer =
                                    (remaining - 2) >= visibleBehindCards
                                currentIndex++
                                state.reset(animate = hadBuffer)

                                if (currentIndex >= items.size) {
                                    onEmpty()
                                }
                            }
                        }
                    },
                    onDrag = { dragX ->
                        if (!isDismissing) {
                            scope.launch {
                                state.performDrag(dragX)
                            }
                        }
                    }
                ) {
                    content(currentItem, state.swipeProgress)
                }
            }
        }
    }
}

@Composable
private fun <T> BehindCardStack(
    items: List<T>,
    key: (T) -> Any,
    currentIndex: Int,
    renderBehindCount: Int,
    maxVisibleIndex: Int,
    state: SwipeCardState,
    stackOffsetYPx: Float,
    content: @Composable (item: T, swipeProgress: Float) -> Unit
) {
    for (stackIndex in (renderBehindCount - 1) downTo 0) {
        val itemIndex = currentIndex + 1 + stackIndex
        val item = items[itemIndex]
        val visualIndex = stackIndex.coerceAtMost(maxVisibleIndex)

        key(key(item)) {
            BehindCard(
                state = state,
                visualIndex = visualIndex,
                stackOffsetYPx = stackOffsetYPx
            ) {
                content(item, 0f)
            }
        }
    }
}

@Composable
private fun BehindCard(
    state: SwipeCardState,
    visualIndex: Int,
    stackOffsetYPx: Float,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val scale = state.behindCardScale(visualIndex)
                scaleX = scale
                scaleY = scale
                translationY = state.behindCardTranslationY(
                    stackIndex = visualIndex,
                    stepPx = stackOffsetYPx
                )
            }
    ) {
        content()
    }
}

@Composable
private fun TopCard(
    state: SwipeCardState,
    onSwipeComplete: (velocityX: Float) -> Unit,
    onDrag: (dragX: Float) -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .swipeGesture(
                onDrag = onDrag,
                onDragEnd = onSwipeComplete
            )
            .graphicsLayer {
                translationX = state.offsetX.value
                rotationZ = state.rotation
            }
    ) {
        content()
    }
}

private fun Modifier.swipeGesture(
    onDrag: (dragX: Float) -> Unit,
    onDragEnd: (velocityX: Float) -> Unit
): Modifier = pointerInput(Unit) {
    val velocityTracker = VelocityTracker()

    awaitEachGesture {
        val down = awaitFirstDown()
        velocityTracker.resetTracking()

        drag(down.id) { change ->
            val delta = change.positionChange()
            change.consume()
            velocityTracker.addPosition(
                change.uptimeMillis,
                change.position
            )
            onDrag(delta.x)
        }

        val velocity = velocityTracker.calculateVelocity()
        onDragEnd(velocity.x)
    }
}
