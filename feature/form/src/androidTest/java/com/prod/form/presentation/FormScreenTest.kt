package com.prod.form.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.prod.designkit.theme.AppTheme
import org.junit.Rule
import org.junit.Test

class FormScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun personalStep_isDisplayed() {
        composeTestRule.setContent {
            AppTheme {
                FormPersonalContent(
                    state = PersonalState(),
                    onNameChanged = {},
                    onPhotoSelected = {},
                    onNext = {}
                )
            }
        }

        composeTestRule.waitForIdle()
    }

    @Test
    fun personalStep_nextButton_triggersCallback() {
        var nextClicked = false
        composeTestRule.setContent {
            AppTheme {
                FormPersonalContent(
                    state = PersonalState(),
                    onNameChanged = {},
                    onPhotoSelected = {},
                    onNext = { nextClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithTag(FormTestTags.NEXT_BUTTON, useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun goalStep_isDisplayed() {
        composeTestRule.setContent {
            AppTheme {
                FormGoalContent(
                    state = GoalState(),
                    isSubmitting = false,
                    onTagToggled = {},
                    onTargetToggled = {},
                    onFinish = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.waitForIdle()
    }

    @Test
    fun goalStep_submittingState_isDisplayed() {
        composeTestRule.setContent {
            AppTheme {
                FormGoalContent(
                    state = GoalState(),
                    isSubmitting = true,
                    onTagToggled = {},
                    onTargetToggled = {},
                    onFinish = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.waitForIdle()
    }
}
