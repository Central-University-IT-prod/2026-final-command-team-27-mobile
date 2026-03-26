package com.prod.domain.profile.usecase

import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.repository.ProfileRepository

class GetTagsUseCase(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(): List<LifestyleTag> {
        return repository.getAvailableTags()
    }
}
