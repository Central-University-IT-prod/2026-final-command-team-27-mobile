package com.prod.chat.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.prod.chat.R
import com.prod.designkit.DesignKitTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetupDateTimePicker(
    onConfirm: (epochMillis: Long, hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showTimePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    val timePickerState = rememberTimePickerState(
        initialHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY),
        initialMinute = 0,
        is24Hour = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DesignKitTheme.color.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DesignKitTheme.spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.meetup_date_label),
                style = DesignKitTheme.typography.titleSmall,
                color = DesignKitTheme.color.onSurface
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.sm))

            if (!showTimePicker) {
                DatePicker(
                    state = datePickerState,
                    modifier = Modifier.fillMaxWidth(),
                    showModeToggle = false
                )

                Spacer(Modifier.height(DesignKitTheme.spacing.sm))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.meetup_decline))
                    }

                    Button(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.weight(1f),
                        enabled = datePickerState.selectedDateMillis != null
                    ) {
                        Text("Далее")
                    }
                }
            } else {
                TimePicker(
                    state = timePickerState
                )

                Spacer(Modifier.height(DesignKitTheme.spacing.sm))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
                ) {
                    OutlinedButton(
                        onClick = { showTimePicker = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Назад")
                    }

                    Button(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                onConfirm(millis, timePickerState.hour, timePickerState.minute)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.meetup_location_confirm))
                    }
                }
            }

            Spacer(Modifier.height(DesignKitTheme.spacing.md))
        }
    }
}
