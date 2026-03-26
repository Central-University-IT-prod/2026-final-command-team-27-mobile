package com.prod.form.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.feedback.DesignKitDatePicker
import com.prod.designkit.tokens.ComponentDefaults
import com.prod.designkit.utils.bringIntoViewOnFocus
import com.prod.domain.profile.model.Gender
import com.prod.form.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
internal fun FormProfileContent(
    state: ProfileState,
    onGenderSelected: (Gender) -> Unit,
    onLookingForToggled: (Gender) -> Unit,
    onBirthDateSelected: (LocalDate) -> Unit,
    onBioChanged: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DesignKitTheme.color.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = DesignKitTheme.spacing.screenHorizontal)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = DesignKitTheme.spacing.xxxl)
        ) {
            FormHeader(
                title = stringResource(R.string.form_profile_title),
                subtitle = stringResource(R.string.form_profile_subtitle)
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.xxl))

            GenderSelector(
                selected = state.gender,
                isError = state.genderError,
                onSelect = onGenderSelected
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.md))

            LookingForSection(
                selected = state.lookingFor,
                isError = state.lookingForError,
                onToggle = onLookingForToggled
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.md))

            BirthDateField(
                date = state.birthDate,
                isError = state.birthDateError,
                onDateSelected = onBirthDateSelected
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.md))

            BioTextField(
                value = state.bio,
                isError = state.bioError,
                onValueChange = onBioChanged
            )
        }

        FormBottomBar(
            onNext = {
                keyboardController?.hide()
                onNext()
            },
            onBack = onBack
        )
    }
}

@Composable
private fun GenderSelector(
    selected: Gender?,
    isError: Boolean,
    onSelect: (Gender) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = DesignKitTheme.color

    Column(modifier = modifier) {
        val labelColor by animateColorAsState(
            targetValue = if (isError) colorScheme.error
            else colorScheme.onSurfaceVariant,
            animationSpec = tween(DesignKitTheme.duration.SHORT),
            label = "genderLabel"
        )

        Text(
            text = stringResource(R.string.form_gender_label),
            style = DesignKitTheme.typography.labelMedium,
            color = labelColor
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.xs))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                DesignKitTheme.spacing.sm
            )
        ) {
            GenderChip(
                text = stringResource(R.string.form_gender_male),
                isSelected = selected == Gender.MALE,
                isError = isError && selected == null,
                onClick = { onSelect(Gender.MALE) },
                modifier = Modifier.weight(1f)
            )

            GenderChip(
                text = stringResource(R.string.form_gender_female),
                isSelected = selected == Gender.FEMALE,
                isError = isError && selected == null,
                onClick = { onSelect(Gender.FEMALE) },
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedVisibility(
            visible = isError,
            enter = fadeIn(tween(ERROR_ANIM_DURATION)) +
                    expandVertically(tween(ERROR_ANIM_DURATION)),
            exit = fadeOut(tween(ERROR_ANIM_DURATION)) +
                    shrinkVertically(tween(ERROR_ANIM_DURATION))
        ) {
            Text(
                text = stringResource(R.string.form_gender_error),
                style = DesignKitTheme.typography.labelMedium,
                color = colorScheme.error,
                modifier = Modifier.padding(top = DesignKitTheme.spacing.sm)
            )
        }
    }
}

@Composable
private fun LookingForSection(
    selected: Set<Gender>,
    isError: Boolean,
    onToggle: (Gender) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = DesignKitTheme.color

    Column(modifier = modifier) {
        val labelColor by animateColorAsState(
            targetValue = if (isError) colorScheme.error
            else colorScheme.onSurfaceVariant,
            animationSpec = tween(DesignKitTheme.duration.SHORT),
            label = "lookingForLabel"
        )

        Text(
            text = stringResource(R.string.form_looking_for_label),
            style = DesignKitTheme.typography.labelMedium,
            color = labelColor
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.xs))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                DesignKitTheme.spacing.sm
            )
        ) {
            GenderChip(
                text = stringResource(R.string.form_gender_male),
                isSelected = Gender.MALE in selected,
                isError = isError && selected.isEmpty(),
                onClick = { onToggle(Gender.MALE) },
                modifier = Modifier.weight(1f)
            )

            GenderChip(
                text = stringResource(R.string.form_gender_female),
                isSelected = Gender.FEMALE in selected,
                isError = isError && selected.isEmpty(),
                onClick = { onToggle(Gender.FEMALE) },
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedVisibility(
            visible = isError,
            enter = fadeIn(tween(ERROR_ANIM_DURATION)) +
                    expandVertically(tween(ERROR_ANIM_DURATION)),
            exit = fadeOut(tween(ERROR_ANIM_DURATION)) +
                    shrinkVertically(tween(ERROR_ANIM_DURATION))
        ) {
            Text(
                text = stringResource(R.string.form_looking_for_error),
                style = DesignKitTheme.typography.labelMedium,
                color = colorScheme.error,
                modifier = Modifier.padding(top = DesignKitTheme.spacing.sm)
            )
        }
    }
}

@Composable
private fun GenderChip(
    text: String,
    isSelected: Boolean,
    isError: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = DesignKitTheme.color
    val shape = RoundedCornerShape(DesignKitTheme.radius.md)

    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.secondary
        else colorScheme.surfaceVariant,
        animationSpec = tween(DesignKitTheme.duration.SHORT),
        label = "chipBg"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colorScheme.error
            isSelected -> colorScheme.secondary
            else -> colorScheme.outline
        },
        animationSpec = tween(DesignKitTheme.duration.SHORT),
        label = "chipBorder"
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.onSecondary
        else colorScheme.onSurface,
        animationSpec = tween(DesignKitTheme.duration.SHORT),
        label = "chipText"
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor, shape)
            .border(ComponentDefaults.TextField.inputBorderWidth, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(vertical = DesignKitTheme.spacing.sm),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = DesignKitTheme.typography.labelLarge,
            color = textColor
        )
    }
}

