package com.prod.designkit.inputs

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.layouts.DesignKitDivider
import com.prod.designkit.tokens.ComponentDefaults

private const val ZWS = '\u200B'

private object CharBreakTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val src = text.text
        if (src.length <= 1) return TransformedText(text, OffsetMapping.Identity)

        val transformed = buildString(src.length * 2 - 1) {
            src.forEachIndexed { i, c ->
                append(c)
                if (i < src.lastIndex) append(ZWS)
            }
        }
        return TransformedText(
            AnnotatedString(transformed),
            ZwsOffsetMapping(originalLength = src.length)
        )
    }
}

private class ZwsOffsetMapping(private val originalLength: Int) : OffsetMapping {

    private val transformedLength: Int
        get() = if (originalLength <= 1) originalLength else originalLength * 2 - 1

    override fun originalToTransformed(offset: Int): Int =
        (offset * 2).coerceIn(0, transformedLength)

    override fun transformedToOriginal(offset: Int): Int =
        ((offset + 1) / 2).coerceIn(0, originalLength)
}

@Composable
fun DesignKitTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String,
    placeholder: String,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    isError: Boolean = false,
    errorText: String? = null,
    onErrorChanged: ((Boolean) -> Unit)? = null,
    suggestions: List<DesignKitTextFieldSuggestion> = emptyList(),
    onSuggestionClick: ((DesignKitTextFieldSuggestion) -> Unit)? = null,
    maxSuggestionsHeight: Dp = ComponentDefaults.TextField.maxSuggestionsHeight,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val colorScheme = DesignKitTheme.color
    val isFocused by interactionSource.collectIsFocusedAsState()
    val radius = DesignKitTheme.radius.md

    var suggestionsCollapsed by remember { mutableStateOf(false) }
    var textFieldValue by remember {
        mutableStateOf(TextFieldValue(value, TextRange(value.length)))
    }

    LaunchedEffect(value) {
        if (textFieldValue.text != value) {
            textFieldValue = TextFieldValue(value, TextRange(value.length))
        }
    }

    val filteredSuggestions = remember(value, suggestions) {
        if (value.isBlank()) {
            emptyList()
        } else {
            suggestions.filter {
                it.primaryText.contains(value, ignoreCase = true)
            }
        }
    }
    val showSuggestions = isFocused && filteredSuggestions.isNotEmpty() && !suggestionsCollapsed

    val inputShape = if (showSuggestions) {
        RoundedCornerShape(topStart = radius, topEnd = radius)
    } else {
        RoundedCornerShape(radius)
    }

    val borderColor by animateColorAsState(
        targetValue = resolveColor(
            isError, isFocused,
            colorScheme.error,
            colorScheme.secondary,
            colorScheme.outline
        ),
        animationSpec = tween(durationMillis = DesignKitTheme.duration.SHORT)
    )

    val labelColor by animateColorAsState(
        targetValue = resolveColor(
            isError, isFocused,
            colorScheme.error,
            colorScheme.secondary,
            colorScheme.onSurfaceVariant
        ),
        animationSpec = tween(durationMillis = DesignKitTheme.duration.SHORT)
    )

    LaunchedEffect(isError) {
        onErrorChanged?.invoke(isError)
    }

    Column(
        modifier = modifier.then(
            if (showSuggestions) Modifier.zIndex(10f) else Modifier
        )
    ) {
        OverlayDropdownLayout(
            input = {
                InputField(
                    textFieldValue = textFieldValue,
                    onTextFieldValueChange = { newValue ->
                        val clean = newValue.text.filterNot { it == ZWS }
                        if (clean != newValue.text) {
                            val cursorShift = newValue.text
                                .take(newValue.selection.start)
                                .count { it == ZWS }
                            textFieldValue = TextFieldValue(
                                text = clean,
                                selection = TextRange(
                                    newValue.selection.start - cursorShift
                                )
                            )
                        } else {
                            textFieldValue = newValue
                        }
                        suggestionsCollapsed = false
                        onValueChange(clean)
                    },
                    label = label,
                    placeholder = placeholder,
                    labelColor = labelColor,
                    borderColor = borderColor,
                    inputShape = inputShape,
                    singleLine = singleLine,
                    maxLines = maxLines,
                    interactionSource = interactionSource
                )
            },
            dropdown = if (showSuggestions) {
                {
                    SuggestionsList(
                        suggestions = filteredSuggestions,
                        maxHeight = maxSuggestionsHeight,
                        radius = radius,
                        onSelect = { suggestion ->
                            suggestionsCollapsed = true

                            val text = suggestion.primaryText
                            textFieldValue = TextFieldValue(text, TextRange(text.length))
                            onValueChange(text)
                            onSuggestionClick?.invoke(suggestion)
                        }
                    )
                }
            } else {
                null
            }
        )

        ErrorText(isError = isError, errorText = errorText)
    }
}

