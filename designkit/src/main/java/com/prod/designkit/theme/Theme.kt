package com.prod.designkit.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.prod.designkit.tokens.Color as DesignKitColors
import com.prod.designkit.tokens.Radius
import com.prod.designkit.tokens.Typography

private val DarkColorScheme = darkColorScheme(
    primary = DesignKitColors.Dark.accentBlue,
    onPrimary = DesignKitColors.Dark.onPrimary,
    primaryContainer = DesignKitColors.Dark.accentBlueLight,
    onPrimaryContainer = DesignKitColors.Dark.textPrimary,
    secondary = DesignKitColors.Dark.accentYellow,
    onSecondary = DesignKitColors.Dark.onSecondary,
    secondaryContainer = DesignKitColors.Dark.accentYellowDark,
    onSecondaryContainer = DesignKitColors.Dark.onSecondary,
    tertiary = DesignKitColors.Dark.accentGreen,
    onTertiary = DesignKitColors.Dark.onTertiary,
    tertiaryContainer = DesignKitColors.Dark.accentGreenDark,
    onTertiaryContainer = DesignKitColors.Dark.onSecondary,
    background = DesignKitColors.Dark.background,
    onBackground = DesignKitColors.Dark.textPrimary,
    surface = DesignKitColors.Dark.surface,
    onSurface = DesignKitColors.Dark.textPrimary,
    surfaceVariant = DesignKitColors.Dark.surfaceVariant,
    onSurfaceVariant = DesignKitColors.Dark.textSecondary,
    outline = DesignKitColors.Dark.outline,
    outlineVariant = DesignKitColors.Dark.outlineVariant,
    error = DesignKitColors.Dark.error,
    onError = DesignKitColors.Dark.onError,
    errorContainer = DesignKitColors.Dark.errorContainer,
    onErrorContainer = DesignKitColors.Dark.onErrorContainer,
    inverseSurface = DesignKitColors.Dark.surfaceVariant,
    inverseOnSurface = DesignKitColors.Dark.textSecondary,
    inversePrimary = DesignKitColors.Dark.accentBlueDark,
    surfaceTint = DesignKitColors.Dark.accentBlue,
    scrim = DesignKitColors.Dark.scrim
)

private val LightColorScheme = lightColorScheme(
    primary = DesignKitColors.Light.accentBlue,
    onPrimary = DesignKitColors.Light.onPrimary,
    primaryContainer = DesignKitColors.Light.accentBlueDark,
    onPrimaryContainer = DesignKitColors.Light.textPrimary,
    secondary = DesignKitColors.Light.accentYellow,
    onSecondary = DesignKitColors.Light.onSecondary,
    secondaryContainer = DesignKitColors.Light.accentYellowLight,
    onSecondaryContainer = DesignKitColors.Light.onSecondary,
    tertiary = DesignKitColors.Light.accentGreen,
    onTertiary = DesignKitColors.Light.onTertiary,
    tertiaryContainer = DesignKitColors.Light.accentGreenLight,
    onTertiaryContainer = DesignKitColors.Light.onSecondary,
    background = DesignKitColors.Light.background,
    onBackground = DesignKitColors.Light.textPrimary,
    surface = DesignKitColors.Light.surface,
    onSurface = DesignKitColors.Light.textPrimary,
    surfaceVariant = DesignKitColors.Light.surfaceVariant,
    onSurfaceVariant = DesignKitColors.Light.textSecondary,
    outline = DesignKitColors.Light.outline,
    outlineVariant = DesignKitColors.Light.outlineVariant,
    error = DesignKitColors.Light.error,
    onError = DesignKitColors.Light.onError,
    errorContainer = DesignKitColors.Light.errorContainer,
    onErrorContainer = DesignKitColors.Light.onErrorContainer,
    inverseSurface = DesignKitColors.Light.surfaceVariant,
    inverseOnSurface = DesignKitColors.Light.textSecondary,
    inversePrimary = DesignKitColors.Light.accentBlueDark,
    surfaceTint = DesignKitColors.Light.accentBlue,
    scrim = DesignKitColors.Light.scrim
)

private val DesignKitShapes = Shapes(
    extraSmall = RoundedCornerShape(Radius.xs),
    small = RoundedCornerShape(Radius.sm),
    medium = RoundedCornerShape(Radius.md),
    large = RoundedCornerShape(Radius.lg),
    extraLarge = RoundedCornerShape(Radius.xl)
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    val selectionColors = remember(colorScheme) {
        TextSelectionColors(
            handleColor = colorScheme.secondary,
            backgroundColor = colorScheme.secondary.copy(alpha = 0.15f)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DesignKitShapes
    ) {
        @Suppress("DEPRECATION")
        CompositionLocalProvider(
            LocalRippleConfiguration provides null,
            LocalTextSelectionColors provides selectionColors,
            content = content
        )
    }
}
