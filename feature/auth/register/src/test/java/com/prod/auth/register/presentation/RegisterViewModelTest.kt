package com.prod.auth.register.presentation

import com.prod.core.testing.MainDispatcherRule
import com.prod.data.remote.UserError
import com.prod.domain.auth.model.Session
import com.prod.domain.auth.usecase.RegisterUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlin.uuid.Uuid
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.TestScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val registerUseCase = mockk<RegisterUseCase>()

    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setUp() {
        viewModel = RegisterViewModel(registerUseCase)
    }

    @Test
    fun `initial state matches default state`() {
        assertEquals(RegisterState(), viewModel.state.value)
    }

    @Test
    fun `onEmailChanged updates email and shows error for invalid email`() {
        viewModel.onEmailChanged("invalid-email")

        assertEquals(
            RegisterState(
                email = "invalid-email",
                emailError = true
            ),
            viewModel.state.value
        )
    }

    @Test
    fun `onPasswordChanged updates password and validates minimum length`() {
        viewModel.onPasswordChanged("12345")

        assertEquals("12345", viewModel.state.value.password)
        assertTrue(viewModel.state.value.passwordError)
        assertFalse(viewModel.state.value.confirmPasswordError)
    }

    @Test
    fun `onPasswordChanged revalidates confirmation when passwords no longer match`() {
        viewModel.onConfirmPasswordChanged(VALID_PASSWORD)

        viewModel.onPasswordChanged(ANOTHER_VALID_PASSWORD)

        assertEquals(ANOTHER_VALID_PASSWORD, viewModel.state.value.password)
        assertFalse(viewModel.state.value.passwordError)
        assertTrue(viewModel.state.value.confirmPasswordError)
    }

    @Test
    fun `onConfirmPasswordChanged updates confirmation error based on password match`() {
        viewModel.onPasswordChanged(VALID_PASSWORD)

        viewModel.onConfirmPasswordChanged("different-password")
        assertTrue(viewModel.state.value.confirmPasswordError)

        viewModel.onConfirmPasswordChanged(VALID_PASSWORD)
        assertFalse(viewModel.state.value.confirmPasswordError)
    }

    @Test
    fun `register with invalid form updates validation and skips use case`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            viewModel.onEmailChanged("invalid-email")
            viewModel.onPasswordChanged("123")
            viewModel.onConfirmPasswordChanged("456")

            viewModel.register()

            assertTrue(viewModel.state.value.emailError)
            assertTrue(viewModel.state.value.passwordError)
            assertTrue(viewModel.state.value.confirmPasswordError)
            assertFalse(viewModel.state.value.isLoading)

            coVerify(exactly = 0) { registerUseCase(any(), any()) }
        }

    @Test
    fun `register with valid form invokes use case with entered credentials`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            coEvery { registerUseCase(any(), any()) } returns SESSION
            fillValidForm()

            viewModel.register()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                registerUseCase(
                    email = VALID_EMAIL,
                    password = VALID_PASSWORD
                )
            }
        }

    @Test
    fun `register sets loading while request is in progress and marks success after completion`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            val requestGate = CompletableDeferred<Unit>()
            coEvery { registerUseCase(any(), any()) } coAnswers {
                requestGate.await()
                SESSION
            }
            fillValidForm()

            viewModel.register()
            runCurrent()

            assertTrue(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isRegistered)
            assertNull(viewModel.state.value.generalError)

            requestGate.complete(Unit)
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isLoading)
            assertTrue(viewModel.state.value.isRegistered)
            assertNull(viewModel.state.value.generalError)
        }

    @Test
    fun `register failure exposes localized error and clears loading`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            coEvery { registerUseCase(any(), any()) } throws IllegalStateException(ERROR_MESSAGE)
            fillValidForm()

            viewModel.register()
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isRegistered)
            assertEquals(UserError.Unknown, viewModel.state.value.generalError)
        }

    @Test
    fun `register failure without localized message uses fallback error`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            coEvery { registerUseCase(any(), any()) } throws Throwable()
            fillValidForm()

            viewModel.register()
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isLoading)
            assertEquals(UserError.Unknown, viewModel.state.value.generalError)
        }

    @Test
    fun `register retry clears stale error before succeeding`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            val retryGate = CompletableDeferred<Unit>()
            var invocationCount = 0
            coEvery { registerUseCase(any(), any()) } coAnswers {
                invocationCount += 1

                if (invocationCount == 1) {
                    throw IllegalStateException(ERROR_MESSAGE)
                }

                retryGate.await()
                SESSION
            }
            fillValidForm()

            viewModel.register()
            advanceUntilIdle()
            assertEquals(UserError.Unknown, viewModel.state.value.generalError)

            viewModel.register()
            runCurrent()

            assertTrue(viewModel.state.value.isLoading)
            assertNull(viewModel.state.value.generalError)

            retryGate.complete(Unit)
            advanceUntilIdle()

            assertTrue(viewModel.state.value.isRegistered)
            assertFalse(viewModel.state.value.isLoading)
            assertNull(viewModel.state.value.generalError)
        }

    @Test
    fun `onPasswordChanged clears general error`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            triggerFailedRegistration()

            viewModel.onPasswordChanged(ANOTHER_VALID_PASSWORD)

            assertNull(viewModel.state.value.generalError)
        }

    @Test
    fun `onConfirmPasswordChanged clears general error`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            triggerFailedRegistration()

            viewModel.onConfirmPasswordChanged(ANOTHER_VALID_PASSWORD)

            assertNull(viewModel.state.value.generalError)
        }

    private suspend fun TestScope.triggerFailedRegistration() {
        coEvery { registerUseCase(any(), any()) } throws IllegalStateException(ERROR_MESSAGE)
        fillValidForm()
        viewModel.register()
        advanceUntilIdle()
        assertEquals(UserError.Unknown, viewModel.state.value.generalError)
    }

    private fun fillValidForm() {
        viewModel.onEmailChanged(VALID_EMAIL)
        viewModel.onPasswordChanged(VALID_PASSWORD)
        viewModel.onConfirmPasswordChanged(VALID_PASSWORD)
    }

    private companion object {
        const val VALID_EMAIL = "test@example.com"
        const val VALID_PASSWORD = "password123"
        const val ANOTHER_VALID_PASSWORD = "password456"
        const val ERROR_MESSAGE = "Registration failed"

        val SESSION = Session(
            token = "token",
            userId = Uuid.random(),
            onboardingComplete = false
        )
    }
}