@Composable
private fun OverlayDropdownLayout(
    input: @Composable () -> Unit,
    dropdown: (@Composable () -> Unit)?
) {
    Layout(
        content = {
            input()
            dropdown?.invoke()
        }
    ) { measurables, constraints ->
        val inputPlaceable = measurables[0].measure(constraints)

        val dropdownPlaceable = if (measurables.size > 1) {
            measurables[1].measure(constraints.copy(minHeight = 0))
        } else {
            null
        }

        layout(inputPlaceable.width, inputPlaceable.height) {
            inputPlaceable.placeRelative(0, 0)
            dropdownPlaceable?.placeRelative(0, inputPlaceable.height, zIndex = 10f)
        }
    }
}

@Composable
private fun InputField(
    textFieldValue: TextFieldValue,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    label: String,
    placeholder: String,
    labelColor: Color,
    borderColor: Color,
    inputShape: RoundedCornerShape,
    singleLine: Boolean,
    maxLines: Int,
    interactionSource: MutableInteractionSource
) {
    val colorScheme = DesignKitTheme.color

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = colorScheme.surfaceVariant,
                shape = inputShape
            )
            .border(
                width = ComponentDefaults.TextField.inputBorderWidth,
                color = borderColor,
                shape = inputShape
            )
            .padding(
                horizontal = DesignKitTheme.spacing.sm,
                vertical = DesignKitTheme.spacing.sm
            )
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xxs)) {
            Text(
                text = label,
                style = DesignKitTheme.typography.labelMedium,
                color = labelColor
            )

            BasicTextField(
                value = textFieldValue,
                onValueChange = onTextFieldValueChange,
                singleLine = singleLine,
                maxLines = maxLines,
                textStyle = DesignKitTheme.typography.bodyMedium.copy(
                    color = colorScheme.onSurface
                ),
                visualTransformation = if (singleLine) {
                    VisualTransformation.None
                } else {
                    CharBreakTransformation
                },
                interactionSource = interactionSource,
                cursorBrush = SolidColor(colorScheme.secondary),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { innerTextField ->
                    Box {
                        if (textFieldValue.text.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = DesignKitTheme.typography.bodyMedium,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}

@Composable
private fun SuggestionsList(
    suggestions: List<DesignKitTextFieldSuggestion>,
    maxHeight: Dp,
    radius: Dp,
    onSelect: (DesignKitTextFieldSuggestion) -> Unit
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
            suggestions.forEachIndexed { index, suggestion ->
                SuggestionItem(
                    suggestion = suggestion,
                    onClick = { onSelect(suggestion) }
                )

                if (index < suggestions.lastIndex) {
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
private fun SuggestionItem(
    suggestion: DesignKitTextFieldSuggestion,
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
                text = suggestion.primaryText,
                style = DesignKitTheme.typography.labelLarge,
                color = colorScheme.onSurface
            )

            if (!suggestion.secondaryText.isNullOrBlank()) {
                Text(
                    text = suggestion.secondaryText,
                    style = DesignKitTheme.typography.labelMedium,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }

        if (!suggestion.trailingText.isNullOrBlank()) {
            Text(
                text = suggestion.trailingText,
                style = DesignKitTheme.typography.labelLarge,
                color = colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ErrorText(isError: Boolean, errorText: String?) {
    if (isError && !errorText.isNullOrBlank()) {
        Text(
            modifier = Modifier.padding(top = DesignKitTheme.spacing.sm),
            text = errorText,
            style = DesignKitTheme.typography.labelMedium,
            color = DesignKitTheme.color.error
        )
    }
}

private fun resolveColor(
    isError: Boolean,
    isFocused: Boolean,
    errorColor: Color,
    focusedColor: Color,
    defaultColor: Color
): Color = when {
    isError -> errorColor
    isFocused -> focusedColor
    else -> defaultColor
}

data class DesignKitTextFieldSuggestion(
    val primaryText: String,
    val secondaryText: String? = null,
    val trailingText: String? = null
)