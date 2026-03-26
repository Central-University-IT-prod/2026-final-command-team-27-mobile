package com.prod.designkit.components.feedback

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.R
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.buttons.DesignKitOutlineButton
import com.prod.designkit.components.text.DesignKitText
import com.prod.designkit.tokens.ComponentDefaults
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private const val DATE_DIGITS_MAX_LENGTH = 8
private const val FIRST_SEPARATOR_POSITION = 2
private const val SECOND_SEPARATOR_POSITION = 4
private const val DATE_SEPARATOR = '.'
private const val GRID_ROW_COUNT = 6
private const val GRID_COLUMN_COUNT = 7
private const val MIN_YEAR = 1900
private const val MAX_YEAR = 2100

@Composable
fun DesignKitDatePicker(
    confirmText: String,
    dismissText: String,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    initialDateMillis: Long? = null,
    initialDisplayedMonthMillis: Long? = null
) {
    val today = remember {
        Calendar.getInstance()
    }

    val initialCalendar = remember(
        initialDateMillis,
        initialDisplayedMonthMillis
    ) {
        Calendar.getInstance().apply {
            when {
                initialDateMillis != null -> timeInMillis = initialDateMillis
                initialDisplayedMonthMillis != null ->
                    timeInMillis = initialDisplayedMonthMillis
            }
        }
    }

    var displayedMonth by remember {
        mutableStateOf(
            Calendar.getInstance().apply {
                set(Calendar.YEAR, initialCalendar.get(Calendar.YEAR))
                set(Calendar.MONTH, initialCalendar.get(Calendar.MONTH))
                set(Calendar.DAY_OF_MONTH, 1)
            }
        )
    }

    var selectedDay by remember {
        mutableIntStateOf(
            if (initialDateMillis != null) initialCalendar.get(Calendar.DAY_OF_MONTH) else -1
        )
    }

    var selectedMonth by remember {
        mutableIntStateOf(initialCalendar.get(Calendar.MONTH))
    }

    var selectedYear by remember {
        mutableIntStateOf(initialCalendar.get(Calendar.YEAR))
    }

    var slideDirection by remember {
        mutableIntStateOf(0)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = DesignKitTheme.spacing.md),
            shape = RoundedCornerShape(DesignKitTheme.radius.lg),
            color = DesignKitTheme.color.surface,
            shadowElevation = DesignKitTheme.elevation.high
        ) {
            Column(
                modifier = Modifier.padding(DesignKitTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
            ) {
                DatePickerHeader(
                    displayedMonth = displayedMonth,
                    onPreviousMonth = {
                        slideDirection = -1
                        displayedMonth = shiftMonth(displayedMonth, -1)
                    },
                    onNextMonth = {
                        slideDirection = 1
                        displayedMonth = shiftMonth(displayedMonth, 1)
                    }
                )

                WeekDayLabels()

                AnimatedDaysGrid(
                    displayedMonth = displayedMonth,
                    slideDirection = slideDirection,
                    selectedDay = selectedDay,
                    selectedMonth = selectedMonth,
                    selectedYear = selectedYear,
                    today = today,
                    onDayClick = { day ->
                        selectedDay = day
                        selectedMonth = displayedMonth.get(Calendar.MONTH)
                        selectedYear = displayedMonth.get(Calendar.YEAR)
                    }
                )

                DateInputField(
                    selectedDay = selectedDay,
                    selectedMonth = selectedMonth,
                    selectedYear = selectedYear,
                    onDateParsed = { day, month, year ->
                        selectedDay = day
                        selectedMonth = month
                        selectedYear = year
                        displayedMonth = Calendar.getInstance().apply {
                            set(Calendar.YEAR, year)
                            set(Calendar.MONTH, month)
                            set(Calendar.DAY_OF_MONTH, 1)
                        }
                    }
                )

                DatePickerActions(
                    confirmText = confirmText,
                    dismissText = dismissText,
                    confirmEnabled = selectedDay > 0,
                    onConfirm = {
                        onDateSelected(
                            buildDateMillis(
                                selectedYear,
                                selectedMonth,
                                selectedDay
                            )
                        )
                    },
                    onDismiss = onDismiss
                )
            }
        }
    }
}

