package com.prod.auth.login.presentation

import com.prod.core.testing.MainDispatcherRule
import com.prod.data.remote.UserError
import com.prod.domain.auth.model.Session
import com.prod.domain.auth.usecase.LoginUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalUuidApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val loginUseCase = mockk<LoginUseCase>()

    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        viewModel = LoginViewModel(loginUseCase)
    }

    @Test
    fun `initial state matches default state`() {
        assertEquals(LoginState(), viewModel.state.value)
    }

    @Test
    fun `onEmailChanged updates email and shows error for invalid email`() {
        viewModel.onEmailChanged("invalid-email")

        assertEquals(
            LoginState(
                email = "invalid-email",
                emailError = true
            ),
            viewModel.state.value
        )
    }

    @Test
    fun `onEmailChanged clears error for empty email`() {
        viewModel.onEmailChanged("invalid-email")

        viewModel.onEmailChanged("")

        assertEquals(LoginState(), viewModel.state.value)
    }

    @Test
    fun `onPasswordChanged updates password and validates minimum length`() {
        viewModel.onPasswordChanged("12345")

        assertEquals(
            LoginState(
                password = "12345",
                passwordError = true
            ),
            viewModel.state.value
        )
    }

    @Test
    fun `onPasswordChanged clears error for empty password`() {
        viewModel.onPasswordChanged("12345")

        viewModel.onPasswordChanged("")

        assertEquals(LoginState(), viewModel.state.value)
    }

    @Test
    fun `login with invalid form updates validation and skips use case`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            viewModel.onEmailChanged("invalid-email")
            viewModel.onPasswordChanged("123")

            viewModel.login()

            assertTrue(viewModel.state.value.emailError)
            assertTrue(viewModel.state.value.passwordError)
            assertFalse(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isLoggedIn)

            coVerify(exactly = 0) { loginUseCase(any(), any()) }
        }

    @Test
    fun `login with valid form invokes use case with entered credentials`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            coEvery { loginUseCase(any(), any()) } returns SESSION
            fillValidForm()

            viewModel.login()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                loginUseCase(
                    email = VALID_EMAIL,
                    password = VALID_PASSWORD
                )
            }
        }

    @Test
    fun `login sets loading while request is in progress and marks success after completion`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            val requestGate = CompletableDeferred<Unit>()
            coEvery { loginUseCase(any(), any()) } coAnswers {
                requestGate.await()
                SESSION.copy(onboardingComplete = true)
            }
            fillValidForm()

            viewModel.login()
            runCurrent()

            assertTrue(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isLoggedIn)
            assertFalse(viewModel.state.value.onboardingComplete)

            requestGate.complete(Unit)
            advanceUntilIdle()

            assertEquals(
                LoginState(
                    email = VALID_EMAIL,
                    password = VALID_PASSWORD,
                    isLoggedIn = true,
                    onboardingComplete = true
                ),
                viewModel.state.value
            )
        }

    @Test
    fun `login failure clears loading and keeps user logged out`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            coEvery { loginUseCase(any(), any()) } throws IllegalStateException("Login failed")
            fillValidForm()

            viewModel.login()
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isLoggedIn)
            assertEquals(VALID_EMAIL, viewModel.state.value.email)
            assertEquals(VALID_PASSWORD, viewModel.state.value.password)
            assertEquals(UserError.Unknown, viewModel.state.value.generalError)
        }

    private fun fillValidForm() {
        viewModel.onEmailChanged(VALID_EMAIL)
        viewModel.onPasswordChanged(VALID_PASSWORD)
    }

    private companion object {
        const val VALID_EMAIL = "test@example.com"
        const val VALID_PASSWORD = "password123"

        @OptIn(ExperimentalUuidApi::class)
        val SESSION = Session(
            token = "token",
            userId = Uuid.random(),
            onboardingComplete = false
        )
    }
}
