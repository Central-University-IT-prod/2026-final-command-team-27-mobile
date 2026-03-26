package com.prod.chatlist.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.prod.designkit.theme.AppTheme
import org.junit.Rule
import org.junit.Test

class ChatListScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun header_isDisplayed() {
        composeTestRule.setContent {
            AppTheme {
                ChatListHeader()
            }
        }

        composeTestRule.onNodeWithTag(ChatListTestTags.HEADER_TITLE).assertIsDisplayed()
    }

    @Test
    fun emptyState_showsEmptyMessage() {
        composeTestRule.setContent {
            AppTheme {
                ChatListEmptyState()
            }
        }

        composeTestRule.onNodeWithTag(ChatListTestTags.EMPTY_STATE).assertIsDisplayed()
    }

    @Test
    fun errorState_showsRetryButton() {
        composeTestRule.setContent {
            AppTheme {
                ErrorState(
                    message = "Error loading chats",
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(ChatListTestTags.ERROR_STATE).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ChatListTestTags.RETRY_BUTTON).assertIsDisplayed()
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

        composeTestRule.onNodeWithTag(ChatListTestTags.RETRY_BUTTON).performClick()
        assert(retryClicked)
    }
}
