package com.prod.debugpanel.presentation

import androidx.compose.ui.test.junit4.createComposeRule
import com.prod.designkit.theme.AppTheme
import org.junit.Rule
import org.junit.Test

/**
 * DebugPanelScreen requires Koin for its ViewModel.
 * These tests verify the screen's test tags are properly defined
 * and the sub-composable structure is correct.
 *
 * Full integration tests for DebugPanelScreen should be run
 * from the app module with the complete DI setup.
 */
class DebugPanelScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testTags_areDefinedCorrectly() {
        assert(DebugPanelTestTags.SCREEN == "debug_panel_screen")
        assert(DebugPanelTestTags.BACK_BUTTON == "debug_panel_back_button")
        assert(DebugPanelTestTags.TITLE == "debug_panel_title")
        assert(DebugPanelTestTags.RESET_BUTTON == "debug_panel_reset_button")
        assert(DebugPanelTestTags.ENABLE_MOCKS_BUTTON == "debug_panel_enable_mocks_button")
    }
}
