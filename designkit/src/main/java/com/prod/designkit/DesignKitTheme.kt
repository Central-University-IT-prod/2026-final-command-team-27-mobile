package com.prod.designkit

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.prod.designkit.tokens.Duration
import com.prod.designkit.tokens.Elevation
import com.prod.designkit.tokens.IconSize
import com.prod.designkit.tokens.Radius
import com.prod.designkit.tokens.Spacing

object DesignKitTheme {
    val color: ColorScheme
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme

    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography

    val shapes: Shapes
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.shapes

    val duration: Duration
        get() = Duration

    val elevation: Elevation
        get() = Elevation

    val iconSize: IconSize
        get() = IconSize

    val radius: Radius
        get() = Radius

    val spacing: Spacing
        get() = Spacing
}