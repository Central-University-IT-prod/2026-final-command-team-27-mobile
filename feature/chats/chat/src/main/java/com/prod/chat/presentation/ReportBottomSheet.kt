package com.prod.chat.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.prod.chat.R
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.layouts.DesignKitBottomSheet
import com.prod.domain.safety.model.ComplaintReason

private val RADIO_SIZE = 22.dp
private val RADIO_INNER_SIZE = 12.dp
private val DETAILS_MIN_HEIGHT = 100.dp

@Composable
internal fun ReportBottomSheet(
    state: ReportState,
    onReasonSelected: (ComplaintReason) -> Unit,
    onDetailsChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    DesignKitBottomSheet(
        visible = state.isVisible,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.chat_report_title)
    ) {
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
        ) {
            ReportReasonList(
                selectedReason = state.selectedReason,
                onReasonSelected = onReasonSelected
            )

            AnimatedVisibility(
                visible = state.selectedReason == ComplaintReason.OTHER,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                DetailsInput(
                    details = state.details,
                    onDetailsChanged = onDetailsChanged
                )
            }
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.md))

        DesignKitButton(
            text = if (state.isSubmitting) "…"
            else stringResource(R.string.chat_report_submit),
            onClick = onSubmit,
            enabled = isSubmitEnabled(state),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DesignKitTheme.spacing.md)
                .imePadding()
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.sm))
    }
}

@Composable
private fun ReportReasonList(
    selectedReason: ComplaintReason?,
    onReasonSelected: (ComplaintReason) -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = DesignKitTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xxs)
    ) {
        ComplaintReason.entries.forEach { reason ->
            ReportReasonItem(
                label = reasonLabel(reason),
                isSelected = reason == selectedReason,
                onClick = { onReasonSelected(reason) }
            )
        }
    }
}

@Composable
private fun ReportReasonItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val color = DesignKitTheme.color

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DesignKitTheme.radius.md))
            .clickable(onClick = onClick)
            .background(
                color = if (isSelected) {
                    color.primaryContainer.copy(alpha = 0.15f)
                } else {
                    color.surfaceVariant.copy(alpha = 0.5f)
                },
                shape = RoundedCornerShape(DesignKitTheme.radius.md)
            )
            .padding(
                horizontal = DesignKitTheme.spacing.md,
                vertical = DesignKitTheme.spacing.sm
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
    ) {
        RadioIndicator(isSelected = isSelected)

        Text(
            text = label,
            style = DesignKitTheme.typography.bodyMedium,
            color = color.onSurface
        )
    }
}

@Composable
private fun RadioIndicator(isSelected: Boolean) {
    val color = DesignKitTheme.color

    Box(
        modifier = Modifier
            .size(RADIO_SIZE)
            .border(
                width = 2.dp,
                color = if (isSelected) color.primary else color.outline,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(RADIO_INNER_SIZE)
                    .background(
                        color = color.primary,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = color.onPrimary,
                    modifier = Modifier.size(8.dp)
                )
            }
        }
    }
}

@Composable
private fun DetailsInput(
    details: String,
    onDetailsChanged: (String) -> Unit
) {
    val color = DesignKitTheme.color

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = DesignKitTheme.spacing.md,
                vertical = DesignKitTheme.spacing.sm
            )
    ) {
        Text(
            text = stringResource(R.string.chat_report_details_label),
            style = DesignKitTheme.typography.labelMedium,
            color = color.onSurfaceVariant
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.xs))

        BasicTextField(
            value = details,
            onValueChange = onDetailsChanged,
            textStyle = DesignKitTheme.typography.bodyMedium.copy(
                color = color.onSurface
            ),
            cursorBrush = SolidColor(color.primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(DETAILS_MIN_HEIGHT)
                .background(
                    color = color.surfaceVariant,
                    shape = RoundedCornerShape(DesignKitTheme.radius.md)
                )
                .border(
                    width = 1.dp,
                    color = color.outline,
                    shape = RoundedCornerShape(DesignKitTheme.radius.md)
                )
                .padding(DesignKitTheme.spacing.sm),
            decorationBox = { innerTextField ->
                Box {
                    if (details.isEmpty()) {
                        Text(
                            text = stringResource(R.string.chat_report_details_placeholder),
                            style = DesignKitTheme.typography.bodyMedium,
                            color = color.onSurfaceVariant
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

@Composable
private fun reasonLabel(reason: ComplaintReason): String = when (reason) {
    ComplaintReason.FAKE_PROFILE -> stringResource(R.string.chat_report_reason_fake)
    ComplaintReason.INAPPROPRIATE_PHOTO -> stringResource(R.string.chat_report_reason_photo)
    ComplaintReason.HARASSMENT -> stringResource(R.string.chat_report_reason_harassment)
    ComplaintReason.SPAM -> stringResource(R.string.chat_report_reason_spam)
    ComplaintReason.OTHER -> stringResource(R.string.chat_report_reason_other)
}

private fun isSubmitEnabled(state: ReportState): Boolean {
    if (state.isSubmitting) return false
    val reason = state.selectedReason ?: return false
    if (reason == ComplaintReason.OTHER && state.details.isBlank()) return false
    return true
}
