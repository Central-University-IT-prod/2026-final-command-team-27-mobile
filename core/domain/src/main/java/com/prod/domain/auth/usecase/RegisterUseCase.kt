package com.prod.domain.auth.usecase

import com.prod.domain.auth.model.Registration
import com.prod.domain.auth.model.Session
import com.prod.domain.auth.repository.AuthRepository

class RegisterUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Session {
        return repository.register(
            registration = Registration(
                email = email,
                password = password
            )
        )
    }
}