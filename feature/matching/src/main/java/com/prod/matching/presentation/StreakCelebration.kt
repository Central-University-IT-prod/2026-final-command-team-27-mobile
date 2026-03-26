package com.prod.matching.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prod.designkit.DesignKitTheme
import com.prod.matching.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private val SCRIM_COLOR = Color(0xCC000000)
private val FIRE_COLOR = Color(0xFFFF6D00)
private val FIRE_GLOW_COLOR = Color(0x40FF6D00)
private val FIRE_ICON_SIZE = 80.dp
private val PARTICLE_SIZE = 24.dp
private const val PARTICLE_COUNT = 8
private const val AUTO_DISMISS_MS = 3000L
private const val ENTER_DURATION = 600
private const val EXIT_DURATION = 400

@Composable
internal fun StreakCelebration(
    visible: Boolean,
    streakCount: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(ENTER_DURATION)),
        exit = fadeOut(tween(EXIT_DURATION)),
        modifier = modifier
    ) {
        LaunchedEffect(Unit) {
            delay(AUTO_DISMISS_MS)
            onDismiss()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SCRIM_COLOR)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            FireParticles()

            CelebrationContent(streakCount = streakCount)
        }
    }
}

@Composable
private fun CelebrationContent(streakCount: Int) {
    var appeared by remember { mutableStateOf(false) }
    val counterScale = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        appeared = true
        counterScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.scale(counterScale.value)
    ) {
        PulsingFireIcon()

        Spacer(Modifier.height(DesignKitTheme.spacing.md))

        Text(
            text = streakCount.toString(),
            style = DesignKitTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold,
            color = FIRE_COLOR
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.xs))

        Text(
            text = stringResource(R.string.streak_celebration_title),
            style = DesignKitTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.xxs))

        Text(
            text = stringResource(R.string.streak_celebration_subtitle),
            style = DesignKitTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun PulsingFireIcon() {
    val infiniteTransition = rememberInfiniteTransition(label = "fire_pulse")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fire_scale"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fire_glow"
    )

    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(FIRE_ICON_SIZE * 1.5f)
                .scale(pulseScale)
                .background(
                    color = FIRE_GLOW_COLOR.copy(alpha = glowAlpha),
                    shape = androidx.compose.foundation.shape.CircleShape
                )
        )

        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            tint = FIRE_COLOR,
            modifier = Modifier
                .size(FIRE_ICON_SIZE)
                .scale(pulseScale)
        )
    }
}

@Composable
private fun FireParticles() {
    val particles = remember {
        List(PARTICLE_COUNT) { FireParticle.random() }
    }

    particles.forEach { particle ->
        FloatingParticle(particle)
    }
}

@Composable
private fun FloatingParticle(particle: FireParticle) {
    val infiniteTransition = rememberInfiniteTransition(
        label = "particle_${particle.hashCode()}"
    )

    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = particle.durationMs,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_progress"
    )

    val yOffset = particle.startY + (particle.endY - particle.startY) * progress
    val xWobble = sin(progress * PI * 2 * particle.wobbleFreq).toFloat()
    val xOffset = particle.startX + xWobble * particle.wobbleAmplitude
    val alpha = 1f - progress

    Icon(
        imageVector = Icons.Filled.LocalFireDepartment,
        contentDescription = null,
        tint = particle.color,
        modifier = Modifier
            .offset(x = xOffset.dp, y = yOffset.dp)
            .size(PARTICLE_SIZE * particle.scale)
            .alpha(alpha * 0.6f)
    )
}

private data class FireParticle(
    val startX: Float,
    val startY: Float,
    val endY: Float,
    val scale: Float,
    val wobbleAmplitude: Float,
    val wobbleFreq: Float,
    val durationMs: Int,
    val color: Color
) {
    companion object {
        private val PARTICLE_COLORS = listOf(
            Color(0xFFFF6D00),
            Color(0xFFFF9100),
            Color(0xFFFFAB40),
            Color(0xFFFFD740),
        )

        fun random(): FireParticle = FireParticle(
            startX = Random.nextFloat() * 300f - 150f,
            startY = Random.nextFloat() * 100f + 50f,
            endY = -(Random.nextFloat() * 200f + 100f),
            scale = Random.nextFloat() * 0.6f + 0.4f,
            wobbleAmplitude = Random.nextFloat() * 30f + 10f,
            wobbleFreq = Random.nextFloat() * 1.5f + 0.5f,
            durationMs = Random.nextInt(2000, 3500),
            color = PARTICLE_COLORS.random()
        )
    }
}
