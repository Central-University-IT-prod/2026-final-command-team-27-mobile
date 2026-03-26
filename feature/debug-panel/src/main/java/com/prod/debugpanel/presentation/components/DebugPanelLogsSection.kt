package com.prod.debugpanel.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prod.data.debug.model.DebugLogEntry
import com.prod.data.debug.model.DebugLogLevel
import com.prod.debugpanel.presentation.model.DebugLogFilter
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.chips.DesignKitChip
import com.prod.designkit.components.layouts.DesignKitCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun DebugPanelLogsSection(
    logs: List<DebugLogEntry>,
    selectedFilter: DebugLogFilter,
    onFilterSelected: (DebugLogFilter) -> Unit,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HTTP / Client Logs",
                style = DesignKitTheme.typography.titleLarge,
                color = DesignKitTheme.color.onBackground,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Очистить",
                style = DesignKitTheme.typography.labelMedium,
                color = DesignKitTheme.color.onSurface,
                modifier = Modifier
                    .wrapContentWidth()
                    .background(
                        color = DesignKitTheme.color.surfaceVariant,
                        shape = RoundedCornerShape(DesignKitTheme.radius.pill)
                    )
                    .clickable(onClick = onClearLogs)
                    .padding(
                        horizontal = DesignKitTheme.spacing.sm,
                        vertical = DesignKitTheme.spacing.xs
                    )
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
        ) {
            DebugLogFilter.entries.forEach { filter ->
                DesignKitChip(
                    text = filter.title,
                    selected = selectedFilter == filter,
                    onClick = { onFilterSelected(filter) },
                    animateShape = false
                )
            }
        }

        if (logs.isEmpty()) {
            DesignKitCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = DesignKitTheme.color.surface
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Логи пока пустые. Открой любой сценарий приложения или переключи источник данных.",
                        style = DesignKitTheme.typography.bodyMedium,
                        color = DesignKitTheme.color.onSurfaceVariant
                    )
                }
            }
            return
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
        ) {
            logs.forEach { entry ->
                LogItem(entry = entry)
            }
        }
    }
}

@Composable
private fun LogItem(
    entry: DebugLogEntry,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val accent = when (entry.level) {
        DebugLogLevel.INFO -> DesignKitTheme.color.primary
        DebugLogLevel.SUCCESS -> DesignKitTheme.color.secondary
        DebugLogLevel.WARNING -> DesignKitTheme.color.tertiary
        DebugLogLevel.ERROR -> DesignKitTheme.color.error
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs)
    ) {
        DesignKitCard(
            containerColor = DesignKitTheme.color.surface
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(accent, CircleShape)
                            .padding(6.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.title,
                            style = DesignKitTheme.typography.labelLarge,
                            color = DesignKitTheme.color.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = entry.message,
                            style = DesignKitTheme.typography.bodySmall,
                            color = DesignKitTheme.color.onSurfaceVariant,
                            maxLines = if (expanded) Int.MAX_VALUE else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = timeFormatter.format(Date(entry.timestampMillis)),
                        style = DesignKitTheme.typography.labelSmall,
                        color = accent
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetaPill(text = entry.category.name, color = accent)
                    entry.method?.let { MetaPill(text = it, color = DesignKitTheme.color.primaryContainer) }
                    entry.statusCode?.let { MetaPill(text = it.toString(), color = DesignKitTheme.color.tertiaryContainer) }
                    if (entry.isMock) {
                        MetaPill(text = "МОКИ", color = DesignKitTheme.color.secondaryContainer)
                    }
                }

                AnimatedVisibility(visible = expanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs)) {
                        entry.endpoint?.let {
                            Text(
                                text = it,
                                style = DesignKitTheme.typography.bodySmall,
                                color = DesignKitTheme.color.onSurfaceVariant
                            )
                        }
                        entry.details?.let {
                            Text(
                                text = it,
                                style = DesignKitTheme.typography.bodySmall,
                                color = DesignKitTheme.color.onSurfaceVariant
                            )
                        }
                        Text(
                            text = entry.source,
                            style = DesignKitTheme.typography.labelSmall,
                            color = DesignKitTheme.color.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaPill(
    text: String,
    color: Color
) {
    Text(
        text = text,
        style = DesignKitTheme.typography.labelSmall,
        color = DesignKitTheme.color.onSurface,
        modifier = Modifier
            .background(color, RoundedCornerShape(DesignKitTheme.radius.pill))
            .padding(
                horizontal = DesignKitTheme.spacing.xs,
                vertical = 2.dp
            )
    )
}

private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
