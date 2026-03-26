package com.prod.matching.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.layouts.DesignKitBottomSheet
import com.prod.matching.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val HERO_CONTAINER_SIZE = 120.dp
private val HERO_CONTAINER_SIZE_STARS = 148.dp
private val HERO_ICON_BG_SIZE = 56.dp
private val HERO_ICON_SIZE = 32.dp
private val INFO_ICON_SIZE = 24.dp
private val STATUS_ICON_SIZE = 20.dp

private const val GLOW_OUTER_MS = 2400
private const val GLOW_MID_MS = 1600
private const val GLOW_CORE_MS = 1000
private const val WOBBLE_MS = 500
private const val BREATHE_MS = 800
private const val COLOR_SHIFT_MS = 1200
private const val EMBER_CYCLE_MS = 2600
private const val ORBIT_CYCLE_MS = 6000

private const val BASE_EMBERS = 4
private const val MAX_EMBERS = 12
private const val BASE_WOBBLE_DEG = 3f
private const val MAX_WOBBLE_DEG = 8f
private const val BASE_BREATHE = 0.04f
private const val MAX_BREATHE = 0.12f
private const val GLOW_BOOST_MIN = 1.0f
private const val GLOW_BOOST_MAX = 1.8f

private val SuccessGreen = Color(0xFF4CAF50)
private val PendingAmber = Color(0xFFFF9800)

private const val DEBUG_TAP_THRESHOLD = 4

@Composable
internal fun StreakInfoBottomSheet(
    streak: StreakState,
    onDismiss: () -> Unit
) {
    var debugVisible by remember { mutableStateOf(false) }
    var debugTapCount by remember { mutableIntStateOf(0) }
    var debugDays by remember { mutableIntStateOf(streak.count) }

    val displayCount = if (debugVisible) debugDays.coerceAtLeast(0) else streak.count
    val palette = remember(displayCount) { resolveFirePalette(displayCount) }
    val intensity = remember(displayCount) { resolveIntensity(displayCount) }
    val starCount = resolveStarCount(displayCount)
    val tier = displayCount / 10

    DesignKitBottomSheet(
        visible = streak.showInfo,
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DesignKitTheme.spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StreakHero(
                count = displayCount,
                palette = palette,
                intensity = intensity,
                starCount = starCount,
                onFireTap = {
                    debugTapCount++
                    if (debugTapCount >= DEBUG_TAP_THRESHOLD) {
                        debugVisible = !debugVisible
                        debugTapCount = 0
                        if (debugVisible) debugDays = streak.count
                    }
                }
            )

            AnimatedVisibility(
                visible = !debugVisible,
                enter = expandVertically(tween(300)) + fadeIn(tween(200, delayMillis = 100)),
                exit = shrinkVertically(tween(250)) + fadeOut(tween(150))
            ) {
                Column {
                    Spacer(Modifier.height(DesignKitTheme.spacing.xl))

                    StreakStatusCard(completedToday = streak.completedToday)

                    Spacer(Modifier.height(DesignKitTheme.spacing.sm))

                    StreakInfoCard(
                        icon = Icons.Outlined.Info,
                        iconColor = DesignKitTheme.color.primary,
                        title = stringResource(R.string.streak_info_what_title),
                        body = stringResource(R.string.streak_info_what_body)
                    )

                    Spacer(Modifier.height(DesignKitTheme.spacing.sm))

                    StreakInfoCard(
                        icon = Icons.Outlined.TrendingUp,
                        iconColor = palette.primary,
                        title = stringResource(R.string.streak_info_how_title),
                        body = stringResource(R.string.streak_info_how_body)
                    )
                }
            }

            AnimatedVisibility(
                visible = debugVisible,
                enter = expandVertically(tween(300)) + fadeIn(tween(200, delayMillis = 100)),
                exit = shrinkVertically(tween(250)) + fadeOut(tween(150))
            ) {
                DebugPanel(
                    displayCount = displayCount,
                    tier = tier,
                    starCount = starCount,
                    intensity = intensity,
                    palette = palette,
                    onDaySelected = { debugDays = it }
                )
            }

            Spacer(Modifier.height(DesignKitTheme.spacing.md))
        }
    }
}

