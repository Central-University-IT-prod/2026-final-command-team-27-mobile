package com.prod.domain.session.usecase

import com.prod.domain.auth.repository.AuthRepository
import com.prod.domain.session.model.AuthState
import com.prod.domain.session.repository.SessionRepository

class CheckAuthStateUseCase(
    private val sessionRepository: SessionRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): AuthState {
        if (!sessionRepository.isSessionValid()) {
            sessionRepository.clearSession()
            return AuthState.NotAuthenticated
        }

        return try {
            val profile = authRepository.getCurrentProfile()
            if (profile.onboardingComplete) AuthState.Authenticated
            else AuthState.ProfileSetupRequired
        } catch (_: Exception) {
            sessionRepository.clearSession()
            AuthState.NotAuthenticated
        }
    }
}
