package com.prod.designkit.layouts

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.tokens.ComponentDefaults

@Composable
fun DesignKitDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = ComponentDefaults.Divider.thickness,
    color: Color = DesignKitTheme.color.outline.copy(
        alpha = ComponentDefaults.Divider.alpha
    )
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = thickness,
        color = color
    )
}
