package com.prod.designkit.components.buttons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.prod.designkit.DesignKitTheme

@Composable
fun DesignKitOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color? = null,
    icon: @Composable (() -> Unit)? = null
) {
    val colorScheme = DesignKitTheme.color
    val resolvedContentColor = contentColor ?: colorScheme.secondary

    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(DesignKitTheme.radius.md),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = resolvedContentColor,
            disabledContentColor = colorScheme.onSurfaceVariant
        ),
        contentPadding = PaddingValues(
            horizontal = DesignKitTheme.spacing.md,
            vertical = DesignKitTheme.spacing.buttonVertical
        ),
        content = {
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
    )
}
