package com.prod.domain.onboarding.repository

import com.prod.domain.onboarding.entity.OnboardingStep

interface OnboardingRepository {

    fun updateStep(step: OnboardingStep)

    fun getStep(): OnboardingStep
}