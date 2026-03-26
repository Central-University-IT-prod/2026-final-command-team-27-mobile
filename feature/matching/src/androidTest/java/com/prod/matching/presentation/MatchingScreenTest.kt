package com.prod.matching.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.prod.designkit.theme.AppTheme
import org.junit.Rule
import org.junit.Test

class MatchingScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loadingState_showsSkeleton() {
        composeTestRule.setContent {
            AppTheme {
                MatchingLoadingState()
            }
        }

        composeTestRule.onNodeWithTag(MatchingTestTags.LOADING_STATE).assertIsDisplayed()
    }

    @Test
    fun errorState_showsRetryButton() {
        composeTestRule.setContent {
            AppTheme {
                MatchingErrorState(onRetry = {})
            }
        }

        composeTestRule.onNodeWithTag(MatchingTestTags.ERROR_STATE).assertIsDisplayed()
        composeTestRule.onNodeWithTag(MatchingTestTags.RETRY_BUTTON).assertIsDisplayed()
    }

    @Test
    fun errorState_retryButton_triggersCallback() {
        var retryClicked = false
        composeTestRule.setContent {
            AppTheme {
                MatchingErrorState(onRetry = { retryClicked = true })
            }
        }

        composeTestRule.onNodeWithTag(MatchingTestTags.RETRY_BUTTON).performClick()
        assert(retryClicked)
    }

    @Test
    fun emptyState_showsEmptyMessage() {
        composeTestRule.setContent {
            AppTheme {
                MatchingEmptyState()
            }
        }

        composeTestRule.onNodeWithTag(MatchingTestTags.EMPTY_STATE).assertIsDisplayed()
    }

    @Test
    fun emptyState_noRetryButton() {
        composeTestRule.setContent {
            AppTheme {
                MatchingEmptyState()
            }
        }

        composeTestRule.onNodeWithTag(MatchingTestTags.RETRY_BUTTON).assertDoesNotExist()
    }
}
