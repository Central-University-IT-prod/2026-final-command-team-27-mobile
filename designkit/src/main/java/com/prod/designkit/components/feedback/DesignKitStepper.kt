package com.prod.designkit.components.feedback

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.tokens.ComponentDefaults

@Composable
fun DesignKitStepper(
    totalSteps: Int,
    currentStep: Int,
    modifier: Modifier = Modifier,
    activeColor: Color = DesignKitTheme.color.primary,
    inactiveColor: Color = DesignKitTheme.color.surfaceVariant
) {
    val shape = RoundedCornerShape(DesignKitTheme.radius.pill)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            ComponentDefaults.Stepper.stepSpacing
        )
    ) {
        repeat(totalSteps) { index ->
            val isActive = index < currentStep

            val color by animateColorAsState(
                targetValue = if (isActive) activeColor else inactiveColor,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "stepColor"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(ComponentDefaults.Stepper.stepHeight)
                    .clip(shape)
                    .background(color)
            )
        }
    }
}
