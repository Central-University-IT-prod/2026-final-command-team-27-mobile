@file:OptIn(ExperimentalUuidApi::class)

package com.prod.chat.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prod.chat.R
import com.prod.designkit.DesignKitTheme
import com.prod.domain.meetups.model.Meetup
import com.prod.domain.meetups.model.MeetupStatus
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Composable
fun MeetupBubble(
    meetup: Meetup,
    currentUserId: Uuid?,
    partnerName: String,
    isLoading: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onCancel: () -> Unit,
    onPickDateTime: () -> Unit,
    onPickLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(DesignKitTheme.radius.lg),
        color = DesignKitTheme.color.surface,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(DesignKitTheme.spacing.md)
        ) {
            when (meetup.status) {
                MeetupStatus.PENDING -> PendingContent(
                    meetup = meetup,
                    currentUserId = currentUserId,
                    partnerName = partnerName,
                    isLoading = isLoading,
                    onAccept = onAccept,
                    onDecline = onDecline,
                    onCancel = onCancel,
                    onPickLocation = onPickLocation
                )

                MeetupStatus.ACCEPTED -> AcceptedContent(
                    meetup = meetup,
                    onPickDateTime = onPickDateTime,
                    onPickLocation = onPickLocation,
                    onCancel = onCancel,
                    isLoading = isLoading
                )

                MeetupStatus.DECLINED -> StatusLabel(stringResource(R.string.meetup_declined))

                MeetupStatus.CANCELLED -> StatusLabel(stringResource(R.string.meetup_cancelled))
            }
        }
    }
}

@Composable
private fun PendingContent(
    meetup: Meetup,
    currentUserId: Uuid?,
    partnerName: String,
    isLoading: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onCancel: () -> Unit,
    onPickLocation: () -> Unit
) {
    val isCreator = meetup.creatorId == currentUserId

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.People,
            contentDescription = null,
            tint = DesignKitTheme.color.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(DesignKitTheme.spacing.sm))
        Text(
            text = if (isCreator) {
                stringResource(R.string.meetup_request_sent)
            } else {
                stringResource(R.string.meetup_request_received, partnerName)
            },
            style = DesignKitTheme.typography.bodyMedium,
            color = DesignKitTheme.color.onSurface,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(DesignKitTheme.spacing.sm))

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = DesignKitTheme.color.primary,
                strokeWidth = 2.dp
            )
        }
    } else if (isCreator) {
        Text(
            text = stringResource(R.string.meetup_waiting),
            style = DesignKitTheme.typography.bodySmall,
            color = DesignKitTheme.color.onSurfaceVariant
        )
        Spacer(Modifier.height(DesignKitTheme.spacing.xs))
        LocationRow(meetup = meetup, onClick = onPickLocation)
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
        ) {
            OutlinedButton(
                onClick = onDecline,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.meetup_decline))
            }

            Button(
                onClick = onAccept,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.meetup_accept))
            }
        }
    }
}

@Composable
private fun AcceptedContent(
    meetup: Meetup,
    onPickDateTime: () -> Unit,
    onPickLocation: () -> Unit,
    onCancel: () -> Unit,
    isLoading: Boolean
) {
    val hasDateTime = meetup.dateTime != null
    val hasLocation = meetup.placeName != null
    val isComplete = hasDateTime && hasLocation

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isComplete) Icons.Filled.CheckCircle else Icons.Filled.People,
            contentDescription = null,
            tint = DesignKitTheme.color.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(DesignKitTheme.spacing.sm))
        Text(
            text = if (isComplete) {
                stringResource(R.string.meetup_ready)
            } else {
                stringResource(R.string.meetup_accepted)
            },
            style = DesignKitTheme.typography.titleSmall,
            color = DesignKitTheme.color.primary,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onCancel,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.meetup_cancel),
                tint = DesignKitTheme.color.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }

    Spacer(Modifier.height(DesignKitTheme.spacing.sm))

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = DesignKitTheme.color.primary,
                strokeWidth = 2.dp
            )
        }
    } else {
        DateTimeRow(meetup = meetup, onClick = onPickDateTime)
        Spacer(Modifier.height(DesignKitTheme.spacing.xs))
        LocationRow(meetup = meetup, onClick = onPickLocation)
    }
}

@Composable
private fun DateTimeRow(
    meetup: Meetup,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(DesignKitTheme.radius.md),
        color = DesignKitTheme.color.surfaceVariant,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(DesignKitTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.CalendarMonth,
                contentDescription = null,
                tint = DesignKitTheme.color.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(DesignKitTheme.spacing.sm))
            val dateTime = meetup.dateTime
            if (dateTime != null) {
                Text(
                    text = formatMeetupDateTime(dateTime),
                    style = DesignKitTheme.typography.bodyMedium,
                    color = DesignKitTheme.color.onSurface
                )
            } else {
                Text(
                    text = stringResource(R.string.meetup_pick_datetime),
                    style = DesignKitTheme.typography.bodyMedium,
                    color = DesignKitTheme.color.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LocationRow(
    meetup: Meetup,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(DesignKitTheme.radius.md),
        color = DesignKitTheme.color.surfaceVariant,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(DesignKitTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = DesignKitTheme.color.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(DesignKitTheme.spacing.sm))
            val placeName = meetup.placeName
            if (placeName != null) {
                Text(
                    text = placeName,
                    style = DesignKitTheme.typography.bodyMedium,
                    color = DesignKitTheme.color.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = stringResource(R.string.meetup_pick_location),
                    style = DesignKitTheme.typography.bodyMedium,
                    color = DesignKitTheme.color.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StatusLabel(text: String) {
    Text(
        text = text,
        style = DesignKitTheme.typography.bodyMedium,
        color = DesignKitTheme.color.onSurfaceVariant
    )
}

private fun formatMeetupDateTime(instant: kotlin.time.Instant): String {
    val calendar = java.util.Calendar.getInstance().apply {
        timeInMillis = instant.toEpochMilliseconds()
    }
    val day = calendar.get(java.util.Calendar.DAY_OF_MONTH)
    val month = calendar.get(java.util.Calendar.MONTH) + 1
    val year = calendar.get(java.util.Calendar.YEAR)
    val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
    val minute = calendar.get(java.util.Calendar.MINUTE)
    return String.format(
        java.util.Locale.getDefault(),
        "%02d.%02d.%d, %02d:%02d",
        day, month, year, hour, minute
    )
}
