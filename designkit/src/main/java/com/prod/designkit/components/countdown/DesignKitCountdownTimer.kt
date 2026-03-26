package com.prod.designkit.components.countdown

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.tokens.ComponentDefaults
import kotlinx.coroutines.delay

private val ColorCalm = Color(0xFF4CAF50)
private val ColorWarning = Color(0xFFFFC107)
private val ColorUrgent = Color(0xFFFF9800)
private val ColorCritical = Color(0xFFFF1744)

@Composable
fun DesignKitCountdownTimer(
    remainingMs: Long,
    totalDurationMs: Long,
    modifier: Modifier = Modifier,
    showIcon: Boolean = true
) {
    val ratio = (remainingMs.toFloat() / totalDurationMs).coerceIn(0f, 1f)
    val color = resolveCountdownColor(ratio)
    val urgency = 1f - ratio

    val transition = rememberInfiniteTransition(label = "countdown_pulse")
    val pulseScale by transition.animateFloat(
        initialValue = ComponentDefaults.Cashback.pulseMinScale,
        targetValue = ComponentDefaults.Cashback.pulseMinScale +
            (ComponentDefaults.Cashback.pulseMaxScale -
                ComponentDefaults.Cashback.pulseMinScale) * urgency,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (2400 - (urgency * 800).toInt()).coerceAtLeast(1400),
                easing = EaseInOutSine
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "countdown_scale"
    )

    Row(
        modifier = modifier.scale(pulseScale),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xxs)
    ) {
        if (showIcon) {
            Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(DesignKitTheme.iconSize.sm)
            )
        }

        Text(
            text = formatCountdown(remainingMs),
            style = DesignKitTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}

@Composable
fun rememberCountdownMs(
    expiresAtMs: Long
): Long {
    var remainingMs by remember { mutableLongStateOf(computeRemaining(expiresAtMs)) }

    LaunchedEffect(expiresAtMs) {
        while (true) {
            remainingMs = computeRemaining(expiresAtMs)
            if (remainingMs <= 0L) break
            delay(ComponentDefaults.Cashback.tickIntervalMs)
        }
    }

    return remainingMs.coerceAtLeast(0L)
}

private fun computeRemaining(expiresAtMs: Long): Long =
    expiresAtMs - System.currentTimeMillis()

fun resolveCountdownColor(ratio: Float): Color {
    val urgent = ComponentDefaults.Cashback.urgentThreshold
    val critical = ComponentDefaults.Cashback.criticalThreshold

    return when {
        ratio > urgent -> lerp(ColorWarning, ColorCalm, (ratio - urgent) / (1f - urgent))
        ratio > critical -> lerp(ColorUrgent, ColorWarning, (ratio - critical) / (urgent - critical))
        else -> lerp(ColorCritical, ColorUrgent, ratio / critical)
    }
}

private fun formatCountdown(ms: Long): String {
    if (ms <= 0L) return "00:00:00"
    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d:%02d".format(hours, minutes, seconds)
}
