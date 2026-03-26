package com.prod.matching.presentation

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

@Immutable
internal data class FirePalette(
    val core: Color,
    val primary: Color,
    val secondary: Color,
    val accent: Color
)

private const val INTENSITY_K = 20f

private val TierPalettes = listOf(
    FirePalette(
        core = Color(0xFFFFD740),
        primary = Color(0xFFFF6D00),
        secondary = Color(0xFFFF9100),
        accent = Color(0xFFFFAB40)
    ),
    FirePalette(
        core = Color(0xFFFF8A80),
        primary = Color(0xFFFF1744),
        secondary = Color(0xFFFF5252),
        accent = Color(0xFFFF867C)
    ),
    FirePalette(
        core = Color(0xFF82B1FF),
        primary = Color(0xFF2979FF),
        secondary = Color(0xFF448AFF),
        accent = Color(0xFF80D8FF)
    ),
    FirePalette(
        core = Color(0xFFEA80FC),
        primary = Color(0xFFAA00FF),
        secondary = Color(0xFFD500F9),
        accent = Color(0xFFE040FB)
    ),
    FirePalette(
        core = Color(0xFFB9F6CA),
        primary = Color(0xFF00E676),
        secondary = Color(0xFF69F0AE),
        accent = Color(0xFFA7FFEB)
    ),
    FirePalette(
        core = Color(0xFFFFF176),
        primary = Color(0xFFFFD600),
        secondary = Color(0xFFFFEA00),
        accent = Color(0xFFFFFF8D)
    )
)

internal fun resolveIntensity(count: Int): Float =
    count.toFloat() / (count + INTENSITY_K)

internal fun resolveFirePalette(count: Int): FirePalette {
    val size = TierPalettes.size
    val tier = (count / 10) % size
    val nextTier = (tier + 1) % size
    val progress = (count % 10) / 10f

    val current = TierPalettes[tier]
    val next = TierPalettes[nextTier]

    return FirePalette(
        core = lerp(current.core, next.core, progress),
        primary = lerp(current.primary, next.primary, progress),
        secondary = lerp(current.secondary, next.secondary, progress),
        accent = lerp(current.accent, next.accent, progress)
    )
}

internal fun resolveEmberColor(palette: FirePalette, index: Int): Color = when (index % 4) {
    0 -> palette.primary
    1 -> palette.secondary
    2 -> palette.accent
    else -> palette.core
}

internal fun resolveStarCount(count: Int): Int =
    if (count < 50) 0
    else ((count - 50) / 5 + 4).coerceAtMost(16)