@Composable
private fun DateInputField(
    selectedDay: Int,
    selectedMonth: Int,
    selectedYear: Int,
    onDateParsed: (day: Int, month: Int, year: Int) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val colorScheme = DesignKitTheme.color

    val initialDigits = buildInitialDigits(
        selectedDay,
        selectedMonth,
        selectedYear
    )

    var rawDigits by remember(selectedDay, selectedMonth, selectedYear) {
        mutableStateOf(initialDigits)
    }

    var isInputError by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (isInputError) colorScheme.error
        else colorScheme.outline,
        animationSpec = tween(
            durationMillis = DesignKitTheme.duration.SHORT
        ),
        label = "inputBorderColor"
    )

    BasicTextField(
        value = rawDigits,
        onValueChange = { newValue ->
            val digits = newValue.filter { it.isDigit() }
            if (digits.length <= DATE_DIGITS_MAX_LENGTH) {
                rawDigits = digits
                isInputError = false
                tryParseFullDate(digits, onDateParsed)
            }
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = DesignKitTheme.typography.bodyLarge.copy(
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center
        ),
        cursorBrush = SolidColor(colorScheme.secondary),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                val parsed = parseRawDateDigits(rawDigits)
                if (parsed != null) {
                    onDateParsed(
                        parsed.first,
                        parsed.second,
                        parsed.third
                    )
                    isInputError = false
                    focusManager.clearFocus()
                } else {
                    isInputError = true
                }
            }
        ),
        visualTransformation = remember {
            DateMaskVisualTransformation()
        },
        decorationBox = { innerTextField ->
            DateInputDecoration(
                isEmpty = rawDigits.isEmpty(),
                borderColor = borderColor,
                innerTextField = innerTextField
            )
        }
    )
}

@Composable
private fun DateInputDecoration(
    isEmpty: Boolean,
    borderColor: Color,
    innerTextField: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(DesignKitTheme.radius.md)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                color = DesignKitTheme.color.surfaceVariant,
                shape = shape
            )
            .border(
                width = ComponentDefaults.DatePicker.inputBorderWidth,
                color = borderColor,
                shape = shape
            )
            .padding(
                horizontal = DesignKitTheme.spacing.md,
                vertical = DesignKitTheme.spacing.sm
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isEmpty) {
            DesignKitText(
                text = stringResource(R.string.date_picker_placeholder),
                style = DesignKitTheme.typography.bodyLarge,
                color = DesignKitTheme.color.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        innerTextField()
    }
}

@Composable
private fun DatePickerHeader(
    displayedMonth: Calendar,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val monthFormat = remember {
        SimpleDateFormat("LLLL yyyy", Locale.forLanguageTag("ru"))
    }

    val title = remember(displayedMonth) {
        monthFormat.format(displayedMonth.time)
            .replaceFirstChar {
                it.uppercaseChar()
            }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousMonth) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.date_picker_previous_month),
                tint = DesignKitTheme.color.onSurface
            )
        }

        DesignKitText(
            text = title,
            style = DesignKitTheme.typography.titleMedium,
            color = DesignKitTheme.color.onSurface
        )

        IconButton(onClick = onNextMonth) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.date_picker_next_month),
                tint = DesignKitTheme.color.onSurface
            )
        }
    }
}

