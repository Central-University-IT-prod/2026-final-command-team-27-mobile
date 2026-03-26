package com.prod.meetup_verify.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Paid
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prod.designkit.DesignKitTheme
import com.prod.meetup_verify.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private val SCRIM_COLOR = Color(0xCC000000)
private val SUCCESS_COLOR = Color(0xFF4CAF50)
private val SUCCESS_GLOW = Color(0x404CAF50)
private val CHECK_ICON_SIZE = 80.dp
private const val COIN_COUNT = 10
private val COIN_SIZE = 20.dp
private const val ENTER_MS = 600
private const val EXIT_MS = 400

private const val BACK_BUTTON_DELAY_MS = 1500L

private val COIN_COLORS = listOf(
    Color(0xFFFFD740),
    Color(0xFFFFC107),
    Color(0xFFFFAB40),
    Color(0xFFFF9800)
)

@Composable
internal fun MeetupVerifySuccessOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(ENTER_MS)),
        exit = fadeOut(tween(EXIT_MS)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SCRIM_COLOR),
            contentAlignment = Alignment.Center
        ) {
            CoinParticles()
            SuccessContent(onBackToChat = onDismiss)
        }
    }
}

@Composable
private fun SuccessContent(onBackToChat: () -> Unit) {
    val counterScale = remember { Animatable(0f) }
    val buttonAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        counterScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        delay(BACK_BUTTON_DELAY_MS)
        buttonAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 500)
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.scale(counterScale.value)
    ) {
        PulsingCheckIcon()

        Spacer(Modifier.height(DesignKitTheme.spacing.lg))

        Text(
            text = stringResource(R.string.meetup_success_title),
            style = DesignKitTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.xxs))

        Text(
            text = stringResource(R.string.meetup_success_subtitle),
            style = DesignKitTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.7f)
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.xxxl))

        Box(modifier = Modifier.alpha(buttonAlpha.value)) {
            TextButton(
                onClick = onBackToChat,
                shape = RoundedCornerShape(DesignKitTheme.radius.md),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = stringResource(R.string.meetup_back_to_chat),
                    style = DesignKitTheme.typography.labelLarge,
                    modifier = Modifier.padding(
                        horizontal = DesignKitTheme.spacing.lg,
                        vertical = DesignKitTheme.spacing.xs
                    )
                )
            }
        }
    }
}

@Composable
private fun PulsingCheckIcon() {
    val transition = rememberInfiniteTransition(label = "check_pulse")

    val pulseScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "check_scale"
    )

    val glowAlpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "check_glow"
    )

    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(CHECK_ICON_SIZE * 1.5f)
                .scale(pulseScale)
                .background(
                    color = SUCCESS_GLOW.copy(alpha = glowAlpha),
                    shape = CircleShape
                )
        )

        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = SUCCESS_COLOR,
            modifier = Modifier
                .size(CHECK_ICON_SIZE)
                .scale(pulseScale)
        )
    }
}

@Composable
private fun CoinParticles() {
    val particles = remember {
        List(COIN_COUNT) { CoinParticle.random() }
    }
    particles.forEach { particle ->
        FloatingCoin(particle)
    }
}

@Composable
private fun FloatingCoin(particle: CoinParticle) {
    val transition = rememberInfiniteTransition(
        label = "coin_${particle.hashCode()}"
    )

    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = particle.durationMs,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "coin_progress"
    )

    val yOffset = particle.startY +
        (particle.endY - particle.startY) * progress
    val xWobble = sin(
        progress * PI * 2 * particle.wobbleFreq
    ).toFloat()
    val xOffset = particle.startX +
        xWobble * particle.wobbleAmplitude
    val alpha = 1f - progress

    Icon(
        imageVector = Icons.Filled.Paid,
        contentDescription = null,
        tint = particle.color,
        modifier = Modifier
            .offset(x = xOffset.dp, y = yOffset.dp)
            .size(COIN_SIZE * particle.scale)
            .alpha(alpha * 0.7f)
    )
}

private data class CoinParticle(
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
        fun random(): CoinParticle = CoinParticle(
            startX = Random.nextFloat() * 300f - 150f,
            startY = Random.nextFloat() * 100f + 50f,
            endY = -(Random.nextFloat() * 200f + 100f),
            scale = Random.nextFloat() * 0.5f + 0.5f,
            wobbleAmplitude = Random.nextFloat() * 25f + 10f,
            wobbleFreq = Random.nextFloat() * 1.5f + 0.5f,
            durationMs = Random.nextInt(2000, 3500),
            color = COIN_COLORS.random()
        )
    }
}
