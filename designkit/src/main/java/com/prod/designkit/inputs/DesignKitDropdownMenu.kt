package com.prod.designkit.inputs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.tokens.ComponentDefaults
import com.prod.designkit.layouts.DesignKitDivider

data class DesignKitDropdownOption(
    val id: String,
    val title: String,
    val subtitle: String? = null
)

@Composable
fun DesignKitDropdownMenu(
    options: List<DesignKitDropdownOption>,
    selectedOptionId: String?,
    onOptionSelected: (DesignKitDropdownOption) -> Unit,
    modifier: Modifier = Modifier,
    label: String,
    placeholder: String,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorText: String? = null
) {
    val colorScheme = DesignKitTheme.color
    val radius = DesignKitTheme.radius.md
    var expanded by remember { mutableStateOf(false) }
    var selectionKey by remember { mutableIntStateOf(0) }

    val selectedOption = remember(options, selectedOptionId) {
        options.firstOrNull { it.id == selectedOptionId }
    }

    val animDuration = DesignKitTheme.duration.SHORT

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colorScheme.error
            expanded -> colorScheme.secondary
            else -> colorScheme.outline
        },
        animationSpec = tween(durationMillis = animDuration)
    )

    val anchorShape = if (expanded) {
        RoundedCornerShape(topStart = radius, topEnd = radius)
    } else {
        RoundedCornerShape(radius)
    }

    val iconRotation by animateFloatAsState(
        targetValue = if (expanded) {
            ComponentDefaults.Dropdown.iconRotationExpanded
        } else {
            ComponentDefaults.Dropdown.iconRotationCollapsed
        },
        animationSpec = tween(durationMillis = animDuration)
    )

    Column(
        modifier = modifier.then(
            if (expanded) Modifier.zIndex(10f) else Modifier
        )
    ) {
        DropdownOverlayLayout(
            anchor = {
                DropdownAnchor(
                    label = label,
                    title = selectedOption?.title,
                    placeholder = placeholder,
                    borderColor = borderColor,
                    enabled = enabled,
                    iconRotation = iconRotation,
                    anchorShape = anchorShape,
                    onClick = {
                        if (enabled) expanded = !expanded
                    }
                )
            },
            dropdown = {
                key(selectionKey) {
                    AnimatedVisibility(
                        visible = expanded,
                        enter = expandVertically(
                            expandFrom = Alignment.Top,
                            animationSpec = tween(durationMillis = animDuration)
                        ),
                        exit = shrinkVertically(
                            shrinkTowards = Alignment.Top,
                            animationSpec = tween(durationMillis = animDuration)
                        )
                    ) {
                        DropdownList(
                            options = options,
                            radius = radius,
                            maxHeight = ComponentDefaults.Dropdown.maxMenuHeight,
                            onSelect = { option ->
                                selectionKey++
                                expanded = false
                                onOptionSelected(option)
                            }
                        )
                    }
                }
            }
        )

        if (isError && !errorText.isNullOrBlank()) {
            Text(
                text = errorText,
                modifier = Modifier.padding(top = DesignKitTheme.spacing.sm),
                style = DesignKitTheme.typography.labelMedium,
                color = colorScheme.error
            )
        }
    }
}

@Composable
private fun DropdownOverlayLayout(
    anchor: @Composable () -> Unit,
    dropdown: @Composable () -> Unit
) {
    Layout(
        content = {
            anchor()
            dropdown()
        }
    ) { measurables, constraints ->
        val anchorPlaceable = measurables[0].measure(constraints)

        val dropdownPlaceable = if (measurables.size > 1) {
            measurables[1].measure(constraints.copy(minHeight = 0))
        } else {
            null
        }

        layout(anchorPlaceable.width, anchorPlaceable.height) {
            anchorPlaceable.placeRelative(0, 0)
            dropdownPlaceable?.placeRelative(
                0,
                anchorPlaceable.height,
                zIndex = 10f
            )
        }
    }
}

@Composable
private fun DropdownAnchor(
    label: String,
    title: String?,
    placeholder: String,
    borderColor: Color,
    enabled: Boolean,
    iconRotation: Float,
    anchorShape: RoundedCornerShape,
    onClick: () -> Unit
) {
    val colorScheme = DesignKitTheme.color

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = colorScheme.surfaceVariant,
                shape = anchorShape
            )
            .border(
                width = ComponentDefaults.Dropdown.fieldBorderWidth,
                color = borderColor,
                shape = anchorShape
            )
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(
                horizontal = DesignKitTheme.spacing.sm,
                vertical = DesignKitTheme.spacing.sm
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xxs)
        ) {
            Text(
                text = label,
                style = DesignKitTheme.typography.labelMedium,
                color = if (enabled) {
                    colorScheme.onSurfaceVariant
                } else {
                    colorScheme.outline
                }
            )

            Text(
                text = title ?: placeholder,
                style = DesignKitTheme.typography.bodyMedium,
                color = if (title == null) {
                    colorScheme.onSurfaceVariant
                } else {
                    colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = Icons.Filled.ArrowDropDown,
            contentDescription = null,
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.rotate(iconRotation)
        )
    }
}

@Composable
private fun DropdownList(
    options: List<DesignKitDropdownOption>,
    radius: Dp,
    maxHeight: Dp,
    onSelect: (DesignKitDropdownOption) -> Unit
) {
    val colorScheme = DesignKitTheme.color
    val bottomShape = RoundedCornerShape(
        bottomStart = radius,
        bottomEnd = radius
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = DesignKitTheme.elevation.low,
                shape = bottomShape
            )
            .clip(bottomShape)
            .background(colorScheme.surface)
    ) {
        DesignKitDivider(
            color = colorScheme.outlineVariant.copy(
                alpha = ComponentDefaults.TextField.suggestionDividerAlpha
            )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .verticalScroll(rememberScrollState())
        ) {
            options.forEachIndexed { index, option ->
                DropdownItem(
                    option = option,
                    onClick = { onSelect(option) }
                )

                if (index < options.lastIndex) {
                    DesignKitDivider(
                        color = colorScheme.outlineVariant.copy(
                            alpha = ComponentDefaults.TextField.suggestionDividerAlpha
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun DropdownItem(
    option: DesignKitDropdownOption,
    onClick: () -> Unit
) {
    val colorScheme = DesignKitTheme.color

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = DesignKitTheme.spacing.md,
                vertical = DesignKitTheme.spacing.sm
            ),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xxs)
        ) {
            Text(
                text = option.title,
                style = DesignKitTheme.typography.labelLarge,
                color = colorScheme.onSurface
            )

            if (!option.subtitle.isNullOrBlank()) {
                Text(
                    text = option.subtitle,
                    style = DesignKitTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