@Composable
private fun WeekDayLabels() {
    val days = remember {
        listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        days.forEach { day ->
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                DesignKitText(
                    text = day,
                    style = DesignKitTheme.typography.labelMedium,
                    color = DesignKitTheme.color.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AnimatedDaysGrid(
    displayedMonth: Calendar,
    slideDirection: Int,
    selectedDay: Int,
    selectedMonth: Int,
    selectedYear: Int,
    today: Calendar,
    onDayClick: (Int) -> Unit
) {
    val animDuration = DesignKitTheme.duration.SHORT

    AnimatedContent(
        targetState = displayedMonth,
        transitionSpec = {
            val direction = if (slideDirection >= 0) 1 else -1

            slideInHorizontally(
                animationSpec = tween(animDuration),
                initialOffsetX = { it * direction }
            ) togetherWith slideOutHorizontally(
                animationSpec = tween(animDuration),
                targetOffsetX = { -it * direction }
            ) using SizeTransform(clip = false)
        },
        label = "monthTransition"
    ) { targetMonth ->
        DaysGrid(
            displayedMonth = targetMonth,
            selectedDay = selectedDay,
            selectedMonth = selectedMonth,
            selectedYear = selectedYear,
            today = today,
            onDayClick = onDayClick
        )
    }
}

@Composable
private fun DaysGrid(
    displayedMonth: Calendar,
    selectedDay: Int,
    selectedMonth: Int,
    selectedYear: Int,
    today: Calendar,
    onDayClick: (Int) -> Unit
) {
    val daysInMonth = displayedMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    val currentMonth = displayedMonth.get(Calendar.MONTH)
    val currentYear = displayedMonth.get(Calendar.YEAR)

    val firstDayOfWeek = remember(displayedMonth) {
        val cal = displayedMonth.clone() as Calendar
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        if (dow == Calendar.SUNDAY) 6 else dow - 2
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(
            ComponentDefaults.DatePicker.gridSpacing
        )
    ) {
        for (row in 0 until GRID_ROW_COUNT) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (col in 0 until GRID_COLUMN_COUNT) {
                    val day = row * GRID_COLUMN_COUNT + col - firstDayOfWeek + 1

                    if (day in 1..daysInMonth) {
                        DayCell(
                            day = day,
                            isSelected = day == selectedDay
                                    && currentMonth == selectedMonth
                                    && currentYear == selectedYear,
                            isToday = day == today.get(Calendar.DAY_OF_MONTH)
                                    && currentMonth == today.get(Calendar.MONTH)
                                    && currentYear == today.get(Calendar.YEAR),
                            onClick = { onDayClick(day) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: Int,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = DesignKitTheme.color

    val backgroundColor = when {
        isSelected -> colorScheme.secondary
        isToday -> colorScheme.surfaceVariant
        else -> Color.Transparent
    }

    val textColor = when {
        isSelected -> colorScheme.onSecondary
        else -> colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(ComponentDefaults.DatePicker.dayCellPadding)
            .clip(CircleShape)
            .background(backgroundColor, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        DesignKitText(
            text = day.toString(),
            style = DesignKitTheme.typography.bodyMedium,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DatePickerActions(
    confirmText: String,
    dismissText: String,
    confirmEnabled: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colorScheme = DesignKitTheme.color

    val animatedContainerColor by animateColorAsState(
        targetValue = if (confirmEnabled) colorScheme.secondary else colorScheme.surfaceVariant,
        animationSpec = tween(durationMillis = DesignKitTheme.duration.SHORT)
    )

    val animatedContentColor by animateColorAsState(
        targetValue = if (confirmEnabled) colorScheme.onSecondary else colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = DesignKitTheme.duration.SHORT)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = DesignKitTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
    ) {
        DesignKitOutlineButton(
            text = dismissText,
            onClick = onDismiss,
            modifier = Modifier.weight(1f)
        )

        DesignKitButton(
            text = confirmText,
            onClick = {
                if (confirmEnabled) {
                    onConfirm()
                }
            },
            modifier = Modifier.weight(1f),
            containerColor = animatedContainerColor,
            contentColor = animatedContentColor
        )
    }
}

private fun buildInitialDigits(
    selectedDay: Int,
    selectedMonth: Int,
    selectedYear: Int
): String {
    if (selectedDay <= 0) return ""
    return "%02d%02d%d".format(
        selectedDay,
        selectedMonth + 1,
        selectedYear
    )
}

private fun tryParseFullDate(
    digits: String,
    onDateParsed: (day: Int, month: Int, year: Int) -> Unit
) {
    if (digits.length != DATE_DIGITS_MAX_LENGTH) return
    val parsed = parseRawDateDigits(digits) ?: return
    onDateParsed(parsed.first, parsed.second, parsed.third)
}

private fun parseRawDateDigits(
    digits: String
): Triple<Int, Int, Int>? {
    if (digits.length != DATE_DIGITS_MAX_LENGTH) return null

    val day = digits.substring(0, 2).toIntOrNull() ?: return null
    val month = digits.substring(2, 4).toIntOrNull() ?: return null
    val year = digits.substring(4, 8).toIntOrNull() ?: return null

    if (month !in 1..12) return null
    if (year !in MIN_YEAR..MAX_YEAR) return null

    val maxDay = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
    }.getActualMaximum(Calendar.DAY_OF_MONTH)

    if (day !in 1..maxDay) return null

    return Triple(day, month - 1, year)
}

private class DateMaskVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val formatted = buildMaskedDate(digits)
        return TransformedText(
            AnnotatedString(formatted),
            DateOffsetMapping(digits.length)
        )
    }

    private fun buildMaskedDate(digits: String): String {
        return buildString {
            digits.forEachIndexed { index, char ->
                if (index == FIRST_SEPARATOR_POSITION ||
                    index == SECOND_SEPARATOR_POSITION
                ) {
                    append(DATE_SEPARATOR)
                }
                append(char)
            }
        }
    }
}

private class DateOffsetMapping(
    private val digitCount: Int
) : OffsetMapping {

    override fun originalToTransformed(offset: Int): Int {
        return offset + separatorsBeforeOriginal(offset)
    }

    override fun transformedToOriginal(offset: Int): Int {
        return offset - separatorsBeforeTransformed(offset)
    }

    private fun separatorsBeforeOriginal(offset: Int): Int {
        var count = 0
        if (digitCount > FIRST_SEPARATOR_POSITION &&
            offset >= FIRST_SEPARATOR_POSITION
        ) count++
        if (digitCount > SECOND_SEPARATOR_POSITION &&
            offset >= SECOND_SEPARATOR_POSITION
        ) count++
        return count
    }

    private fun separatorsBeforeTransformed(offset: Int): Int {
        var count = 0
        if (digitCount > FIRST_SEPARATOR_POSITION &&
            offset > FIRST_SEPARATOR_POSITION
        ) count++
        if (digitCount > SECOND_SEPARATOR_POSITION &&
            offset > SECOND_SEPARATOR_POSITION + 1
        ) count++
        return count
    }
}

private fun buildDateMillis(year: Int, month: Int, day: Int): Long {
    return Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, day)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun shiftMonth(calendar: Calendar, offset: Int): Calendar {
    return (calendar.clone() as Calendar).apply {
        add(Calendar.MONTH, offset)
    }
}