@Composable
private fun DebugPanel(
    displayCount: Int,
    tier: Int,
    starCount: Int,
    intensity: Float,
    palette: FirePalette,
    onDaySelected: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = DesignKitTheme.spacing.md)
            .background(
                color = Color(0x1AFF6D00),
                shape = RoundedCornerShape(DesignKitTheme.radius.md)
            )
            .padding(DesignKitTheme.spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
    ) {
        Text(
            text = "DEBUG · Day $displayCount · Tier $tier · Stars $starCount · ${"%.0f".format(intensity * 100)}%",
            style = DesignKitTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = palette.primary
        )

        DebugButtonRow(
            items = listOf(-10, -1, 1, 10),
            labelPrefix = true,
            current = displayCount,
            onSelect = { delta -> onDaySelected((displayCount + delta).coerceAtLeast(1)) }
        )

        DebugButtonRow(
            items = listOf(1, 5, 10, 20, 30, 40, 50),
            current = displayCount,
            onSelect = onDaySelected
        )

        DebugButtonRow(
            items = listOf(55, 60, 70, 80, 100, 150),
            current = displayCount,
            onSelect = onDaySelected
        )
    }
}

@Composable
private fun DebugButtonRow(
    items: List<Int>,
    current: Int,
    onSelect: (Int) -> Unit,
    labelPrefix: Boolean = false
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs),
        modifier = Modifier.fillMaxWidth()
    ) {
        items.forEach { value ->
            val label = if (labelPrefix && value > 0) "+$value" else "$value"
            val highlight = !labelPrefix && current == value

            val bg = if (highlight) Color(0x40FF6D00) else Color(0x15000000)
            val textColor = if (highlight) Color(0xFFFF6D00) else DesignKitTheme.color.onSurface

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .background(bg, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.TextButton(onClick = { onSelect(value) }) {
                    Text(
                        text = label,
                        style = DesignKitTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
            }
        }
    }
}

@Composable
private fun StreakHero(
    count: Int,
    palette: FirePalette,
    intensity: Float,
    starCount: Int,
    onFireTap: () -> Unit = {}
) {
    val heroSize = if (starCount > 0) HERO_CONTAINER_SIZE_STARS else HERO_CONTAINER_SIZE

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(heroSize)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onFireTap
                ),
            contentAlignment = Alignment.Center
        ) {
            FireGlowCanvas(
                palette = palette,
                intensity = intensity,
                starCount = starCount,
                heroSize = heroSize
            )
            FlickeringFlameIcon(palette = palette, intensity = intensity)
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.md))

        Text(
            text = stringResource(R.string.streak_info_days, count),
            style = DesignKitTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = palette.primary
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.xxs))

        Text(
            text = stringResource(R.string.streak_info_title),
            style = DesignKitTheme.typography.bodyMedium,
            color = DesignKitTheme.color.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FireGlowCanvas(
    palette: FirePalette,
    intensity: Float,
    starCount: Int,
    heroSize: androidx.compose.ui.unit.Dp
) {
    val transition = rememberInfiniteTransition(label = "fire_glow")

    val starGlowExtra = if (starCount > 0) 1f + (starCount / 16f) * 0.5f else 1f
    val glowBoost = (GLOW_BOOST_MIN + intensity * (GLOW_BOOST_MAX - GLOW_BOOST_MIN)) * starGlowExtra
    val activeEmbers = (BASE_EMBERS + (intensity * (MAX_EMBERS - BASE_EMBERS)).toInt())
        .coerceAtMost(MAX_EMBERS)

    val outerAlpha by transition.animateFloat(
        initialValue = 0.10f * glowBoost,
        targetValue = 0.30f * glowBoost,
        animationSpec = glowSpec(GLOW_OUTER_MS),
        label = "glow_outer"
    )
    val midAlpha by transition.animateFloat(
        initialValue = 0.15f * glowBoost,
        targetValue = 0.40f * glowBoost,
        animationSpec = glowSpec(GLOW_MID_MS),
        label = "glow_mid"
    )
    val coreAlpha by transition.animateFloat(
        initialValue = 0.20f * glowBoost,
        targetValue = 0.50f * glowBoost,
        animationSpec = glowSpec(GLOW_CORE_MS),
        label = "glow_core"
    )
    val emberClock by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(EMBER_CYCLE_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ember_clock"
    )
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(ORBIT_CYCLE_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )

    val embers = remember { List(MAX_EMBERS) { Ember.random() } }

    Canvas(modifier = Modifier.size(heroSize)) {
        val c = center
        val r = size.minDimension / 2f

        drawFireGlow(c, r, outerAlpha, midAlpha, coreAlpha, palette)

        for (i in 0 until activeEmbers) {
            val ember = embers[i]
            val phase = i.toFloat() / activeEmbers
            val progress = (emberClock + phase) % 1f
            val color = resolveEmberColor(palette, ember.colorIndex)
            drawEmber(ember, progress, c, r, color)
        }

        drawOrbitalStars(starCount, orbitAngle, c, r, palette)
    }
}

private fun glowSpec(durationMs: Int) = infiniteRepeatable<Float>(
    animation = tween(durationMs, easing = FastOutSlowInEasing),
    repeatMode = RepeatMode.Reverse
)

private fun DrawScope.drawFireGlow(
    center: Offset,
    maxR: Float,
    outerAlpha: Float,
    midAlpha: Float,
    coreAlpha: Float,
    palette: FirePalette
) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to palette.primary.copy(alpha = outerAlpha * 0.35f),
            0.65f to palette.secondary.copy(alpha = outerAlpha * 0.1f),
            1f to Color.Transparent,
            center = center,
            radius = maxR
        ),
        center = center,
        radius = maxR
    )

    drawCircle(
        brush = Brush.radialGradient(
            0f to palette.secondary.copy(alpha = midAlpha * 0.5f),
            0.55f to palette.primary.copy(alpha = midAlpha * 0.12f),
            1f to Color.Transparent,
            center = center,
            radius = maxR * 0.62f
        ),
        center = center,
        radius = maxR * 0.62f
    )

    drawCircle(
        brush = Brush.radialGradient(
            0f to palette.core.copy(alpha = coreAlpha * 0.45f),
            0.45f to palette.primary.copy(alpha = coreAlpha * 0.15f),
            1f to Color.Transparent,
            center = center,
            radius = maxR * 0.38f
        ),
        center = center,
        radius = maxR * 0.38f
    )
}

