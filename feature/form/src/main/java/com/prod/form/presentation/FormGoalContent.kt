package com.prod.form.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.buttons.DesignKitOutlineButton
import com.prod.designkit.components.chips.DesignKitChip
import com.prod.domain.matches.model.Target
import com.prod.form.R

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FormGoalContent(
    state: GoalState,
    isSubmitting: Boolean,
    onTagToggled: (String) -> Unit,
    onTargetToggled: (Target) -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                title = stringResource(R.string.form_goal_title),
                subtitle = stringResource(R.string.form_goal_subtitle)
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.xxl))

            TagsSection(
                availableTags = state.availableTags,
                selectedTags = state.selectedTags,
                isError = state.tagsError,
                onTagToggled = onTagToggled
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.xl))

            TargetSection(
                selectedTargets = state.selectedTargets,
                isError = state.targetError,
                onToggle = onTargetToggled
            )
        }

        GoalBottomBar(
            isSubmitting = isSubmitting,
            onFinish = onFinish,
            onBack = onBack
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagsSection(
    availableTags: List<com.prod.domain.profile.model.LifestyleTag>,
    selectedTags: Set<String>,
    isError: Boolean,
    onTagToggled: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = DesignKitTheme.color

    val labelColor by animateColorAsState(
        targetValue = if (isError) colorScheme.error
        else colorScheme.onSurfaceVariant,
        animationSpec = tween(DesignKitTheme.duration.SHORT),
        label = "tagsLabel"
    )

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.form_tags_label),
                style = DesignKitTheme.typography.labelMedium,
                color = labelColor
            )

            Text(
                text = stringResource(R.string.form_tags_hint),
                style = DesignKitTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.sm))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(
                DesignKitTheme.spacing.xs
            ),
            verticalArrangement = Arrangement.spacedBy(
                DesignKitTheme.spacing.xs
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            availableTags.forEach { tag ->
                val chipText = if (tag.emoji.isNotBlank()) "${tag.emoji} ${tag.label}" else tag.label
                DesignKitChip(
                    text = chipText,
                    selected = tag.tag in selectedTags,
                    isError = isError && selectedTags.size < MIN_DISPLAY_TAGS,
                    onClick = { onTagToggled(tag.tag) }
                )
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
                text = stringResource(R.string.form_tags_error),
                style = DesignKitTheme.typography.labelMedium,
                color = colorScheme.error,
                modifier = Modifier.padding(top = DesignKitTheme.spacing.sm)
            )
        }
    }
}

@Composable
private fun TargetSection(
    selectedTargets: Set<Target>,
    isError: Boolean,
    onToggle: (Target) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = DesignKitTheme.color

    val labelColor by animateColorAsState(
        targetValue = if (isError) colorScheme.error
        else colorScheme.onSurfaceVariant,
        animationSpec = tween(DesignKitTheme.duration.SHORT),
        label = "targetLabel"
    )

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.form_target_label),
            style = DesignKitTheme.typography.labelMedium,
            color = labelColor
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                DesignKitTheme.spacing.sm
            )
        ) {
            DesignKitChip(
                text = stringResource(R.string.form_target_relationships),
                selected = Target.RELATIONSHIPS in selectedTargets,
                isError = isError && selectedTargets.isEmpty(),
                onClick = { onToggle(Target.RELATIONSHIPS) },
                animateShape = false,
                modifier = Modifier.weight(1f)
            )

            DesignKitChip(
                text = stringResource(R.string.form_target_friendship),
                selected = Target.FRIENDSHIP in selectedTargets,
                isError = isError && selectedTargets.isEmpty(),
                onClick = { onToggle(Target.FRIENDSHIP) },
                animateShape = false,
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
                text = stringResource(R.string.form_target_error),
                style = DesignKitTheme.typography.labelMedium,
                color = colorScheme.error,
                modifier = Modifier.padding(top = DesignKitTheme.spacing.sm)
            )
        }
    }
}

@Composable
private fun GoalBottomBar(
    isSubmitting: Boolean,
    onFinish: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = DesignKitTheme.spacing.xl,
                bottom = DesignKitTheme.spacing.screenVertical
            ),
        horizontalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.sm
        )
    ) {
        DesignKitOutlineButton(
            text = stringResource(R.string.form_button_back),
            onClick = onBack,
            enabled = !isSubmitting,
            modifier = Modifier.weight(1f)
        )

        DesignKitButton(
            text = stringResource(R.string.form_button_finish),
            onClick = onFinish,
            enabled = !isSubmitting,
            shimmer = isSubmitting,
            modifier = Modifier
                .weight(1f)
                .testTag(FormTestTags.FINISH_BUTTON)
        )
    }
}

private const val MIN_DISPLAY_TAGS = 3
