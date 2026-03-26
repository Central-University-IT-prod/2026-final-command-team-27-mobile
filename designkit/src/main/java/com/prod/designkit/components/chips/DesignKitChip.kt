package com.prod.designkit.components.chips

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.tokens.ComponentDefaults

private val CORNER_UNSELECTED = 50.dp
private val CORNER_SELECTED = 8.dp

private const val SHAPE_SPRING_DAMPING = 0.75f
private const val SHAPE_SPRING_STIFFNESS = 300f

private const val COLOR_SPRING_DAMPING = 0.7f
private const val COLOR_SPRING_STIFFNESS = 400f

@Composable
fun DesignKitChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    animateShape: Boolean = true
) {
    val colorScheme = DesignKitTheme.color

    val cornerRadius by animateDpAsState(
        targetValue = when {
            !animateShape -> CORNER_UNSELECTED
            selected -> CORNER_SELECTED
            else -> CORNER_UNSELECTED
        },
        animationSpec = spring(
            dampingRatio = SHAPE_SPRING_DAMPING,
            stiffness = SHAPE_SPRING_STIFFNESS
        ),
        label = "chipCorner"
    )
    val shape = RoundedCornerShape(cornerRadius)

    val colorSpring = spring<androidx.compose.ui.graphics.Color>(
        dampingRatio = COLOR_SPRING_DAMPING,
        stiffness = COLOR_SPRING_STIFFNESS
    )

    val backgroundColor by animateColorAsState(
        targetValue = if (selected) colorScheme.secondary
        else colorScheme.surfaceVariant,
        animationSpec = colorSpring,
        label = "chipBg"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isError && !selected -> colorScheme.error
            selected -> colorScheme.secondary
            else -> colorScheme.outline
        },
        animationSpec = colorSpring,
        label = "chipBorder"
    )

    val textColor by animateColorAsState(
        targetValue = if (selected) colorScheme.onSecondary
        else colorScheme.onSurface,
        animationSpec = colorSpring,
        label = "chipText"
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor, shape)
            .border(
                ComponentDefaults.TextField.inputBorderWidth,
                borderColor,
                shape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(
                horizontal = DesignKitTheme.spacing.md,
                vertical = DesignKitTheme.spacing.xs
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = DesignKitTheme.typography.labelLarge,
            color = textColor
        )
    }
}