private fun DrawScope.drawEmber(
    ember: Ember,
    progress: Float,
    center: Offset,
    maxR: Float,
    color: Color
) {
    val wobble = sin(progress * 2.0 * PI * ember.wobbleFreq).toFloat()
    val x = center.x + ember.xOffset * maxR * 0.45f + wobble * ember.wobbleAmp * maxR
    val y = center.y + maxR * 0.12f - progress * ember.riseHeight * maxR * 1.8f

    val alpha = sin(progress * PI).toFloat() * 0.75f
    val dotRadius = ember.sizeFraction * maxR * (1f - progress * 0.35f)

    drawCircle(
        color = color,
        radius = dotRadius * 3f,
        center = Offset(x, y),
        alpha = (alpha * 0.25f).coerceAtLeast(0f)
    )

    drawCircle(
        color = color,
        radius = dotRadius,
        center = Offset(x, y),
        alpha = alpha.coerceAtLeast(0f)
    )
}

private fun DrawScope.drawOrbitalStars(
    starCount: Int,
    orbitAngle: Float,
    center: Offset,
    maxR: Float,
    palette: FirePalette
) {
    if (starCount == 0) return

    val orbitR = maxR * 0.82f

    drawCircle(
        color = palette.accent,
        radius = orbitR,
        center = center,
        style = Stroke(width = 1f),
        alpha = 0.12f
    )

    if (starCount >= 8) {
        drawCircle(
            color = palette.accent,
            radius = orbitR * 1.12f,
            center = center,
            style = Stroke(width = 0.5f),
            alpha = 0.06f
        )
    }

    val angleStep = (2.0 * PI / starCount).toFloat()

    for (i in 0 until starCount) {
        val angle = orbitAngle + i * angleStep
        val cosA = cos(angle.toDouble()).toFloat()
        val sinA = sin(angle.toDouble()).toFloat()

        val twinkle = sin((orbitAngle * (1.5 + i * 0.3) + i * 1.7)).toFloat()
        val alpha = (0.4f + twinkle * 0.6f).coerceIn(0f, 1f)

        val x = center.x + cosA * orbitR
        val y = center.y + sinA * orbitR
        val dotR = maxR * (0.018f + (twinkle + 1f) * 0.006f)

        drawCircle(
            color = palette.core,
            radius = dotR * 3.5f,
            center = Offset(x, y),
            alpha = (alpha * 0.3f).coerceAtLeast(0f)
        )

        drawCircle(
            color = palette.core,
            radius = dotR,
            center = Offset(x, y),
            alpha = alpha
        )

        val crossLen = dotR * 2.5f
        val sparkleAlpha = (alpha * 0.5f).coerceAtLeast(0f)

        drawLine(
            color = palette.accent,
            start = Offset(x - crossLen, y),
            end = Offset(x + crossLen, y),
            strokeWidth = 0.8f,
            alpha = sparkleAlpha
        )
        drawLine(
            color = palette.accent,
            start = Offset(x, y - crossLen),
            end = Offset(x, y + crossLen),
            strokeWidth = 0.8f,
            alpha = sparkleAlpha
        )
    }
}

