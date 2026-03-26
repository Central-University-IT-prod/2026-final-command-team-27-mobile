package com.prod.debugpanel.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.layouts.DesignKitCard

@Composable
internal fun DebugPanelHeaderCard(
    title: String,
    subtitle: String,
    overallScore: String,
    activeMockCount: Int,
    modifier: Modifier = Modifier
) {
    DesignKitCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = DesignKitTheme.color.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs)
                ) {
                    Text(
                        text = title,
                        style = DesignKitTheme.typography.headlineMedium,
                        color = DesignKitTheme.color.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = DesignKitTheme.typography.titleMedium,
                        color = DesignKitTheme.color.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                DebugBadge(text = overallScore)
            }

            Text(
                text = "Наблюдение за поведением приложения, ключевыми сценариями и источниками данных без изменений на бэкенде.",
                style = DesignKitTheme.typography.bodyMedium,
                color = DesignKitTheme.color.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(DesignKitTheme.spacing.xxs))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
            ) {
                DebugStatusLine(
                    modifier = Modifier.weight(1f),
                    percent = "0%",
                    text = "Нет логов и mock-override."
                )
                DebugStatusLine(
                    modifier = Modifier.weight(1f),
                    percent = "50%",
                    text = "Есть либо логи, либо частичные mock-сценарии."
                )
                DebugStatusLine(
                    modifier = Modifier.weight(1f),
                    percent = "100%",
                    text = "Логи пишутся, а переключатели данных реально работают."
                )
            }

            DebugBadge(
                text = "Активных mock-режимов: $activeMockCount"
            )
        }
    }
}

@Composable
private fun DebugBadge(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                DesignKitTheme.color.secondaryContainer,
                RoundedCornerShape(DesignKitTheme.radius.pill)
            )
            .padding(
                horizontal = DesignKitTheme.spacing.sm,
                vertical = DesignKitTheme.spacing.xs
            )
    ) {
        Text(
            text = text,
            style = DesignKitTheme.typography.labelLarge,
            color = DesignKitTheme.color.onSecondaryContainer,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DebugStatusLine(
    percent: String,
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(
                DesignKitTheme.color.surfaceVariant,
                RoundedCornerShape(DesignKitTheme.radius.lg)
            )
            .padding(DesignKitTheme.spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = percent,
            style = DesignKitTheme.typography.labelLarge,
            color = DesignKitTheme.color.secondary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = text,
            style = DesignKitTheme.typography.bodySmall,
            color = DesignKitTheme.color.onSurfaceVariant
        )
    }
}
