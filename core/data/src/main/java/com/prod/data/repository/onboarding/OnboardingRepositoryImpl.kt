package com.prod.data.repository.onboarding

import android.content.SharedPreferences
import androidx.core.content.edit
import com.prod.domain.onboarding.entity.OnboardingStep
import com.prod.domain.onboarding.repository.OnboardingRepository

class OnboardingRepositoryImpl(
    private val sharedPreferences: SharedPreferences
) : OnboardingRepository {

    override fun updateStep(step: OnboardingStep) {
        sharedPreferences.edit {
            putString(KEY_ONBOARDING_STEP, step.toString())
        }
    }

    override fun getStep(): OnboardingStep {
        val stepName = sharedPreferences.getString(KEY_ONBOARDING_STEP, null)
            ?: return OnboardingStep.FIRST
        return runCatching { OnboardingStep.valueOf(stepName) }
            .getOrDefault(OnboardingStep.FIRST)
    }

    companion object {
        private const val KEY_ONBOARDING_STEP = "onboarding_step"
    }
}