@Composable
private fun FlickeringFlameIcon(palette: FirePalette, intensity: Float) {
    val transition = rememberInfiniteTransition(label = "flame")

    val wobbleRange = BASE_WOBBLE_DEG + intensity * (MAX_WOBBLE_DEG - BASE_WOBBLE_DEG)
    val breatheRange = BASE_BREATHE + intensity * (MAX_BREATHE - BASE_BREATHE)

    val wobble by transition.animateFloat(
        initialValue = -wobbleRange,
        targetValue = wobbleRange,
        animationSpec = infiniteRepeatable(
            animation = tween(WOBBLE_MS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wobble"
    )

    val breathe by transition.animateFloat(
        initialValue = 1f - breatheRange,
        targetValue = 1f + breatheRange,
        animationSpec = infiniteRepeatable(
            animation = tween(BREATHE_MS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    val colorShift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(COLOR_SHIFT_MS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "color_shift"
    )

    val gradientTop = lerp(palette.primary, palette.secondary, colorShift)
    val gradientBottom = lerp(palette.secondary, palette.accent, colorShift)

    Box(
        modifier = Modifier
            .size(HERO_ICON_BG_SIZE)
            .graphicsLayer {
                rotationZ = wobble
                scaleX = breathe
                scaleY = breathe
            }
            .background(
                brush = Brush.verticalGradient(listOf(gradientTop, gradientBottom)),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(HERO_ICON_SIZE)
        )
    }
}

@Composable
private fun StreakStatusCard(completedToday: Boolean) {
    val statusColor = if (completedToday) SuccessGreen else PendingAmber
    val statusIcon = if (completedToday) {
        Icons.Filled.CheckCircle
    } else {
        Icons.Filled.LocalFireDepartment
    }
    val statusTitle = if (completedToday) {
        stringResource(R.string.streak_info_status_done)
    } else {
        stringResource(R.string.streak_info_status_pending)
    }
    val statusHint = if (completedToday) {
        stringResource(R.string.streak_info_status_done_hint)
    } else {
        stringResource(R.string.streak_info_status_pending_hint)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = statusColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(DesignKitTheme.radius.md)
            )
            .padding(DesignKitTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = statusIcon,
            contentDescription = null,
            tint = statusColor,
            modifier = Modifier.size(STATUS_ICON_SIZE)
        )

        Spacer(Modifier.width(DesignKitTheme.spacing.sm))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = statusTitle,
                style = DesignKitTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = statusColor
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.xxs))

            Text(
                text = statusHint,
                style = DesignKitTheme.typography.bodySmall,
                color = DesignKitTheme.color.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StreakInfoCard(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    body: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = DesignKitTheme.color.surfaceVariant,
                shape = RoundedCornerShape(DesignKitTheme.radius.md)
            )
            .padding(DesignKitTheme.spacing.md),
        horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(INFO_ICON_SIZE)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = DesignKitTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = DesignKitTheme.color.onSurface
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.xxs))

            Text(
                text = body,
                style = DesignKitTheme.typography.bodySmall,
                color = DesignKitTheme.color.onSurfaceVariant
            )
        }
    }
}

private data class Ember(
    val xOffset: Float,
    val riseHeight: Float,
    val wobbleAmp: Float,
    val wobbleFreq: Float,
    val sizeFraction: Float,
    val colorIndex: Int
) {
    companion object {
        private const val PALETTE_SIZE = 4

        fun random(): Ember = Ember(
            xOffset = Random.nextFloat() * 1.6f - 0.8f,
            riseHeight = Random.nextFloat() * 0.15f + 0.28f,
            wobbleAmp = Random.nextFloat() * 0.04f + 0.02f,
            wobbleFreq = Random.nextFloat() * 1.2f + 0.8f,
            sizeFraction = Random.nextFloat() * 0.015f + 0.022f,
            colorIndex = Random.nextInt(PALETTE_SIZE)
        )
    }
}
