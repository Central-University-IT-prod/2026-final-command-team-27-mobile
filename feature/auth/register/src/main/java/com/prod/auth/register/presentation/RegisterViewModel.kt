package com.prod.auth.register.presentation

import androidx.core.util.PatternsCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.data.remote.runSafeCatching
import com.prod.data.remote.toUserError
import com.prod.domain.auth.usecase.RegisterUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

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
                confirmPasswordError = it.confirmPassword.isNotEmpty() &&
                        it.confirmPassword != password,
                generalError = null
            )
        }
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        _state.update {
            it.copy(
                confirmPassword = confirmPassword,
                confirmPasswordError = confirmPassword.isNotEmpty() &&
                        confirmPassword != it.password,
                generalError = null
            )
        }
    }

    fun register() {
        val current = _state.value
        if (current.isLoading) return

        val emailValid = current.email.isNotEmpty() &&
                isValidEmail(current.email)
        val passwordValid = current.password.isNotEmpty() &&
                isValidPassword(current.password)
        val confirmValid = current.confirmPassword.isNotEmpty() &&
                current.confirmPassword == current.password

        _state.update {
            it.copy(
                emailError = !emailValid,
                passwordError = !passwordValid,
                confirmPasswordError = !confirmValid
            )
        }

        if (!emailValid || !passwordValid || !confirmValid)
            return

        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true,
                    generalError = null
                )
            }

            runSafeCatching {
                registerUseCase(
                    email = current.email,
                    password = current.password
                )
            }.onSuccess {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isRegistered = true,
                        generalError = null
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        generalError = error.toUserError()
                    )
                }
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
