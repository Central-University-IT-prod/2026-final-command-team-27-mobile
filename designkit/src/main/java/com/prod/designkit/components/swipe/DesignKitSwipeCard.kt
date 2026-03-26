package com.prod.designkit.components.swipe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.tokens.ComponentDefaults

private const val TINT_BASE_ALPHA = 0.15f
private const val TINT_EDGE_ALPHA = 0.6f

@Composable
fun DesignKitSwipeCard(
    modifier: Modifier = Modifier,
    swipeProgress: Float = 0f,
    likeEdgeColor: Color = Color(0xFF4CAF50),
    nopeEdgeColor: Color = Color(0xFFF44336),
    likeOverlay: (@Composable BoxScope.(alpha: Float) -> Unit)? = null,
    nopeOverlay: (@Composable BoxScope.(alpha: Float) -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(DesignKitTheme.radius.lg))
    ) {
        content()

        val likeProgress = swipeProgress.coerceAtLeast(0f)
        val nopeProgress = (-swipeProgress).coerceAtLeast(0f)
        val likeAlpha = calculateSwipeAlpha(swipeProgress)
        val nopeAlpha = calculateSwipeAlpha(-swipeProgress)

        if (likeProgress > 0.01f) {
            val intensity = likeProgress.coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0f to likeEdgeColor.copy(
                                    alpha = intensity * TINT_BASE_ALPHA
                                ),
                                1f to likeEdgeColor.copy(
                                    alpha = intensity * TINT_EDGE_ALPHA
                                )
                            )
                        )
                    )
            ) {
                likeOverlay?.invoke(this, likeAlpha)
            }
        }

        if (nopeProgress > 0.01f) {
            val intensity = nopeProgress.coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0f to nopeEdgeColor.copy(
                                    alpha = intensity * TINT_EDGE_ALPHA
                                ),
                                1f to nopeEdgeColor.copy(
                                    alpha = intensity * TINT_BASE_ALPHA
                                )
                            )
                        )
                    )
            ) {
                nopeOverlay?.invoke(this, nopeAlpha)
            }
        }
    }
}

private fun calculateSwipeAlpha(progress: Float): Float {
    if (progress <= ComponentDefaults.SwipeCard.labelAppearFraction) return 0f
    return ((progress - ComponentDefaults.SwipeCard.labelAppearFraction) /
            (0.4f - ComponentDefaults.SwipeCard.labelAppearFraction))
        .coerceIn(0f, 1f)
}
