package com.prod.matching.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prod.designkit.DesignKitTheme

private val FIRE_ICON_SIZE = 20.dp
private const val ACTIVE_SCALE = 1.1f
private const val INACTIVE_SCALE = 1.0f

@Composable
internal fun StreakBadge(
    streak: StreakState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(streak.count) { resolveFirePalette(streak.count) }

    val scale by animateFloatAsState(
        targetValue = if (streak.completedToday) ACTIVE_SCALE else INACTIVE_SCALE,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 300f),
        label = "streak_scale"
    )

    val bgColor by animateColorAsState(
        targetValue = palette.primary.copy(
            alpha = if (streak.completedToday) 0.2f else 0.1f
        ),
        label = "streak_bg"
    )

    val iconColor by animateColorAsState(
        targetValue = if (streak.completedToday) palette.secondary else palette.primary,
        label = "streak_icon"
    )

    val shape = RoundedCornerShape(DesignKitTheme.radius.pill)

    Row(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(color = bgColor, shape = shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(
                horizontal = DesignKitTheme.spacing.sm,
                vertical = DesignKitTheme.spacing.xxs
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xxs)
    ) {
        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(FIRE_ICON_SIZE)
        )

        Text(
            text = streak.count.toString(),
            style = DesignKitTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = DesignKitTheme.color.onBackground
        )
    }
}
