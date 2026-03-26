package com.prod.domain.onboarding.usecase

import com.prod.domain.onboarding.entity.OnboardingStep
import com.prod.domain.onboarding.repository.OnboardingRepository

class GetOnboardingStepUseCase(
    private val repository: OnboardingRepository
) {
    operator fun invoke(): OnboardingStep {
        return repository.getStep()
    }
}