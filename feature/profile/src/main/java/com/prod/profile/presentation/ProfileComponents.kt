package com.prod.profile.presentation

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
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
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
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.image.DesignKitAvatar
import com.prod.designkit.components.feedback.DesignKitDatePicker
import com.prod.designkit.layouts.DesignKitDivider
import com.prod.designkit.tokens.ComponentDefaults
import com.prod.profile.R
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn

private val AVATAR_SIZE = 120.dp
private val AVATAR_BORDER_WIDTH = 3.dp
private val CAMERA_ICON_SIZE = 32.dp
private val CAMERA_BADGE_OFFSET = 4.dp
private val BIO_MIN_HEIGHT = 64.dp
private const val DEFAULT_BIRTH_YEAR_OFFSET = 25

@Composable
internal fun ProfileBirthDateField(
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

    val displayText = date?.let {
        "${it.day.toString().padStart(2, '0')}." +
            "${it.month.number.toString().padStart(2, '0')}." +
            "${it.year}"
    }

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
                .focusable()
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
                    text = stringResource(R.string.profile_birth_date_label),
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
                            ?: stringResource(R.string.profile_birth_date_placeholder),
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
            enter = expandVertically(tween(200)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(200))
        ) {
            Text(
                text = stringResource(R.string.profile_birth_date_error),
                style = DesignKitTheme.typography.labelMedium,
                color = colorScheme.error,
                modifier = Modifier.padding(top = DesignKitTheme.spacing.sm)
            )
        }
    }

    if (showDialog) {
        val initialMillis = date?.atStartOfDayIn(TimeZone.currentSystemDefault())
            ?.toEpochMilliseconds()

        val defaultDisplayMillis = remember {
            val defaultDate = LocalDate(
                Clock.System.todayIn(TimeZone.currentSystemDefault()).year
                    - DEFAULT_BIRTH_YEAR_OFFSET,
                1,
                1
            )
            defaultDate.atStartOfDayIn(TimeZone.currentSystemDefault())
                .toEpochMilliseconds()
        }

        DesignKitDatePicker(
            confirmText = stringResource(R.string.profile_date_confirm),
            dismissText = stringResource(R.string.profile_cancel),
            initialDateMillis = initialMillis,
            initialDisplayedMonthMillis = defaultDisplayMillis,
            onDateSelected = { millis ->
                val instant = Instant.fromEpochMilliseconds(millis)
                val selected = instant
                    .toLocalDateTime(TimeZone.currentSystemDefault())
                    .date
                onDateSelected(selected)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

@Composable
internal fun ProfileAvatar(
    photoUrl: String?,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(AVATAR_SIZE)
            .clip(CircleShape)
            .border(
                width = AVATAR_BORDER_WIDTH,
                color = DesignKitTheme.color.secondary.copy(alpha = 0.3f),
                shape = CircleShape
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        DesignKitAvatar(
            photoUrl = photoUrl,
            modifier = Modifier.size(AVATAR_SIZE)
        )
    }
}

@Composable
internal fun EditableAvatar(
    photoUri: String?,
    onChangePhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(onClick = onChangePhoto),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.BottomEnd
        ) {
            ProfileAvatar(photoUrl = photoUri)

            Box(
                modifier = Modifier
                    .offset(
                        x = -CAMERA_BADGE_OFFSET,
                        y = -CAMERA_BADGE_OFFSET
                    )
                    .size(CAMERA_ICON_SIZE)
                    .clip(CircleShape)
                    .background(DesignKitTheme.color.secondary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Create,
                    contentDescription = stringResource(
                        R.string.profile_change_photo
                    ),
                    tint = DesignKitTheme.color.onSecondary,
                    modifier = Modifier.size(DesignKitTheme.iconSize.xs)
                )
            }
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.xs))

        Text(
            text = stringResource(R.string.profile_change_photo),
            style = DesignKitTheme.typography.labelMedium,
            color = DesignKitTheme.color.secondary
        )
    }
}

@Composable
internal fun ProfileSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title.uppercase(),
        style = DesignKitTheme.typography.labelSmall,
        color = DesignKitTheme.color.onSurfaceVariant,
        letterSpacing = DesignKitTheme.typography.labelSmall
            .letterSpacing * 1.5f,
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = DesignKitTheme.spacing.xs)
    )
}

