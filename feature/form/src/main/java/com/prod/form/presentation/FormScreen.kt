package com.prod.form.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Alignment
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.res.stringResource
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.feedback.DesignKitSnackbarHost
import com.prod.designkit.components.feedback.DesignKitSnackbarStyle
import com.prod.designkit.components.feedback.DesignKitSnackbarVisuals
import com.prod.form.R
import org.koin.androidx.compose.koinViewModel

private const val SLIDE_ANIM_DURATION = 350

@Composable
fun FormScreen(
    onFormComplete: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: FormViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                FormEvent.FormCompleted -> onFormComplete()
            }
        }
    }

    SnackbarEffect(
        message = state.snackbar,
        snackbarHostState = snackbarHostState,
        onDismissed = viewModel::onSnackbarDismissed
    )

    Box(
        modifier = modifier.fillMaxSize().testTag(FormTestTags.SCREEN)
    ) {
        AnimatedContent(
            targetState = state.step,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                val enter = slideInHorizontally(tween(SLIDE_ANIM_DURATION)) { direction * it }
                val exit = slideOutHorizontally(tween(SLIDE_ANIM_DURATION)) { -direction * it }
                enter togetherWith exit using SizeTransform(clip = false) { _, _ -> tween(0) }
            }
        ) { step ->
            when (step) {
                FormStep.PERSONAL -> Box(modifier = Modifier.testTag(FormTestTags.PERSONAL_STEP)) {
                    FormPersonalContent(
                        state = state.personal,
                        onNameChanged = viewModel::onNameChanged,
                        onPhotoSelected = viewModel::onPhotoSelected,
                        onNext = viewModel::next
                    )
                }

                FormStep.PROFILE -> Box(modifier = Modifier.testTag(FormTestTags.PROFILE_STEP)) {
                    FormProfileContent(
                        state = state.profile,
                        onGenderSelected = viewModel::onGenderSelected,
                        onLookingForToggled = viewModel::onLookingForToggled,
                        onBirthDateSelected = viewModel::onBirthDateSelected,
                        onBioChanged = viewModel::onBioChanged,
                        onNext = viewModel::next,
                        onBack = viewModel::back
                    )
                }

                FormStep.GOAL -> Box(modifier = Modifier.testTag(FormTestTags.GOAL_STEP)) {
                    FormGoalContent(
                        state = state.goal,
                        isSubmitting = state.isSubmitting,
                        onTagToggled = viewModel::onTagToggled,
                        onTargetToggled = viewModel::onTargetToggled,
                        onFinish = viewModel::onFinish,
                        onBack = viewModel::back
                    )
                }
            }
        }

        DesignKitSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(DesignKitTheme.spacing.md)
                .testTag(FormTestTags.SNACKBAR)
        )
    }
}

@Composable
private fun SnackbarEffect(
    message: FormSnackbarMessage?,
    snackbarHostState: SnackbarHostState,
    onDismissed: () -> Unit
) {
    val submissionErrorText = stringResource(R.string.form_submission_error)

    LaunchedEffect(message) {
        if (message == null) return@LaunchedEffect

        val (text, style) = when (message) {
            FormSnackbarMessage.SubmissionError -> submissionErrorText to DesignKitSnackbarStyle.ERROR
        }

        snackbarHostState.showSnackbar(
            DesignKitSnackbarVisuals(
                message = text,
                style = style
            )
        )

        onDismissed()
    }
}
