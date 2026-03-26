package com.prod.domain.profile.usecase

import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.Profile
import com.prod.domain.profile.model.ProfileDraft
import com.prod.domain.profile.repository.ProfileRepository
import java.time.LocalDate
import kotlinx.datetime.LocalDate as KotlinLocalDate

class CompleteOnboardingUseCase(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(
        name: String,
        birthDate: LocalDate,
        gender: Gender,
        lookingFor: List<Gender>,
        bio: String? = null,
        lifestyleTags: List<String> = emptyList()
    ): Profile {
        return repository.completeOnboarding(
            draft = ProfileDraft(
                name = name,
                birthDate = KotlinLocalDate.parse(birthDate.toString()),
                gender = gender,
                lookingFor = lookingFor,
                bio = bio,
                lifestyleTags = lifestyleTags
            )
        )
    }
}
