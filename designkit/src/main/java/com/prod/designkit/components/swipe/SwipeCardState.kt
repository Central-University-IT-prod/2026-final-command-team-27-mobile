package com.prod.designkit.components.swipe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import com.prod.designkit.tokens.ComponentDefaults
import kotlin.math.abs

@Stable
class SwipeCardState(
    private val screenWidthPx: Float
) {
    val offsetX: Animatable<Float, AnimationVector1D> = Animatable(0f)

    private val settleFraction: Animatable<Float, AnimationVector1D> =
        Animatable(0f)

    val rotation: Float
        get() {
            val progress = (offsetX.value / screenWidthPx)
                .coerceIn(-1f, 1f)
            return progress * ComponentDefaults.SwipeCard.maxRotationDegrees
        }

    val swipeProgress: Float
        get() = (offsetX.value / screenWidthPx).coerceIn(-1f, 1f)

    private val dragFraction: Float
        get() {
            val threshold = screenWidthPx *
                    ComponentDefaults.SwipeCard.swipeThresholdFraction
            return (abs(offsetX.value) / threshold).coerceIn(0f, 1f)
        }

    private val effectiveFraction: Float
        get() = maxOf(dragFraction, settleFraction.value)

    fun behindCardScale(stackIndex: Int): Float {
        val scaleStep = ComponentDefaults.SwipeCard.stackScaleStep
        val restScale = 1f - (stackIndex + 1) * scaleStep
        val targetScale = 1f - stackIndex * scaleStep
        return restScale + (targetScale - restScale) * effectiveFraction
    }

    fun behindCardTranslationY(
        stackIndex: Int,
        stepPx: Float
    ): Float {
        val restY = -(stackIndex + 1) * stepPx
        val targetY = -stackIndex * stepPx
        return restY + (targetY - restY) * effectiveFraction
    }

    suspend fun performDrag(dragX: Float) {
        offsetX.snapTo(offsetX.value + dragX)
    }

    suspend fun performFling(velocityX: Float): SwipeDirection? {
        val offset = offsetX.value
        val threshold = screenWidthPx *
                ComponentDefaults.SwipeCard.swipeThresholdFraction

        val swipedRight = offset > threshold ||
                velocityX > ComponentDefaults.SwipeCard.velocityThreshold
        val swipedLeft = offset < -threshold ||
                velocityX < -ComponentDefaults.SwipeCard.velocityThreshold

        return when {
            swipedRight -> {
                animateOffScreen(SwipeDirection.RIGHT)
                SwipeDirection.RIGHT
            }
            swipedLeft -> {
                animateOffScreen(SwipeDirection.LEFT)
                SwipeDirection.LEFT
            }
            else -> {
                animateToCenter()
                null
            }
        }
    }

    suspend fun swipeTo(direction: SwipeDirection) {
        animateOffScreen(direction)
    }

    private suspend fun animateOffScreen(direction: SwipeDirection) {
        val targetX = when (direction) {
            SwipeDirection.RIGHT ->
                screenWidthPx * ComponentDefaults.SwipeCard.flyAwayMultiplier

            SwipeDirection.LEFT ->
                -screenWidthPx * ComponentDefaults.SwipeCard.flyAwayMultiplier
        }

        offsetX.animateTo(
            targetValue = targetX,
            animationSpec = tween(
                durationMillis = ComponentDefaults.SwipeCard.swipeAnimationDuration,
                easing = FastOutLinearInEasing
            )
        )
    }

    private suspend fun animateToCenter() {
        offsetX.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    suspend fun reset(animate: Boolean) {
        offsetX.snapTo(0f)

        if (animate) {
            settleFraction.snapTo(1f)
            settleFraction.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.35f,
                    stiffness = 350f
                )
            )
        } else {
            settleFraction.snapTo(0f)
        }
    }
}

@Composable
fun rememberSwipeCardState(screenWidthPx: Float): SwipeCardState {
    return remember(screenWidthPx) {
        SwipeCardState(screenWidthPx)
    }
}
