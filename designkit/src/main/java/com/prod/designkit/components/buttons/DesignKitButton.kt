package com.prod.designkit.components.buttons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.effects.DesignKitShimmerEffect
import com.prod.designkit.tokens.ComponentDefaults

@Composable
fun DesignKitButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    shimmer: Boolean = false,
    containerColor: Color = DesignKitTheme.color.secondary,
    contentColor: Color = DesignKitTheme.color.onSecondary,
    icon: @Composable (() -> Unit)? = null
) {
    val colorScheme = DesignKitTheme.color

    Box(modifier = modifier) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            shape = RoundedCornerShape(DesignKitTheme.radius.md),
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = contentColor,
                disabledContainerColor = if (shimmer) {
                    containerColor
                } else {
                    colorScheme.surfaceVariant
                },
                disabledContentColor = if (shimmer) {
                    contentColor
                } else {
                    colorScheme.onSurfaceVariant
                }
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = DesignKitTheme.elevation.low,
                disabledElevation = DesignKitTheme.elevation.none
            ),
            contentPadding = PaddingValues(
                horizontal = DesignKitTheme.spacing.md,
                vertical = DesignKitTheme.spacing.buttonVertical
            ),
            content = {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = contentColor,
                        strokeWidth = 2.dp
                    )
                } else {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        icon?.let {
                            it()
                            Spacer(modifier = Modifier.size(DesignKitTheme.spacing.xs))
                        }

                        Text(
                            text = text,
                            style = DesignKitTheme.typography.labelLarge
                        )
                    }
                }
            }
        )

        if (shimmer) {
            DesignKitShimmerEffect(
                modifier = Modifier.matchParentSize(),
                shape = RoundedCornerShape(DesignKitTheme.radius.md),
                baseColor = Color.Transparent,
                highlightColor = Color.White.copy(
                    alpha = ComponentDefaults.Button.shimmerHighlightAlpha
                )
            )
        }
    }
}