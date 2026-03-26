package com.prod.designkit.components.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.text.DesignKitText
import com.prod.designkit.tokens.ComponentDefaults

@Composable
fun DesignKitSnackbar(
    message: String,
    onDismissClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: DesignKitSnackbarStyle = DesignKitSnackbarStyle.INFO,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val colors = resolveSnackbarColors(style = style)
    val shape = RoundedCornerShape(DesignKitTheme.radius.md)
    val containerColor = colors.container.copy(
        alpha = ComponentDefaults.Snackbar.backgroundAlpha
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = DesignKitTheme.elevation.low,
                shape = shape
            )
            .background(
                color = containerColor,
                shape = shape
            )
            .border(
                width = ComponentDefaults.Snackbar.borderWidth,
                color = colors.accent.copy(
                    alpha = ComponentDefaults.Snackbar.borderAlpha
                ),
                shape = shape
            )
    ) {
        SnackbarContent(
            message = message,
            colors = colors,
            actionLabel = actionLabel,
            onActionClick = onActionClick,
            leadingIcon = leadingIcon ?: {
                DefaultLeadingIcon(
                    style = style,
                    tint = colors.accent
                )
            },
            onDismissClick = onDismissClick
        )
    }
}


@Composable
private fun SnackbarContent(
    message: String,
    colors: SnackbarColors,
    actionLabel: String?,
    onActionClick: (() -> Unit)?,
    leadingIcon: @Composable () -> Unit,
    onDismissClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = DesignKitTheme.spacing.sm,
                vertical = DesignKitTheme.spacing.xs
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
    ) {
        leadingIcon()

        DesignKitText(
            text = message,
            modifier = Modifier.weight(1f),
            style = DesignKitTheme.typography.bodySmall,
            color = colors.content
        )

        if (actionLabel != null && onActionClick != null) {
            DesignKitText(
                text = actionLabel,
                style = DesignKitTheme.typography.labelMedium,
                color = colors.accent,
                modifier = Modifier.clickable(onClick = onActionClick)
            )
        }

        IconButton(onClick = onDismissClick) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = null,
                tint = colors.content,
                modifier = Modifier.size(ComponentDefaults.Snackbar.closeIconSize)
            )
        }
    }
}

@Composable
private fun DefaultLeadingIcon(
    style: DesignKitSnackbarStyle,
    tint: Color
) {
    val icon = when (style) {
        DesignKitSnackbarStyle.INFO -> Icons.Filled.Info
        DesignKitSnackbarStyle.SUCCESS -> Icons.Filled.CheckCircle
        DesignKitSnackbarStyle.WARNING -> Icons.Filled.Warning
        DesignKitSnackbarStyle.ERROR -> Icons.Filled.Warning
    }

    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(ComponentDefaults.Snackbar.iconSize)
    )
}

@Composable
private fun resolveSnackbarColors(
    style: DesignKitSnackbarStyle
): SnackbarColors {
    val colorScheme = DesignKitTheme.color
    return when (style) {
        DesignKitSnackbarStyle.INFO -> SnackbarColors(
            container = colorScheme.inverseSurface,
            content = colorScheme.inverseOnSurface,
            accent = colorScheme.primary
        )

        DesignKitSnackbarStyle.SUCCESS -> SnackbarColors(
            container = colorScheme.inverseSurface,
            content = colorScheme.inverseOnSurface,
            accent = colorScheme.tertiary
        )

        DesignKitSnackbarStyle.WARNING -> SnackbarColors(
            container = colorScheme.inverseSurface,
            content = colorScheme.inverseOnSurface,
            accent = colorScheme.secondary
        )

        DesignKitSnackbarStyle.ERROR -> SnackbarColors(
            container = colorScheme.errorContainer,
            content = colorScheme.onErrorContainer,
            accent = colorScheme.error
        )
    }
}

private data class SnackbarColors(
    val container: Color,
    val content: Color,
    val accent: Color
)

@Composable
fun DesignKitSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier,
        snackbar = { data ->
            DesignKitSnackbarFromData(data = data)
        }
    )
}

@Composable
private fun DesignKitSnackbarFromData(
    data: SnackbarData
) {
    val visuals = data.visuals
    val style = (visuals as? DesignKitSnackbarVisuals)?.style
        ?: DesignKitSnackbarStyle.INFO

    DesignKitSnackbar(
        message = visuals.message,
        style = style,
        actionLabel = visuals.actionLabel,
        onActionClick = {
            data.performAction()
        },
        onDismissClick = {
            data.dismiss()
        }
    )
}

enum class DesignKitSnackbarStyle {
    INFO,
    SUCCESS,
    WARNING,
    ERROR
}

data class DesignKitSnackbarVisuals(
    override val message: String,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = true,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
    val style: DesignKitSnackbarStyle = DesignKitSnackbarStyle.INFO
) : SnackbarVisuals
