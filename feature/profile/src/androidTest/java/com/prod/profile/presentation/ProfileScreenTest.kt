package com.prod.profile.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.prod.designkit.theme.AppTheme
import com.prod.domain.matches.model.Target
import com.prod.domain.profile.model.Gender
import org.junit.Rule
import org.junit.Test

class ProfileScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleProfile = ProfileData(
        name = "Test User",
        age = 25,
        birthDate = null,
        gender = Gender.MALE,
        lookingFor = listOf(Gender.FEMALE),
        bio = "Test bio",
        photoUrl = "",
        goals = listOf(Target.FRIENDSHIP),
        tags = emptyList()
    )

    @Test
    fun logoutDialog_confirmAndCancelButtons() {
        composeTestRule.setContent {
            AppTheme {
                LogoutConfirmDialog(
                    visible = true,
                    onConfirm = {},
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(ProfileTestTags.LOGOUT_CONFIRM).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ProfileTestTags.LOGOUT_CANCEL).assertIsDisplayed()
    }

    @Test
    fun logoutDialog_confirmTriggersCallback() {
        var confirmed = false
        composeTestRule.setContent {
            AppTheme {
                LogoutConfirmDialog(
                    visible = true,
                    onConfirm = { confirmed = true },
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(ProfileTestTags.LOGOUT_CONFIRM).performClick()
        assert(confirmed)
    }

    @Test
    fun logoutDialog_cancelTriggersCallback() {
        var dismissed = false
        composeTestRule.setContent {
            AppTheme {
                LogoutConfirmDialog(
                    visible = true,
                    onConfirm = {},
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeTestRule.onNodeWithTag(ProfileTestTags.LOGOUT_CANCEL).performClick()
        assert(dismissed)
    }

    @Test
    fun logoutDialog_notVisibleWhenHidden() {
        composeTestRule.setContent {
            AppTheme {
                LogoutConfirmDialog(
                    visible = false,
                    onConfirm = {},
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(ProfileTestTags.LOGOUT_CONFIRM).assertDoesNotExist()
        composeTestRule.onNodeWithTag(ProfileTestTags.LOGOUT_CANCEL).assertDoesNotExist()
    }

    @Test
    fun discardDialog_confirmAndCancelButtons() {
        composeTestRule.setContent {
            AppTheme {
                DiscardChangesDialog(
                    visible = true,
                    onConfirm = {},
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(ProfileTestTags.DISCARD_CONFIRM).assertIsDisplayed()
        composeTestRule.onNodeWithTag(ProfileTestTags.DISCARD_CANCEL).assertIsDisplayed()
    }

    @Test
    fun discardDialog_confirmTriggersCallback() {
        var confirmed = false
        composeTestRule.setContent {
            AppTheme {
                DiscardChangesDialog(
                    visible = true,
                    onConfirm = { confirmed = true },
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(ProfileTestTags.DISCARD_CONFIRM).performClick()
        assert(confirmed)
    }

    @Test
    fun discardDialog_cancelTriggersCallback() {
        var dismissed = false
        composeTestRule.setContent {
            AppTheme {
                DiscardChangesDialog(
                    visible = true,
                    onConfirm = {},
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeTestRule.onNodeWithTag(ProfileTestTags.DISCARD_CANCEL).performClick()
        assert(dismissed)
    }

    @Test
    fun discardDialog_notVisibleWhenHidden() {
        composeTestRule.setContent {
            AppTheme {
                DiscardChangesDialog(
                    visible = false,
                    onConfirm = {},
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag(ProfileTestTags.DISCARD_CONFIRM).assertDoesNotExist()
        composeTestRule.onNodeWithTag(ProfileTestTags.DISCARD_CANCEL).assertDoesNotExist()
    }
}
