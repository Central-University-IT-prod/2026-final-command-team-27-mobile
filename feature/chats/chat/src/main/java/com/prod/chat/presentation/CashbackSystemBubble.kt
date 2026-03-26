@file:OptIn(ExperimentalTime::class)

package com.prod.chat.presentation

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prod.chat.R
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.countdown.DesignKitCountdownTimer
import com.prod.designkit.components.countdown.rememberCountdownMs
import com.prod.designkit.components.countdown.resolveCountdownColor
import com.prod.designkit.tokens.ComponentDefaults
import com.prod.domain.cashback.model.CashbackOffer
import com.prod.domain.cashback.model.CashbackStatus
import com.prod.domain.cashback.model.CashbackType
import kotlin.time.ExperimentalTime

private val ICON_BOX_SIZE = 44.dp
private val CLAIMED_COLOR = Color(0xFF4CAF50)
private val EXPIRED_COLOR = Color(0xFF757575)

@Composable
internal fun CashbackSystemBubble(
    offer: CashbackOffer,
    onClaimClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (offer.status) {
        CashbackStatus.AVAILABLE -> AvailableBubble(
            offer = offer,
            onClaimClick = onClaimClick,
            modifier = modifier
        )
        CashbackStatus.CLAIMED -> ClaimedBubble(
            offer = offer,
            onDismiss = onDismiss,
            modifier = modifier
        )
        CashbackStatus.EXPIRED -> ExpiredBubble(
            offer = offer,
            modifier = modifier
        )
    }
}

@Composable
private fun AvailableBubble(
    offer: CashbackOffer,
    onClaimClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val expiresAtMs = offer.expiresAt.toEpochMilliseconds()
    val remainingMs = rememberCountdownMs(expiresAtMs)
    val totalMs = ComponentDefaults.Cashback.totalDurationMs
    val ratio = (remainingMs.toFloat() / totalMs).coerceIn(0f, 1f)
    val borderColor = resolveCountdownColor(ratio)

    val urgency = 1f - ratio
    val transition = rememberInfiniteTransition(label = "cashback_glow")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.65f + urgency * 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (2400 - (urgency * 800).toInt())
                    .coerceAtLeast(1400),
                easing = EaseInOutSine
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val iconScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f + urgency * 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1800,
                easing = EaseInOutSine
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_scale"
    )

    val shape = RoundedCornerShape(DesignKitTheme.radius.lg)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = ComponentDefaults.Cashback.borderWidth,
                color = borderColor.copy(alpha = glowAlpha),
                shape = shape
            )
            .background(
                color = DesignKitTheme.color.surfaceVariant,
                shape = shape
            )
            .padding(DesignKitTheme.spacing.md)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            BurningIcon(
                color = borderColor,
                scale = iconScale,
                glowAlpha = glowAlpha
            )

            Spacer(Modifier.width(DesignKitTheme.spacing.sm))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        when (offer.type) {
                            CashbackType.FIRST_MEETUP -> R.string.cashback_title_first_meetup
                            CashbackType.REENGAGEMENT -> R.string.cashback_title_reengagement
                        }
                    ),
                    style = DesignKitTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DesignKitTheme.color.onSurface
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = stringResource(R.string.cashback_percentage, offer.percentage),
                    style = DesignKitTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = borderColor
                )
            }

            DesignKitCountdownTimer(
                remainingMs = remainingMs,
                totalDurationMs = totalMs
            )
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.xs))

        Text(
            text = stringResource(
                when (offer.type) {
                    CashbackType.FIRST_MEETUP -> R.string.cashback_meet_first
                    CashbackType.REENGAGEMENT -> R.string.cashback_meet_reengagement
                }
            ),
            style = DesignKitTheme.typography.bodySmall,
            color = DesignKitTheme.color.onSurfaceVariant
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.sm))

        DesignKitButton(
            text = stringResource(R.string.cashback_claim),
            onClick = onClaimClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ClaimedBubble(
    offer: CashbackOffer,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(DesignKitTheme.radius.lg)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = ComponentDefaults.Cashback.borderWidth,
                color = CLAIMED_COLOR.copy(alpha = 0.4f),
                shape = shape
            )
            .background(
                color = DesignKitTheme.color.surfaceVariant,
                shape = shape
            )
            .padding(DesignKitTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = CLAIMED_COLOR,
            modifier = Modifier.size(ComponentDefaults.Cashback.iconSize)
        )

        Spacer(Modifier.width(DesignKitTheme.spacing.sm))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.cashback_claimed),
                style = DesignKitTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = CLAIMED_COLOR
            )

            Text(
                text = stringResource(R.string.cashback_percentage, offer.percentage),
                style = DesignKitTheme.typography.bodyMedium,
                color = DesignKitTheme.color.onSurfaceVariant
            )
        }

        IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = null,
                tint = DesignKitTheme.color.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ExpiredBubble(
    offer: CashbackOffer,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(DesignKitTheme.radius.lg)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = ComponentDefaults.Cashback.borderWidth,
                color = EXPIRED_COLOR.copy(alpha = 0.3f),
                shape = shape
            )
            .background(
                color = DesignKitTheme.color.surfaceVariant.copy(alpha = 0.5f),
                shape = shape
            )
            .padding(DesignKitTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.TimerOff,
            contentDescription = null,
            tint = EXPIRED_COLOR,
            modifier = Modifier.size(ComponentDefaults.Cashback.iconSize)
        )

        Spacer(Modifier.width(DesignKitTheme.spacing.sm))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.cashback_expired),
                style = DesignKitTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = EXPIRED_COLOR
            )

            Text(
                text = stringResource(R.string.cashback_percentage, offer.percentage),
                style = DesignKitTheme.typography.bodyMedium,
                color = EXPIRED_COLOR.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun BurningIcon(
    color: Color,
    scale: Float,
    glowAlpha: Float,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(ICON_BOX_SIZE)
    ) {
        Box(
            modifier = Modifier
                .size(ICON_BOX_SIZE)
                .scale(scale)
                .background(
                    color = color.copy(alpha = glowAlpha * 0.3f),
                    shape = CircleShape
                )
        )

        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            tint = color,
            modifier = Modifier
                .size(ComponentDefaults.Cashback.iconSize)
                .scale(scale)
        )
    }
}
