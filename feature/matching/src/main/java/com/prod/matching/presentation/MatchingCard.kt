package com.prod.matching.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.image.DesignKitAsyncImage
import com.prod.designkit.components.swipe.DesignKitSwipeCard
import com.prod.domain.profile.model.Gender
import com.prod.matching.R
import kotlin.math.abs

private val LIKE_COLOR = Color(0xFF4CAF50)
private val NOPE_COLOR = Color(0xFFF44336)

private val CARD_GRADIENTS = listOf(
    listOf(Color(0xFF667EEA), Color(0xFF764BA2)),
    listOf(Color(0xFFF093FB), Color(0xFFF5576C)),
    listOf(Color(0xFF4FACFE), Color(0xFF00F2FE)),
    listOf(Color(0xFF43E97B), Color(0xFF38F9D7)),
    listOf(Color(0xFFFA709A), Color(0xFFFEE140)),
    listOf(Color(0xFFA18CD1), Color(0xFFFBC2EB)),
)

private const val BOTTOM_GRADIENT_FRACTION = 0.4f
private const val BOTTOM_GRADIENT_ALPHA = 0.75f
private const val REPORT_ICON_SIZE = 28
private const val SWIPE_ICON_SIZE = 72
private const val SWIPE_ICON_BG_SIZE = 96
private const val BADGE_BG_ALPHA = 0.55f

@Composable
internal fun MatchingCard(
    candidate: MatchCandidate,
    swipeProgress: Float,
    onReport: () -> Unit,
    onLearnMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    DesignKitSwipeCard(
        modifier = modifier.fillMaxSize(),
        swipeProgress = swipeProgress,
        likeEdgeColor = LIKE_COLOR,
        nopeEdgeColor = NOPE_COLOR,
        likeOverlay = { alpha ->
            SwipeIcon(
                icon = Icons.Outlined.Favorite,
                color = LIKE_COLOR,
                alpha = alpha,
                modifier = Modifier.align(Alignment.Center)
            )
        },
        nopeOverlay = { alpha ->
            SwipeIcon(
                icon = Icons.Outlined.Close,
                color = NOPE_COLOR,
                alpha = alpha,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    ) {
        CardBackground(
            name = candidate.profile.name,
            photoUrl = candidate.profile.photoUrl
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(BOTTOM_GRADIENT_FRACTION)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = BOTTOM_GRADIENT_ALPHA)
                        )
                    )
                )
        )

        CardInfo(
            candidate = candidate,
            onLearnMore = onLearnMore,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(DesignKitTheme.spacing.md)
        )

        IconButton(
            onClick = onReport,
            colors = IconButtonDefaults.iconButtonColors(
                contentColor = NOPE_COLOR
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(DesignKitTheme.spacing.xs)
        ) {
            Icon(
                imageVector = Icons.Outlined.Flag,
                contentDescription = stringResource(R.string.matching_report),
                modifier = Modifier.size(REPORT_ICON_SIZE.dp)
            )
        }
    }
}

@Composable
private fun BoxScope.CardBackground(
    name: String,
    photoUrl: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2C2C2E))
    )

    if (photoUrl.isNotEmpty()) {
        DesignKitAsyncImage(
            model = photoUrl,
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        val gradientIndex = abs(name.hashCode()) % CARD_GRADIENTS.size
        val gradient = Brush.linearGradient(CARD_GRADIENTS[gradientIndex])

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.firstOrNull()?.uppercase() ?: "?",
                style = DesignKitTheme.typography.displayLarge,
                color = Color.White.copy(alpha = 0.3f),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CardInfo(
    candidate: MatchCandidate,
    onLearnMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (candidate.isInterestedInYou) {
            InterestBadge(gender = candidate.profile.gender)
            Spacer(Modifier.height(DesignKitTheme.spacing.xs))
        }

        Text(
            text = "${candidate.profile.name}, ${candidate.profile.age}",
            style = DesignKitTheme.typography.headlineSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        if (candidate.matchReason.isNotEmpty()) {
            Spacer(Modifier.height(DesignKitTheme.spacing.xxs))

            Text(
                text = stringResource(
                    R.string.matching_reason_prefix,
                    candidate.matchReason
                ),
                style = DesignKitTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.sm))

        DesignKitButton(
            text = stringResource(R.string.matching_learn_more),
            onClick = onLearnMore,
            modifier = Modifier.fillMaxWidth(),
            containerColor = DesignKitTheme.color.surface,
            contentColor = DesignKitTheme.color.onSurface,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    modifier = Modifier.size(DesignKitTheme.iconSize.sm),
                    tint = DesignKitTheme.color.onSurface
                )
            }
        )
    }
}

@Composable
private fun InterestBadge(
    gender: Gender,
    modifier: Modifier = Modifier
) {
    val text = when (gender) {
        Gender.MALE -> stringResource(R.string.matching_interested_male)
        Gender.FEMALE -> stringResource(R.string.matching_interested_female)
    }

    Text(
        text = text,
        style = DesignKitTheme.typography.labelMedium,
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .background(
                color = DesignKitTheme.color.tertiary.copy(alpha = BADGE_BG_ALPHA),
                shape = RoundedCornerShape(DesignKitTheme.spacing.xs)
            )
            .padding(
                horizontal = DesignKitTheme.spacing.sm,
                vertical = DesignKitTheme.spacing.xxs
            )
    )
}

@Composable
private fun SwipeIcon(
    icon: ImageVector,
    color: Color,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .graphicsLayer { this.alpha = alpha }
            .size(SWIPE_ICON_BG_SIZE.dp)
            .background(
                color = color.copy(alpha = 0.2f),
                shape = CircleShape
            )
            .border(
                width = 3.dp,
                color = color,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(SWIPE_ICON_SIZE.dp)
        )
    }
}
