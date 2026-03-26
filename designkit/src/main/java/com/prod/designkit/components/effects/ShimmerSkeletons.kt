package com.prod.designkit.components.effects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prod.designkit.DesignKitTheme

@Composable
fun ShimmerLine(
    modifier: Modifier = Modifier,
    height: Dp = 14.dp
) {
    DesignKitShimmerEffect(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(DesignKitTheme.radius.sm)
    )
}

@Composable
fun ShimmerCircle(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    DesignKitShimmerEffect(
        modifier = modifier.size(size),
        shape = CircleShape
    )
}

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    height: Dp = 100.dp
) {
    DesignKitShimmerEffect(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(DesignKitTheme.radius.md)
    )
}

@Composable
fun MatchingCardSkeleton(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        DesignKitShimmerEffect(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(DesignKitTheme.radius.lg)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(DesignKitTheme.spacing.md)
        ) {
            ShimmerLine(
                modifier = Modifier.width(180.dp),
                height = 24.dp
            )
            Spacer(Modifier.height(DesignKitTheme.spacing.xs))
            ShimmerLine(
                modifier = Modifier.width(120.dp),
                height = 14.dp
            )
            Spacer(Modifier.height(DesignKitTheme.spacing.sm))
            DesignKitShimmerEffect(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(DesignKitTheme.radius.xl)
            )
        }
    }
}

@Composable
fun ChatListItemSkeleton(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = DesignKitTheme.spacing.screenHorizontal,
                vertical = DesignKitTheme.spacing.sm
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerCircle(size = 56.dp)

        Spacer(Modifier.width(DesignKitTheme.spacing.sm))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ShimmerLine(
                    modifier = Modifier.width(100.dp),
                    height = 16.dp
                )
                ShimmerLine(
                    modifier = Modifier.width(40.dp),
                    height = 12.dp
                )
            }
            Spacer(Modifier.height(DesignKitTheme.spacing.xs))
            ShimmerLine(
                modifier = Modifier.fillMaxWidth(0.7f),
                height = 14.dp
            )
        }
    }
}

@Composable
fun ChatListLoadingSkeleton(
    modifier: Modifier = Modifier,
    itemCount: Int = 8
) {
    Column(modifier = modifier) {
        repeat(itemCount) {
            ChatListItemSkeleton()
        }
    }
}

@Composable
fun MessageBubbleSkeleton(
    isCurrentUser: Boolean,
    modifier: Modifier = Modifier,
    width: Dp = 200.dp
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = if (isCurrentUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Column {
            DesignKitShimmerEffect(
                modifier = Modifier
                    .width(width)
                    .height(48.dp),
                shape = RoundedCornerShape(
                    topStart = DesignKitTheme.radius.lg,
                    topEnd = DesignKitTheme.radius.lg,
                    bottomStart = if (isCurrentUser) DesignKitTheme.radius.lg else DesignKitTheme.radius.xs,
                    bottomEnd = if (isCurrentUser) DesignKitTheme.radius.xs else DesignKitTheme.radius.lg
                )
            )
        }
    }
}

@Composable
fun ChatLoadingSkeleton(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DesignKitTheme.spacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
    ) {
        Spacer(Modifier.height(DesignKitTheme.spacing.sm))
        MessageBubbleSkeleton(isCurrentUser = false, width = 220.dp)
        MessageBubbleSkeleton(isCurrentUser = true, width = 180.dp)
        MessageBubbleSkeleton(isCurrentUser = false, width = 160.dp)
        MessageBubbleSkeleton(isCurrentUser = true, width = 240.dp)
        MessageBubbleSkeleton(isCurrentUser = false, width = 200.dp)
    }
}

@Composable
fun ProfileSkeleton(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DesignKitTheme.spacing.screenHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(DesignKitTheme.spacing.xl))

        ShimmerCircle(size = 120.dp)

        Spacer(Modifier.height(DesignKitTheme.spacing.md))

        ShimmerLine(
            modifier = Modifier.width(140.dp),
            height = 24.dp
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.lg))

        ShimmerLine(
            modifier = Modifier.width(80.dp),
            height = 16.dp
        )
        Spacer(Modifier.height(DesignKitTheme.spacing.xs))
        ShimmerBox(height = 48.dp)

        Spacer(Modifier.height(DesignKitTheme.spacing.lg))

        ShimmerLine(
            modifier = Modifier.width(80.dp),
            height = 16.dp
        )
        Spacer(Modifier.height(DesignKitTheme.spacing.xs))
        ShimmerBox(height = 72.dp)

        Spacer(Modifier.height(DesignKitTheme.spacing.lg))

        ShimmerLine(
            modifier = Modifier.width(80.dp),
            height = 16.dp
        )
        Spacer(Modifier.height(DesignKitTheme.spacing.xs))
        Row(
            horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
        ) {
            repeat(3) {
                DesignKitShimmerEffect(
                    modifier = Modifier
                        .width(80.dp)
                        .height(32.dp),
                    shape = RoundedCornerShape(DesignKitTheme.radius.pill)
                )
            }
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.lg))

        ShimmerLine(
            modifier = Modifier.width(80.dp),
            height = 16.dp
        )
        Spacer(Modifier.height(DesignKitTheme.spacing.xs))
        ShimmerBox(height = 80.dp)
    }
}
