package com.prod.onboarding.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.prod.onboarding.presentation.OnboardingPageData
import com.prod.onboarding.presentation.OnboardingViewModel
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.buttons.DesignKitOutlineButton
import com.prod.designkit.components.feedback.DesignKitStepper
import com.prod.onboarding.R
import com.prod.domain.onboarding.entity.OnboardingStep
import org.koin.androidx.compose.koinViewModel

private val pages = mapOf(
    OnboardingStep.FIRST to OnboardingPageData(
        titleRes = R.string.onboarding_step_first_title,
        descriptionRes = R.string.onboarding_step_first_description
    ),
    OnboardingStep.SECOND to OnboardingPageData(
        titleRes = R.string.onboarding_step_second_title,
        descriptionRes = R.string.onboarding_step_second_description
    ),
    OnboardingStep.THIRD to OnboardingPageData(
        titleRes = R.string.onboarding_step_third_title,
        descriptionRes = R.string.onboarding_step_third_description
    )
)

private const val TOTAL_STEPS = 3
private const val TRANSITION_DURATION = 350
private const val SWIPE_THRESHOLD = 100f

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = koinViewModel()
) {
    val step by viewModel.state.collectAsStateWithLifecycle()
    val currentOnComplete by rememberUpdatedState(onComplete)

    LaunchedEffect(step) {
        if (step == OnboardingStep.COMPLETED) {
            currentOnComplete()
        }
    }

    val displayStep = if (step == OnboardingStep.COMPLETED) {
        OnboardingStep.THIRD
    } else {
        step
    }

    OnboardingContent(
        step = displayStep,
        onNext = viewModel::next,
        onBack = viewModel::back,
        onSkip = viewModel::skip,
        modifier = modifier.testTag(OnboardingTestTags.SCREEN)
    )
}

@Composable
internal fun OnboardingContent(
    step: OnboardingStep,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DesignKitTheme.color.background)
            .pointerInput(step) {
                var totalDrag = 0f
                detectHorizontalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onDragEnd = {
                        if (totalDrag < -SWIPE_THRESHOLD) onNext()
                        else if (totalDrag > SWIPE_THRESHOLD) onBack()
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        totalDrag += dragAmount
                    }
                )
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            OnboardingIllustration(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag(OnboardingTestTags.ILLUSTRATION)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        start = DesignKitTheme.spacing.screenHorizontal,
                        end = DesignKitTheme.spacing.screenHorizontal,
                        top = DesignKitTheme.spacing.xl,
                        bottom = DesignKitTheme.spacing.screenVertical
                    )
            ) {
                DesignKitStepper(
                    totalSteps = TOTAL_STEPS,
                    currentStep = step.ordinal + 1,
                    modifier = Modifier.testTag(OnboardingTestTags.STEPPER)
                )

                Spacer(Modifier.height(DesignKitTheme.spacing.xl))

                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                        val animSpec = tween<IntOffset>(TRANSITION_DURATION)

                        slideInHorizontally(animSpec) { direction * it } togetherWith
                                slideOutHorizontally(animSpec) { -direction * it } using
                                SizeTransform(clip = false) { _, _ -> tween(0) }
                    }
                ) { animatedStep ->
                    pages[animatedStep]?.let { page ->
                        OnboardingPageText(
                            title = stringResource(page.titleRes),
                            description = stringResource(page.descriptionRes)
                        )
                    }
                }

                Spacer(Modifier.height(DesignKitTheme.spacing.xxl))

                OnboardingActions(
                    showBack = step != OnboardingStep.FIRST,
                    onNext = onNext,
                    onBack = onBack
                )
            }
        }

        TextButton(
            onClick = onSkip,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(horizontal = DesignKitTheme.spacing.xs)
        ) {
        Text(
            text = stringResource(R.string.onboarding_button_skip),
            style = DesignKitTheme.typography.labelMedium,
            color = DesignKitTheme.color.onSurfaceVariant,
            modifier = Modifier.testTag(OnboardingTestTags.SKIP_BUTTON)
        )
        }
    }
}

@Composable
private fun OnboardingIllustration(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            color = DesignKitTheme.color.surfaceVariant
        ),
        contentAlignment = Alignment.Center
    ) {

    }
}

@Composable
private fun OnboardingPageText(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = DesignKitTheme.typography.headlineLarge,
            color = DesignKitTheme.color.onBackground,
            modifier = Modifier.testTag(OnboardingTestTags.PAGE_TITLE)
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.xs))

        Text(
            text = description,
            style = DesignKitTheme.typography.bodyMedium,
            color = DesignKitTheme.color.onSurfaceVariant,
            modifier = Modifier.testTag(OnboardingTestTags.PAGE_DESCRIPTION)
        )
    }
}

@Composable
private fun OnboardingActions(
    showBack: Boolean,
    onNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = updateTransition(showBack)

    val backProgress by transition.animateFloat(
        transitionSpec = { tween(TRANSITION_DURATION) },
        label = "backProgress"
    ) { if (it) 1f else 0f }

    val showBackButton = transition.currentState || transition.targetState

    var buttonHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (buttonHeightPx > 0) {
                    Modifier.height(with(density) {
                        buttonHeightPx.toDp()
                    })
                } else {
                    Modifier
                }
            )
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm * backProgress)
        ) {
            if (showBackButton) {
                DesignKitOutlineButton(
                    text = stringResource(R.string.onboarding_button_back),
                    onClick = onBack,
                    modifier = Modifier
                        .weight(backProgress.coerceAtLeast(0.01f))
                        .graphicsLayer { alpha = backProgress }
                        .testTag(OnboardingTestTags.BACK_BUTTON)
                )
            }

            DesignKitButton(
                text = stringResource(R.string.onboarding_button_next),
                onClick = onNext,
                modifier = Modifier
                    .weight(1f)
                    .onSizeChanged {
                        buttonHeightPx = it.height
                    }
                    .testTag(OnboardingTestTags.NEXT_BUTTON)
            )
        }
    }
}
