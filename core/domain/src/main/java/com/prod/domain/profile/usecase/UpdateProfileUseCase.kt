package com.prod.domain.profile.usecase

import com.prod.domain.profile.model.Profile
import com.prod.domain.profile.model.ProfileChanges
import com.prod.domain.profile.repository.ProfileRepository

class UpdateProfileUseCase(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(changes: ProfileChanges): Profile {
        return repository.updateProfile(changes)
    }
}