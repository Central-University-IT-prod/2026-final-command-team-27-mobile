package com.prod.domain.auth.usecase

import com.prod.domain.auth.repository.AuthRepository
import com.prod.domain.profile.model.Profile

class GetCurrentProfileUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): Profile {
        return repository.getCurrentProfile()
    }
}