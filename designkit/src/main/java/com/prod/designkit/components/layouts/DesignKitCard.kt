package com.prod.designkit.components.layouts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.prod.designkit.DesignKitTheme

@Composable
fun DesignKitCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = DesignKitTheme.color.surfaceVariant,
    shape: Shape = RoundedCornerShape(DesignKitTheme.radius.md),
    elevation: Dp = DesignKitTheme.elevation.low,
    contentPadding: PaddingValues = PaddingValues(DesignKitTheme.spacing.cardPadding),
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.then(
            if (onClick != null) {
                Modifier.clickable(
                    role = Role.Button,
                    onClick = onClick
                )
            } else {
                Modifier
            }
        ),
        shape = shape,
        color = containerColor,
        shadowElevation = elevation
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun DesignKitCardContent(
    modifier: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(DesignKitTheme.spacing.xs),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = verticalArrangement,
        content = content
    )
}

@Composable
fun DesignKitCardHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    titleStyle: TextStyle = DesignKitTheme.typography.titleMedium,
    subtitleStyle: TextStyle = DesignKitTheme.typography.bodyMedium
) {
    val colorScheme = DesignKitTheme.color

    Column(modifier = modifier) {
        Text(
            text = title,
            style = titleStyle,
            color = colorScheme.onSurface
        )

        if (subtitle != null) {
            Spacer(modifier = Modifier.size(DesignKitTheme.spacing.xxs))

            Text(
                text = subtitle,
                style = subtitleStyle,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DesignKitCardRow(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val colorScheme = DesignKitTheme.color

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
    ) {
        leadingIcon?.let {
            it()
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = DesignKitTheme.typography.labelLarge,
                color = colorScheme.onSurface
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.size(DesignKitTheme.spacing.xxs))

                Text(
                    text = subtitle,
                    style = DesignKitTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }

        trailingIcon?.let {
            it()
        }
    }
}