@Composable
internal fun ProfileInfoCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = DesignKitTheme.color.surface,
                shape = RoundedCornerShape(DesignKitTheme.radius.lg)
            )
            .padding(
                horizontal = DesignKitTheme.spacing.md,
                vertical = DesignKitTheme.spacing.sm
            )
    ) {
        content()
    }
}

@Composable
internal fun ProfileInfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = DesignKitTheme.spacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = DesignKitTheme.typography.bodyMedium,
                color = DesignKitTheme.color.onSurfaceVariant
            )
            Text(
                text = value,
                style = DesignKitTheme.typography.bodyMedium,
                color = DesignKitTheme.color.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (showDivider) {
            DesignKitDivider(
                color = DesignKitTheme.color.outlineVariant.copy(
                    alpha = ComponentDefaults.Divider.alpha
                )
            )
        }
    }
}

@Composable
internal fun ProfileNameField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) {
            DesignKitTheme.color.secondary
        } else {
            DesignKitTheme.color.outline
        },
        animationSpec = tween(
            durationMillis = DesignKitTheme.duration.SHORT
        ),
        label = "nameBorder"
    )

    val labelColor by animateColorAsState(
        targetValue = if (isFocused) {
            DesignKitTheme.color.secondary
        } else {
            DesignKitTheme.color.onSurfaceVariant
        },
        animationSpec = tween(
            durationMillis = DesignKitTheme.duration.SHORT
        ),
        label = "nameLabel"
    )

    val shape = RoundedCornerShape(DesignKitTheme.radius.md)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = DesignKitTheme.color.surfaceVariant,
                shape = shape
            )
            .border(
                width = ComponentDefaults.TextField.inputBorderWidth,
                color = borderColor,
                shape = shape
            )
            .padding(
                horizontal = DesignKitTheme.spacing.sm,
                vertical = DesignKitTheme.spacing.sm
            ),
        verticalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.xxs
        )
    ) {
        Text(
            text = label,
            style = DesignKitTheme.typography.labelMedium,
            color = labelColor
        )

        BasicTextField(
            value = value,
            onValueChange = { newValue ->
                onValueChange(newValue.filterNot { it.isWhitespace() })
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            textStyle = DesignKitTheme.typography.bodyMedium.copy(
                color = DesignKitTheme.color.onSurface
            ),
            cursorBrush = SolidColor(DesignKitTheme.color.secondary),
            interactionSource = interactionSource,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = DesignKitTheme.typography.bodyMedium,
                            color = DesignKitTheme.color.onSurfaceVariant
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

@Composable
internal fun ProfileBioField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) {
            DesignKitTheme.color.secondary
        } else {
            DesignKitTheme.color.outline
        },
        animationSpec = tween(
            durationMillis = DesignKitTheme.duration.SHORT
        ),
        label = "bioBorder"
    )

    val labelColor by animateColorAsState(
        targetValue = if (isFocused) {
            DesignKitTheme.color.secondary
        } else {
            DesignKitTheme.color.onSurfaceVariant
        },
        animationSpec = tween(
            durationMillis = DesignKitTheme.duration.SHORT
        ),
        label = "bioLabel"
    )

    val shape = RoundedCornerShape(DesignKitTheme.radius.md)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = DesignKitTheme.color.surfaceVariant,
                shape = shape
            )
            .border(
                width = ComponentDefaults.TextField.inputBorderWidth,
                color = borderColor,
                shape = shape
            )
            .padding(DesignKitTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.xxs
        )
    ) {
        Text(
            text = label,
            style = DesignKitTheme.typography.labelMedium,
            color = labelColor
        )

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = BIO_MIN_HEIGHT),
            textStyle = DesignKitTheme.typography.bodyMedium.copy(
                color = DesignKitTheme.color.onSurface,
                lineBreak = LineBreak.Paragraph
            ),
            cursorBrush = SolidColor(DesignKitTheme.color.secondary),
            interactionSource = interactionSource,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = DesignKitTheme.typography.bodyMedium,
                            color = DesignKitTheme.color.onSurfaceVariant
                        )
                    }

                    innerTextField()
                }
            }
        )
    }
}