@Composable
private fun BirthDateField(
    date: LocalDate?,
    isError: Boolean,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = DesignKitTheme.color
    val shape = RoundedCornerShape(DesignKitTheme.radius.md)
    var showDialog by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (isError) colorScheme.error else colorScheme.outline,
        animationSpec = tween(DesignKitTheme.duration.SHORT),
        label = "dateBorder"
    )

    val labelColor by animateColorAsState(
        targetValue = if (isError) colorScheme.error
        else colorScheme.onSurfaceVariant,
        animationSpec = tween(DesignKitTheme.duration.SHORT),
        label = "dateLabel"
    )

    val displayText = date?.format(
        DateTimeFormatter.ofPattern("dd.MM.yyyy")
    )

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colorScheme.surfaceVariant, shape)
                .border(
                    ComponentDefaults.TextField.inputBorderWidth,
                    borderColor,
                    shape
                )
                .clickable { showDialog = true }
                .padding(
                    horizontal = DesignKitTheme.spacing.sm,
                    vertical = DesignKitTheme.spacing.sm
                )
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(
                    DesignKitTheme.spacing.xxs
                )
            ) {
                Text(
                    text = stringResource(R.string.form_birth_date_label),
                    style = DesignKitTheme.typography.labelMedium,
                    color = labelColor
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayText
                            ?: stringResource(R.string.form_birth_date_placeholder),
                        style = DesignKitTheme.typography.bodyMedium,
                        color = if (displayText != null) colorScheme.onSurface
                        else colorScheme.onSurfaceVariant
                    )

                    Icon(
                        imageVector = Icons.Outlined.DateRange,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(DesignKitTheme.iconSize.sm)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = isError,
            enter = fadeIn(tween(ERROR_ANIM_DURATION)) +
                    expandVertically(tween(ERROR_ANIM_DURATION)),
            exit = fadeOut(tween(ERROR_ANIM_DURATION)) +
                    shrinkVertically(tween(ERROR_ANIM_DURATION))
        ) {
            Text(
                text = stringResource(R.string.form_birth_date_error),
                style = DesignKitTheme.typography.labelMedium,
                color = colorScheme.error,
                modifier = Modifier.padding(top = DesignKitTheme.spacing.sm)
            )
        }
    }

    if (showDialog) {
        val initialMillis = date?.let {
            it.atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }

        val defaultDisplayMillis = remember {
            LocalDate.of(
                LocalDate.now().year - DEFAULT_BIRTH_YEAR_OFFSET,
                1,
                1
            )
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }

        DesignKitDatePicker(
            confirmText = stringResource(R.string.form_button_next),
            dismissText = stringResource(R.string.form_button_back),
            initialDateMillis = initialMillis,
            initialDisplayedMonthMillis = defaultDisplayMillis,
            onDateSelected = { millis ->
                val selected = Instant.ofEpochMilli(millis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                onDateSelected(selected)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

@Composable
private fun BioTextField(
    value: String,
    isError: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val colorScheme = DesignKitTheme.color
    val shape = RoundedCornerShape(DesignKitTheme.radius.md)

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colorScheme.error
            isFocused -> colorScheme.secondary
            else -> colorScheme.outline
        },
        animationSpec = tween(DesignKitTheme.duration.SHORT),
        label = "bioBorder"
    )

    val labelColor by animateColorAsState(
        targetValue = when {
            isError -> colorScheme.error
            isFocused -> colorScheme.secondary
            else -> colorScheme.onSurfaceVariant
        },
        animationSpec = tween(DesignKitTheme.duration.SHORT),
        label = "bioLabel"
    )

    Column(modifier = modifier.bringIntoViewOnFocus()) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            minLines = 3,
            maxLines = 5,
            textStyle = DesignKitTheme.typography.bodyMedium.copy(
                color = colorScheme.onSurface
            ),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Default
            ),
            interactionSource = interactionSource,
            cursorBrush = SolidColor(colorScheme.secondary),
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .border(
                    ComponentDefaults.TextField.inputBorderWidth,
                    borderColor,
                    shape
                ),
            decorationBox = { innerTextField ->
                Column(
                    modifier = Modifier
                        .background(colorScheme.surfaceVariant)
                        .padding(
                            horizontal = DesignKitTheme.spacing.sm,
                            vertical = DesignKitTheme.spacing.sm
                        ),
                    verticalArrangement = Arrangement.spacedBy(
                        DesignKitTheme.spacing.xxs
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.form_bio_label),
                            style = DesignKitTheme.typography.labelMedium,
                            color = labelColor
                        )

                        Text(
                            text = "${value.length}/200",
                            style = DesignKitTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }

                    Box {
                        if (value.isEmpty()) {
                            Text(
                                text = stringResource(R.string.form_bio_placeholder),
                                style = DesignKitTheme.typography.bodyMedium,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                        innerTextField()
                    }
                }
            }
        )

        AnimatedVisibility(
            visible = isError,
            enter = fadeIn(tween(ERROR_ANIM_DURATION)) +
                    expandVertically(tween(ERROR_ANIM_DURATION)),
            exit = fadeOut(tween(ERROR_ANIM_DURATION)) +
                    shrinkVertically(tween(ERROR_ANIM_DURATION))
        ) {
            Text(
                text = stringResource(R.string.form_bio_error),
                style = DesignKitTheme.typography.labelMedium,
                color = colorScheme.error,
                modifier = Modifier.padding(top = DesignKitTheme.spacing.sm)
            )
        }
    }
}
