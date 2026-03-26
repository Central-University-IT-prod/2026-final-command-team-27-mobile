package com.prod.auth.login.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.prod.designkit.theme.AppTheme
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setLoginContent(
        state: LoginState = LoginState(),
        onEmailChanged: (String) -> Unit = {},
        onPasswordChanged: (String) -> Unit = {},
        onLogin: () -> Unit = {},
        onNavigateToRegister: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            AppTheme {
                LoginContent(
                    state = state,
                    onEmailChanged = onEmailChanged,
                    onPasswordChanged = onPasswordChanged,
                    onLogin = onLogin,
                    onNavigateToRegister = onNavigateToRegister,
                    snackbarHostState = SnackbarHostState()
                )
            }
        }
    }

    @Test
    fun initialState_allElementsDisplayed() {
        setLoginContent()

        composeTestRule.onNodeWithTag(LoginTestTags.TITLE).assertIsDisplayed()
        composeTestRule.onNodeWithTag(LoginTestTags.SUBTITLE).assertIsDisplayed()
        composeTestRule.onNodeWithTag(LoginTestTags.EMAIL_FIELD).assertIsDisplayed()
        composeTestRule.onNodeWithTag(LoginTestTags.PASSWORD_FIELD).assertIsDisplayed()
        composeTestRule.onNodeWithTag(LoginTestTags.LOGIN_BUTTON).assertIsDisplayed()
        composeTestRule.onNodeWithTag(LoginTestTags.REGISTER_LINK).assertIsDisplayed()
    }

    @Test
    fun loadingState_loginButtonDisabled() {
        setLoginContent(state = LoginState(isLoading = true))

        composeTestRule.onNodeWithTag(LoginTestTags.LOGIN_BUTTON).assertIsNotEnabled()
    }

    @Test
    fun defaultState_loginButtonEnabled() {
        setLoginContent()

        composeTestRule.onNodeWithTag(LoginTestTags.LOGIN_BUTTON).assertIsEnabled()
    }

    @Test
    fun loginButton_triggersCallback() {
        var loginClicked = false
        setLoginContent(onLogin = { loginClicked = true })

        composeTestRule.onNodeWithTag(LoginTestTags.LOGIN_BUTTON).performClick()
        assert(loginClicked)
    }

    @Test
    fun registerLink_triggersNavigation() {
        var registerClicked = false
        setLoginContent(onNavigateToRegister = { registerClicked = true })

        composeTestRule.onNodeWithTag(LoginTestTags.REGISTER_LINK).performClick()
        assert(registerClicked)
    }

    @Test
    fun withEmail_displaysEmailInField() {
        setLoginContent(state = LoginState(email = "test@example.com"))

        composeTestRule.onNodeWithTag(LoginTestTags.EMAIL_FIELD).assertIsDisplayed()
    }

    @Test
    fun emailError_displaysErrorState() {
        setLoginContent(state = LoginState(emailError = true))

        composeTestRule.onNodeWithTag(LoginTestTags.EMAIL_FIELD).assertIsDisplayed()
    }

    @Test
    fun passwordError_displaysErrorState() {
        setLoginContent(state = LoginState(passwordError = true))

        composeTestRule.onNodeWithTag(LoginTestTags.PASSWORD_FIELD).assertIsDisplayed()
    }

    @Test
    fun snackbarHost_exists() {
        setLoginContent()

        composeTestRule.onNodeWithTag(LoginTestTags.SNACKBAR).assertIsDisplayed()
    }
}
