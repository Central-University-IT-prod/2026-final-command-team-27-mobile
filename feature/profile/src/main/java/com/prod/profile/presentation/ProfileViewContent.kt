package com.prod.profile.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Create
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.buttons.DesignKitIconButton
import com.prod.designkit.components.chips.DesignKitChip
import com.prod.domain.matches.model.Target
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.LifestyleTag
import com.prod.profile.R

@Composable
internal fun ProfileViewContent(
    profile: ProfileData,
    onEditClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onOpenDebugPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DesignKitTheme.spacing.screenHorizontal),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(DesignKitTheme.spacing.md))

        EditButtonRow(onEditClick = onEditClick)

        Spacer(Modifier.height(DesignKitTheme.spacing.md))

        AvatarSection(
            profile = profile,
            onOpenDebugPanel = onOpenDebugPanel
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.lg))

        AgeSection(age = profile.age)

        Spacer(Modifier.height(DesignKitTheme.spacing.lg))

        AboutSection(bio = profile.bio)

        if (profile.tags.isNotEmpty()) {
            Spacer(Modifier.height(DesignKitTheme.spacing.lg))

            TagsSection(tags = profile.tags)
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.lg))

        InfoSection(profile = profile)

        Spacer(Modifier.height(DesignKitTheme.spacing.lg))

        LogoutButton(onClick = onLogoutClick)

        Spacer(Modifier.height(DesignKitTheme.spacing.md))
    }
}

@Composable
private fun EditButtonRow(
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
    ) {
        DesignKitIconButton(
            onClick = onEditClick,
            icon = Icons.Filled.Create,
            contentDescription = stringResource(R.string.profile_edit),
            containerColor = DesignKitTheme.color.surfaceVariant,
            contentColor = DesignKitTheme.color.onSurface
        )
    }
}

@Composable
private fun AvatarSection(
    profile: ProfileData,
    onOpenDebugPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var debugTapCount by remember { mutableIntStateOf(0) }
    var lastTapMillis by remember { mutableLongStateOf(0L) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.sm
        )
    ) {
        ProfileAvatar(
            photoUrl = profile.photoUrl,
            onClick = {
                val now = System.currentTimeMillis()
                debugTapCount = if (now - lastTapMillis > DEBUG_TAP_WINDOW_MS) {
                    1
                } else {
                    debugTapCount + 1
                }
                lastTapMillis = now

                if (debugTapCount >= DEBUG_TAP_THRESHOLD) {
                    debugTapCount = 0
                    onOpenDebugPanel()
                }
            }
        )

        Text(
            text = profile.name,
            style = DesignKitTheme.typography.headlineMedium,
            color = DesignKitTheme.color.onBackground,
            textAlign = TextAlign.Center
        )
    }
}

private const val DEBUG_TAP_THRESHOLD = 4
private const val DEBUG_TAP_WINDOW_MS = 1_500L

@Composable
private fun AgeSection(
    age: Int?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.xs
        )
    ) {
        ProfileSectionHeader(
            title = stringResource(R.string.profile_age_label)
        )

        ProfileInfoCard {
            Text(
                text = age?.let {
                    stringResource(R.string.profile_years, it)
                } ?: stringResource(R.string.profile_not_specified),
                style = DesignKitTheme.typography.bodyLarge,
                color = if (age != null) {
                    DesignKitTheme.color.onSurface
                } else {
                    DesignKitTheme.color.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun AboutSection(
    bio: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.xs
        )
    ) {
        ProfileSectionHeader(
            title = stringResource(R.string.profile_section_about)
        )

        ProfileInfoCard {
            Text(
                text = bio
                    ?: stringResource(R.string.profile_not_specified),
                style = DesignKitTheme.typography.bodyLarge,
                color = if (bio != null) {
                    DesignKitTheme.color.onSurface
                } else {
                    DesignKitTheme.color.onSurfaceVariant
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagsSection(
    tags: List<LifestyleTag>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs)
    ) {
        ProfileSectionHeader(
            title = stringResource(R.string.profile_section_tags)
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs)
        ) {
            tags.forEach { tag ->
                val chipText = if (tag.emoji.isNotBlank()) "${tag.emoji} ${tag.label}" else tag.label
                DesignKitChip(
                    text = chipText,
                    selected = true,
                    onClick = {},
                    animateShape = false
                )
            }
        }
    }
}

@Composable
private fun InfoSection(
    profile: ProfileData,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.xs
        )
    ) {
        ProfileSectionHeader(
            title = stringResource(R.string.profile_section_info)
        )

        ProfileInfoCard {
            ProfileInfoRow(
                label = stringResource(R.string.profile_gender_label),
                value = profile.gender.toDisplayString()
            )
            ProfileInfoRow(
                label = stringResource(
                    R.string.profile_looking_for_label
                ),
                value = profile.lookingFor.toGenderDisplayString()
            )
            ProfileInfoRow(
                label = stringResource(R.string.profile_goal_label),
                value = profile.goals.toDisplayString(),
                showDivider = false
            )
        }
    }
}

@Composable
private fun Gender.toDisplayString(): String = when (this) {
    Gender.MALE -> stringResource(R.string.profile_gender_male)
    Gender.FEMALE -> stringResource(R.string.profile_gender_female)
}

@Composable
private fun List<Gender>.toGenderDisplayString(): String {
    if (isEmpty()) {
        return stringResource(R.string.profile_not_specified)
    }
    val maleLabel = stringResource(R.string.profile_gender_male)
    val femaleLabel = stringResource(R.string.profile_gender_female)
    return joinToString(", ") { gender ->
        when (gender) {
            Gender.MALE -> maleLabel
            Gender.FEMALE -> femaleLabel
        }
    }
}

@Composable
private fun LogoutButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DesignKitButton(
        text = stringResource(R.string.profile_logout),
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        containerColor = DesignKitTheme.color.errorContainer,
        contentColor = DesignKitTheme.color.error,
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = null,
                tint = DesignKitTheme.color.error
            )
        }
    )
}

@Composable
private fun List<Target>.toDisplayString(): String {
    if (isEmpty()) {
        return stringResource(R.string.profile_not_specified)
    }
    val relationshipsLabel = stringResource(
        R.string.profile_goal_relationships
    )
    val friendshipLabel = stringResource(
        R.string.profile_goal_friendship
    )
    return joinToString(", ") { target ->
        when (target) {
            Target.RELATIONSHIPS -> relationshipsLabel
            Target.FRIENDSHIP -> friendshipLabel
        }
    }
}

