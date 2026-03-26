package com.prod.debugpanel.presentation.components

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.prod.data.debug.model.DebugDataSource
import com.prod.debugpanel.presentation.model.DebugDomainState
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.chips.DesignKitChip
import com.prod.designkit.components.layouts.DesignKitCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DebugPanelSourceSection(
    domains: List<DebugDomainState>,
    onSourceSelected: (DebugDomainState, DebugDataSource) -> Unit,
    onJsonPresetSelected: (DebugDomainState, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
    ) {
        Text(
            text = "Источники данных",
            style = DesignKitTheme.typography.titleLarge,
            color = DesignKitTheme.color.onBackground,
            fontWeight = FontWeight.SemiBold
        )

        domains.forEach { state ->
            SourceCard(
                state = state,
                onSourceSelected = { source -> onSourceSelected(state, source) },
                onJsonPresetSelected = { presetId -> onJsonPresetSelected(state, presetId) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SourceCard(
    state: DebugDomainState,
    onSourceSelected: (DebugDataSource) -> Unit,
    onJsonPresetSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    DesignKitCard(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = DesignKitTheme.spacing.xxxl * 3),
        containerColor = DesignKitTheme.color.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xxs)
                ) {
                    Text(
                        text = state.domain.title,
                        style = DesignKitTheme.typography.titleMedium,
                        color = DesignKitTheme.color.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = state.domain.description,
                        style = DesignKitTheme.typography.bodySmall,
                        color = DesignKitTheme.color.onSurfaceVariant
                    )
                }

                SourceStateBadge(source = state.source)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
            ) {
                DesignKitButton(
                    text = "Live API",
                    onClick = { onSourceSelected(DebugDataSource.LIVE) },
                    modifier = Modifier.weight(1f),
                    containerColor = if (state.source == DebugDataSource.LIVE) {
                        DesignKitTheme.color.primary
                    } else {
                        DesignKitTheme.color.surfaceVariant
                    },
                    contentColor = if (state.source == DebugDataSource.LIVE) {
                        DesignKitTheme.color.onPrimary
                    } else {
                        DesignKitTheme.color.onSurface
                    }
                )
                DesignKitButton(
                    text = "Моки",
                    onClick = { onSourceSelected(DebugDataSource.MOCK) },
                    modifier = Modifier.weight(1f),
                    containerColor = if (state.source == DebugDataSource.MOCK) {
                        DesignKitTheme.color.secondary
                    } else {
                        DesignKitTheme.color.surfaceVariant
                    },
                    contentColor = if (state.source == DebugDataSource.MOCK) {
                        DesignKitTheme.color.onSecondary
                    } else {
                        DesignKitTheme.color.onSurface
                    }
                )
                DesignKitButton(
                    text = "JSON",
                    onClick = { onSourceSelected(DebugDataSource.JSON_PRESET) },
                    modifier = Modifier.weight(1f),
                    containerColor = if (state.source == DebugDataSource.JSON_PRESET) {
                        DesignKitTheme.color.tertiary
                    } else {
                        DesignKitTheme.color.surfaceVariant
                    },
                    contentColor = if (state.source == DebugDataSource.JSON_PRESET) {
                        DesignKitTheme.color.onTertiary
                    } else {
                        DesignKitTheme.color.onSurface
                    }
                )
            }

            if (state.presets.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs)
                ) {
                    Text(
                        text = "JSON-пресеты",
                        style = DesignKitTheme.typography.labelLarge,
                        color = DesignKitTheme.color.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs),
                        verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs)
                    ) {
                        state.presets.forEach { preset ->
                            DesignKitChip(
                                text = preset.title,
                                selected = state.selectedPresetId == preset.id,
                                onClick = { onJsonPresetSelected(preset.id) },
                                animateShape = false
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceStateBadge(
    source: DebugDataSource,
    modifier: Modifier = Modifier
) {
    Text(
        text = when (source) {
            DebugDataSource.MOCK -> "Моки"
            DebugDataSource.JSON_PRESET -> "JSON"
            DebugDataSource.LIVE -> "Live API"
        },
        style = DesignKitTheme.typography.labelMedium,
        color = if (source == DebugDataSource.MOCK) {
            DesignKitTheme.color.onSecondaryContainer
        } else if (source == DebugDataSource.JSON_PRESET) {
            DesignKitTheme.color.onTertiaryContainer
        } else {
            DesignKitTheme.color.onPrimaryContainer
        },
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .background(
                color = if (source == DebugDataSource.MOCK) {
                    DesignKitTheme.color.secondaryContainer
                } else if (source == DebugDataSource.JSON_PRESET) {
                    DesignKitTheme.color.tertiaryContainer
                } else {
                    DesignKitTheme.color.primaryContainer
                },
                shape = RoundedCornerShape(DesignKitTheme.radius.pill)
            )
            .padding(
                horizontal = DesignKitTheme.spacing.sm,
                vertical = DesignKitTheme.spacing.xxs
            )
    )
}
