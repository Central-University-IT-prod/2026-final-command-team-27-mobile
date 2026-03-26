package com.prod.designkit.components.buttons

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import com.prod.designkit.DesignKitTheme

@Composable
fun DesignKitIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
    iconSize: Dp = DesignKitTheme.iconSize.lg,
    contentDescription: String? = null,
    containerColor: Color = DesignKitTheme.color.surfaceVariant,
    contentColor: Color = DesignKitTheme.color.primaryContainer
) {
    Surface(
        modifier = modifier
            .size(DesignKitTheme.iconSize.xl)
            .clickable(
                role = Role.Button,
                onClick = onClick
            ),
        shape = CircleShape,
        color = containerColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
