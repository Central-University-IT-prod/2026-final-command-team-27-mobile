package com.prod.auth.register.presentation

import com.prod.data.remote.UserError

data class RegisterState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val emailError: Boolean = false,
    val passwordError: Boolean = false,
    val confirmPasswordError: Boolean = false,
    val isLoading: Boolean = false,
    val isRegistered: Boolean = false,
    val generalError: UserError? = null
)
