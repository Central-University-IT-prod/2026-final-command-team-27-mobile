package com.prod.debugpanel.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prod.debugpanel.presentation.model.DebugSummaryItem
import com.prod.designkit.DesignKitTheme

@Composable
internal fun DebugPanelSummarySection(
    items: List<DebugSummaryItem>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
    ) {
        Text(
            text = "Сводка",
            style = DesignKitTheme.typography.titleLarge,
            color = DesignKitTheme.color.onBackground,
            fontWeight = FontWeight.SemiBold
        )

        items.chunked(2).forEachIndexed { rowIndex, chunk ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
            ) {
                chunk.forEachIndexed { index, item ->
                    SummaryCard(
                        item = item,
                        accentColor = summaryAccentColor(rowIndex * 2 + index),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                if (chunk.size == 1) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {}
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    item: DebugSummaryItem,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                DesignKitTheme.color.surface,
                RoundedCornerShape(DesignKitTheme.radius.lg)
            )
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.25f),
                shape = RoundedCornerShape(DesignKitTheme.radius.lg)
            )
            .padding(DesignKitTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs)
    ) {
        Text(
            text = item.title,
            style = DesignKitTheme.typography.labelLarge,
            color = DesignKitTheme.color.onSurfaceVariant
        )
        Text(
            text = item.value,
            style = DesignKitTheme.typography.headlineSmall,
            color = accentColor,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = item.hint,
            style = DesignKitTheme.typography.bodySmall,
            color = DesignKitTheme.color.onSurfaceVariant
        )
    }
}

@Composable
private fun summaryAccentColor(index: Int): Color = when (index % 4) {
    0 -> DesignKitTheme.color.primary
    1 -> DesignKitTheme.color.secondary
    2 -> DesignKitTheme.color.tertiary
    else -> DesignKitTheme.color.error
}
