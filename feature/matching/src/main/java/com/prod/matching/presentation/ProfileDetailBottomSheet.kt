@file:OptIn(ExperimentalLayoutApi::class)

package com.prod.matching.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.image.DesignKitAvatar
import com.prod.designkit.components.chips.DesignKitChip
import com.prod.designkit.components.layouts.DesignKitBottomSheet
import com.prod.matching.R

private val SHEET_AVATAR_SIZE = 100.dp
private val SHEET_ACTION_SIZE = 56.dp

@Composable
internal fun ProfileDetailBottomSheet(
    state: ProfileDetailState,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onReport: () -> Unit,
    onDismiss: () -> Unit
) {
    DesignKitBottomSheet(
        visible = state.isVisible,
        onDismissRequest = onDismiss
    ) {
        val candidate = state.candidate ?: return@DesignKitBottomSheet

        SheetContent(
            candidate = candidate,
            onLike = onLike,
            onDislike = onDislike,
            onReport = onReport
        )
    }
}

@Composable
private fun SheetContent(
    candidate: MatchCandidate,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = candidate.profile

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DesignKitTheme.spacing.screenHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SheetAvatar(
            photoUrl = profile.photoUrl,
            name = profile.name
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.md))

        Text(
            text = "${profile.name}, ${profile.age}",
            style = DesignKitTheme.typography.headlineSmall,
            color = DesignKitTheme.color.onSurface,
            textAlign = TextAlign.Center
        )

        if (!profile.bio.isNullOrBlank()) {
            Spacer(Modifier.height(DesignKitTheme.spacing.md))

            Text(
                text = stringResource(R.string.profile_detail_bio_title),
                style = DesignKitTheme.typography.titleSmall,
                color = DesignKitTheme.color.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = DesignKitTheme.spacing.xxs)
            )

            Text(
                text = profile.bio!!,
                style = DesignKitTheme.typography.bodyLarge,
                color = DesignKitTheme.color.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (profile.tags.isNotEmpty()) {
            val sharedTagKeys = candidate.sharedTags.map { it.tag }.toSet()

            Spacer(Modifier.height(DesignKitTheme.spacing.md))

            Text(
                text = stringResource(R.string.profile_detail_tags_title),
                style = DesignKitTheme.typography.titleSmall,
                color = DesignKitTheme.color.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = DesignKitTheme.spacing.xs)
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    DesignKitTheme.spacing.sm,
                    Alignment.CenterHorizontally
                ),
                verticalArrangement = Arrangement.spacedBy(
                    DesignKitTheme.spacing.xs
                )
            ) {
                profile.tags.forEach { tag ->
                    val chipText = if (tag.emoji.isNotBlank()) {
                        "${tag.emoji} ${tag.label}"
                    } else {
                        tag.label
                    }
                    DesignKitChip(
                        text = chipText,
                        selected = tag.tag in sharedTagKeys,
                        onClick = {},
                        animateShape = false
                    )
                }
            }
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.xl))

        SheetActions(
            onLike = onLike,
            onDislike = onDislike,
            onReport = onReport
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.md))
    }
}

@Composable
private fun SheetAvatar(
    photoUrl: String,
    name: String,
    modifier: Modifier = Modifier
) {
    DesignKitAvatar(
        photoUrl = photoUrl,
        name = name,
        modifier = modifier.size(SHEET_AVATAR_SIZE)
    )
}

@Composable
private fun SheetActions(
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SheetActionButton(
            icon = Icons.Outlined.Flag,
            label = stringResource(R.string.profile_detail_report),
            containerColor = DesignKitTheme.color.surfaceVariant,
            contentColor = DesignKitTheme.color.onSurfaceVariant,
            onClick = onReport
        )

        SheetActionButton(
            icon = Icons.Outlined.Close,
            label = stringResource(R.string.profile_detail_dislike),
            containerColor = DesignKitTheme.color.error
                .copy(alpha = 0.12f),
            contentColor = DesignKitTheme.color.error,
            onClick = onDislike
        )

        SheetActionButton(
            icon = Icons.Outlined.Check,
            label = stringResource(R.string.profile_detail_like),
            containerColor = DesignKitTheme.color.tertiary
                .copy(alpha = 0.15f),
            contentColor = DesignKitTheme.color.tertiary,
            onClick = onLike
        )
    }
}

@Composable
private fun SheetActionButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.xs
        )
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(SHEET_ACTION_SIZE),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = containerColor,
                contentColor = contentColor
            )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(DesignKitTheme.iconSize.md)
            )
        }

        Text(
            text = label,
            style = DesignKitTheme.typography.labelSmall,
            color = DesignKitTheme.color.onSurfaceVariant
        )
    }
}
