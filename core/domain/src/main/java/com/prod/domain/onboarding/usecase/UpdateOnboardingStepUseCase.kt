package com.prod.domain.onboarding.usecase

import com.prod.domain.onboarding.entity.OnboardingStep
import com.prod.domain.onboarding.repository.OnboardingRepository

class UpdateOnboardingStepUseCase(
    private val repository: OnboardingRepository
) {
    operator fun invoke(step: OnboardingStep) {
        repository.updateStep(step)
    }
}