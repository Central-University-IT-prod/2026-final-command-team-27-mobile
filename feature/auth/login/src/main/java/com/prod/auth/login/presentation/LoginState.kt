package com.prod.auth.login.presentation

import com.prod.data.remote.UserError

data class LoginState(
    val email: String = "",
    val password: String = "",
    val emailError: Boolean = false,
    val passwordError: Boolean = false,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val onboardingComplete: Boolean = false,
    val generalError: UserError? = null
)
