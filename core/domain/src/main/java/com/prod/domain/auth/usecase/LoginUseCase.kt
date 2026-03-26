package com.prod.domain.auth.usecase

import com.prod.domain.auth.model.Credentials
import com.prod.domain.auth.model.Session
import com.prod.domain.auth.repository.AuthRepository

class LoginUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Session {
        return repository.login(
            credentials = Credentials(
                email = email,
                password = password
            )
        )
    }
}