package com.prod.designkit.tokens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp

object Spacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp

    val screenHorizontal = 16.dp
    val screenVertical = 24.dp
    val cardPadding = 16.dp
    val itemGap = 12.dp

    val buttonVertical = 16.dp

    val screen: PaddingValues
        get() = PaddingValues(
            horizontal = screenHorizontal,
            vertical = screenVertical
        )
}
