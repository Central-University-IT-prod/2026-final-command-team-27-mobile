package com.prod.onboarding.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.prod.designkit.theme.AppTheme
import com.prod.domain.onboarding.entity.OnboardingStep
import org.junit.Rule
import org.junit.Test

class OnboardingScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun initialState_showsFirstStep() {
        composeTestRule.setContent {
            AppTheme {
                OnboardingContent(
                    step = OnboardingStep.FIRST,
                    onNext = {},
                    onBack = {},
                    onSkip = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(OnboardingTestTags.STEPPER).assertIsDisplayed()
        composeTestRule.onNodeWithTag(OnboardingTestTags.PAGE_TITLE).assertIsDisplayed()
        composeTestRule.onNodeWithTag(OnboardingTestTags.PAGE_DESCRIPTION).assertIsDisplayed()
        composeTestRule.onNodeWithTag(OnboardingTestTags.NEXT_BUTTON).assertIsDisplayed()
        composeTestRule.onNodeWithTag(OnboardingTestTags.ILLUSTRATION).assertIsDisplayed()
    }

    @Test
    fun firstStep_backButtonIsHidden() {
        composeTestRule.setContent {
            AppTheme {
                OnboardingContent(
                    step = OnboardingStep.FIRST,
                    onNext = {},
                    onBack = {},
                    onSkip = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(OnboardingTestTags.BACK_BUTTON).assertDoesNotExist()
    }

    @Test
    fun secondStep_backButtonIsVisible() {
        composeTestRule.setContent {
            AppTheme {
                OnboardingContent(
                    step = OnboardingStep.SECOND,
                    onNext = {},
                    onBack = {},
                    onSkip = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(OnboardingTestTags.BACK_BUTTON).assertIsDisplayed()
    }

    @Test
    fun thirdStep_backButtonIsVisible() {
        composeTestRule.setContent {
            AppTheme {
                OnboardingContent(
                    step = OnboardingStep.THIRD,
                    onNext = {},
                    onBack = {},
                    onSkip = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(OnboardingTestTags.BACK_BUTTON).assertIsDisplayed()
    }

    @Test
    fun nextButton_triggersOnNextCallback() {
        var nextClicked = false
        composeTestRule.setContent {
            AppTheme {
                OnboardingContent(
                    step = OnboardingStep.FIRST,
                    onNext = { nextClicked = true },
                    onBack = {},
                    onSkip = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(OnboardingTestTags.NEXT_BUTTON).performClick()
        assert(nextClicked)
    }

    @Test
    fun skipButton_triggersOnSkipCallback() {
        var skipClicked = false
        composeTestRule.setContent {
            AppTheme {
                OnboardingContent(
                    step = OnboardingStep.FIRST,
                    onNext = {},
                    onBack = {},
                    onSkip = { skipClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithTag(OnboardingTestTags.SKIP_BUTTON).performClick()
        assert(skipClicked)
    }

    @Test
    fun backButton_triggersOnBackCallback() {
        var backClicked = false
        composeTestRule.setContent {
            AppTheme {
                OnboardingContent(
                    step = OnboardingStep.SECOND,
                    onNext = {},
                    onBack = { backClicked = true },
                    onSkip = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(OnboardingTestTags.BACK_BUTTON).performClick()
        assert(backClicked)
    }

    @Test
    fun skipButton_alwaysVisible() {
        OnboardingStep.entries
            .filter { it != OnboardingStep.COMPLETED }
            .forEach { step ->
                composeTestRule.setContent {
                    AppTheme {
                        OnboardingContent(
                            step = step,
                            onNext = {},
                            onBack = {},
                            onSkip = {}
                        )
                    }
                }

                composeTestRule.onNodeWithTag(OnboardingTestTags.SKIP_BUTTON).assertIsDisplayed()
            }
    }
}
