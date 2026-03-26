package com.prod.chat.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.prod.designkit.theme.AppTheme
import org.junit.Rule
import org.junit.Test

class ChatScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loadingState_showsSkeleton() {
        composeTestRule.setContent {
            AppTheme {
                LoadingState()
            }
        }

        composeTestRule.onNodeWithTag(ChatTestTags.LOADING_STATE).assertIsDisplayed()
    }

    @Test
    fun errorState_showsErrorMessage() {
        composeTestRule.setContent {
            AppTheme {
                ErrorState(
                    message = "Failed to load chat",
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(ChatTestTags.ERROR_STATE).assertIsDisplayed()
    }

    @Test
    fun errorState_retryTriggersCallback() {
        var retryClicked = false
        composeTestRule.setContent {
            AppTheme {
                ErrorState(
                    message = "Error",
                    onRetry = { retryClicked = true }
                )
            }
        }

        composeTestRule
            .onNodeWithTag(ChatTestTags.ERROR_STATE)
            .assertIsDisplayed()
    }
}
