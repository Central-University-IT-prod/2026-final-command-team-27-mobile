package com.prod.onboarding.presentation

import androidx.lifecycle.ViewModel
import com.prod.data.remote.runSafeCatching
import com.prod.domain.onboarding.entity.OnboardingStep
import com.prod.domain.onboarding.usecase.GetOnboardingStepUseCase
import com.prod.domain.onboarding.usecase.UpdateOnboardingStepUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OnboardingViewModel(
    private val getOnboardingStepUseCase: GetOnboardingStepUseCase,
    private val updateOnboardingStepUseCase: UpdateOnboardingStepUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(OnboardingStep.FIRST)
    val state: StateFlow<OnboardingStep> = _state.asStateFlow()

    init {
        load()
    }

    fun next() {
        val nextStep = when (_state.value) {
            OnboardingStep.FIRST -> OnboardingStep.SECOND
            OnboardingStep.SECOND -> OnboardingStep.THIRD
            OnboardingStep.THIRD -> OnboardingStep.COMPLETED
            OnboardingStep.COMPLETED -> return
        }
        update(nextStep)
    }

    fun back() {
        val prevStep = when (_state.value) {
            OnboardingStep.FIRST -> return
            OnboardingStep.SECOND -> OnboardingStep.FIRST
            OnboardingStep.THIRD -> OnboardingStep.SECOND
            OnboardingStep.COMPLETED -> OnboardingStep.THIRD
        }
        update(prevStep)
    }

    fun skip() = update(OnboardingStep.COMPLETED)

    private fun update(step: OnboardingStep) {
        runSafeCatching { updateOnboardingStepUseCase(step) }
        _state.value = step
    }

    private fun load() {
        _state.value = runSafeCatching { getOnboardingStepUseCase() }
            .getOrDefault(OnboardingStep.FIRST)
    }
}