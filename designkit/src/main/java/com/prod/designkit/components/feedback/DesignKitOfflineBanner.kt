package com.prod.designkit.components.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.prod.designkit.DesignKitTheme

@Composable
fun DesignKitOfflineBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = DesignKitTheme.color.errorContainer,
                shape = RoundedCornerShape(DesignKitTheme.radius.md)
            )
            .padding(
                horizontal = DesignKitTheme.spacing.md,
                vertical = DesignKitTheme.spacing.sm
            ),
        horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.WifiOff,
            contentDescription = null,
            tint = DesignKitTheme.color.onErrorContainer
        )
        Text(
            text = message,
            style = DesignKitTheme.typography.bodySmall,
            color = DesignKitTheme.color.onErrorContainer
        )
    }
}
