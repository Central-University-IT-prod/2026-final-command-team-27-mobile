package com.prod.meetup_verify.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.prod.designkit.theme.AppTheme
import org.junit.Rule
import org.junit.Test

class MeetupVerifyScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun waitingPhase_showsWaitingContent() {
        composeTestRule.setContent {
            AppTheme {
                PhaseContent(
                    phase = VerifyPhase.WaitingToShake,
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(MeetupVerifyTestTags.WAITING_CONTENT).assertIsDisplayed()
    }

    @Test
    fun shakingPhase_showsShakingContent() {
        composeTestRule.setContent {
            AppTheme {
                PhaseContent(
                    phase = VerifyPhase.Shaking,
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(MeetupVerifyTestTags.SHAKING_CONTENT).assertIsDisplayed()
    }

    @Test
    fun searchingPhase_showsSearchingContent() {
        composeTestRule.setContent {
            AppTheme {
                PhaseContent(
                    phase = VerifyPhase.Searching,
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(MeetupVerifyTestTags.SEARCHING_CONTENT).assertIsDisplayed()
    }

    @Test
    fun claimingPhase_showsClaimingContent() {
        composeTestRule.setContent {
            AppTheme {
                PhaseContent(
                    phase = VerifyPhase.Claiming,
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(MeetupVerifyTestTags.CLAIMING_CONTENT).assertIsDisplayed()
    }

    @Test
    fun failedPhase_showsFailedContent() {
        composeTestRule.setContent {
            AppTheme {
                PhaseContent(
                    phase = VerifyPhase.Failed,
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(MeetupVerifyTestTags.FAILED_CONTENT).assertIsDisplayed()
        composeTestRule.onNodeWithTag(MeetupVerifyTestTags.RETRY_BUTTON).assertIsDisplayed()
    }

    @Test
    fun failedPhase_retryTriggersCallback() {
        var retryClicked = false
        composeTestRule.setContent {
            AppTheme {
                PhaseContent(
                    phase = VerifyPhase.Failed,
                    onRetry = { retryClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithTag(MeetupVerifyTestTags.RETRY_BUTTON).performClick()
        assert(retryClicked)
    }

    @Test
    fun waitingPhase_noRetryButton() {
        composeTestRule.setContent {
            AppTheme {
                PhaseContent(
                    phase = VerifyPhase.WaitingToShake,
                    onRetry = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(MeetupVerifyTestTags.RETRY_BUTTON).assertDoesNotExist()
    }
}
