package com.prod.designkit.components.badges

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.tokens.ComponentDefaults

@Composable
fun DesignKitBadge(
    text: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = DesignKitTheme.color.secondaryContainer,
    contentColor: Color = DesignKitTheme.color.onSecondaryContainer,
    borderColor: Color = DesignKitTheme.color.outline
) {
    val shape = RoundedCornerShape(DesignKitTheme.radius.pill)
    val clickableModifier = if (onClick == null) {
        Modifier
    } else {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                color = containerColor,
                shape = shape
            )
            .border(
                width = ComponentDefaults.TextField.inputBorderWidth,
                color = borderColor,
                shape = shape
            )
            .then(clickableModifier)
            .padding(
                horizontal = DesignKitTheme.spacing.md,
                vertical = DesignKitTheme.spacing.xs
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = DesignKitTheme.typography.labelLarge,
            color = contentColor
        )
    }
}
