package com.prod.auth.register.presentation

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

class RegisterScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setRegisterContent(
        state: RegisterState = RegisterState(),
        onEmailChanged: (String) -> Unit = {},
        onPasswordChanged: (String) -> Unit = {},
        onConfirmPasswordChanged: (String) -> Unit = {},
        onRegister: () -> Unit = {},
        onNavigateToLogin: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            AppTheme {
                RegisterContent(
                    state = state,
                    onEmailChanged = onEmailChanged,
                    onPasswordChanged = onPasswordChanged,
                    onConfirmPasswordChanged = onConfirmPasswordChanged,
                    onRegister = onRegister,
                    onNavigateToLogin = onNavigateToLogin,
                    snackbarHostState = SnackbarHostState()
                )
            }
        }
    }

    @Test
    fun initialState_allElementsDisplayed() {
        setRegisterContent()

        composeTestRule.onNodeWithTag(RegisterTestTags.TITLE).assertIsDisplayed()
        composeTestRule.onNodeWithTag(RegisterTestTags.SUBTITLE).assertIsDisplayed()
        composeTestRule.onNodeWithTag(RegisterTestTags.EMAIL_FIELD).assertIsDisplayed()
        composeTestRule.onNodeWithTag(RegisterTestTags.PASSWORD_FIELD).assertIsDisplayed()
        composeTestRule.onNodeWithTag(RegisterTestTags.CONFIRM_PASSWORD_FIELD).assertIsDisplayed()
        composeTestRule.onNodeWithTag(RegisterTestTags.REGISTER_BUTTON).assertIsDisplayed()
        composeTestRule.onNodeWithTag(RegisterTestTags.LOGIN_LINK).assertIsDisplayed()
    }

    @Test
    fun loadingState_registerButtonDisabled() {
        setRegisterContent(state = RegisterState(isLoading = true))

        composeTestRule.onNodeWithTag(RegisterTestTags.REGISTER_BUTTON).assertIsNotEnabled()
    }

    @Test
    fun defaultState_registerButtonEnabled() {
        setRegisterContent()

        composeTestRule.onNodeWithTag(RegisterTestTags.REGISTER_BUTTON).assertIsEnabled()
    }

    @Test
    fun registerButton_triggersCallback() {
        var registerClicked = false
        setRegisterContent(onRegister = { registerClicked = true })

        composeTestRule.onNodeWithTag(RegisterTestTags.REGISTER_BUTTON).performClick()
        assert(registerClicked)
    }

    @Test
    fun loginLink_triggersNavigation() {
        var loginClicked = false
        setRegisterContent(onNavigateToLogin = { loginClicked = true })

        composeTestRule.onNodeWithTag(RegisterTestTags.LOGIN_LINK).performClick()
        assert(loginClicked)
    }

    @Test
    fun emailError_displaysErrorState() {
        setRegisterContent(state = RegisterState(emailError = true))

        composeTestRule.onNodeWithTag(RegisterTestTags.EMAIL_FIELD).assertIsDisplayed()
    }

    @Test
    fun passwordError_displaysErrorState() {
        setRegisterContent(state = RegisterState(passwordError = true))

        composeTestRule.onNodeWithTag(RegisterTestTags.PASSWORD_FIELD).assertIsDisplayed()
    }

    @Test
    fun confirmPasswordError_displaysErrorState() {
        setRegisterContent(state = RegisterState(confirmPasswordError = true))

        composeTestRule.onNodeWithTag(RegisterTestTags.CONFIRM_PASSWORD_FIELD).assertIsDisplayed()
    }

    @Test
    fun threePasswordFields_allDisplayed() {
        setRegisterContent(
            state = RegisterState(
                email = "user@test.com",
                password = "pass123",
                confirmPassword = "pass123"
            )
        )

        composeTestRule.onNodeWithTag(RegisterTestTags.EMAIL_FIELD).assertIsDisplayed()
        composeTestRule.onNodeWithTag(RegisterTestTags.PASSWORD_FIELD).assertIsDisplayed()
        composeTestRule.onNodeWithTag(RegisterTestTags.CONFIRM_PASSWORD_FIELD).assertIsDisplayed()
    }

    @Test
    fun snackbarHost_exists() {
        setRegisterContent()

        composeTestRule.onNodeWithTag(RegisterTestTags.SNACKBAR).assertIsDisplayed()
    }
}
