package com.prod.auth.login.presentation

import androidx.core.util.PatternsCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.data.remote.runSafeCatching
import com.prod.data.remote.toUserError
import com.prod.domain.auth.usecase.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val loginUseCase: LoginUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    fun onEmailChanged(email: String) {
        _state.update {
            it.copy(
                email = email,
                emailError = email.isNotEmpty() && !isValidEmail(email),
                generalError = null
            )
        }
    }

    fun onPasswordChanged(password: String) {
        _state.update {
            it.copy(
                password = password,
                passwordError = password.isNotEmpty() &&
                        !isValidPassword(password),
                generalError = null
            )
        }
    }

    fun login() {
        val current = _state.value
        if (current.isLoading) return

        val emailValid = current.email.isNotEmpty() &&
                isValidEmail(current.email)
        val passwordValid = current.password.isNotEmpty() &&
                isValidPassword(current.password)

        _state.update {
            it.copy(
                emailError = !emailValid,
                passwordError = !passwordValid
            )
        }

        if (!emailValid || !passwordValid) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, generalError = null) }

            runSafeCatching {
                loginUseCase(
                    email = current.email,
                    password = current.password
                )
            }.onSuccess { session ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        onboardingComplete = session.onboardingComplete
                    )
                }
            }.onFailure { error ->
                _state.update { it.copy(isLoading = false, generalError = error.toUserError()) }
            }
        }
    }

    fun onErrorDismissed() {
        _state.update { it.copy(generalError = null) }
    }

    private fun isValidEmail(email: String): Boolean =
        PatternsCompat.EMAIL_ADDRESS
            .matcher(email)
            .matches()

    private fun isValidPassword(password: String): Boolean =
        password.length >= MIN_PASSWORD_LENGTH

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}
