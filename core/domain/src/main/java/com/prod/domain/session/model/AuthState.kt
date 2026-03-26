package com.prod.domain.session.model

sealed interface AuthState {
    data object Authenticated : AuthState
    data object ProfileSetupRequired : AuthState
    data object NotAuthenticated : AuthState
}
