package com.prod.onboarding.presentation

import com.prod.domain.onboarding.entity.OnboardingStep
import com.prod.domain.onboarding.usecase.GetOnboardingStepUseCase
import com.prod.domain.onboarding.usecase.UpdateOnboardingStepUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class OnboardingViewModelTest {

    private val getOnboardingStepUseCase = mockk<GetOnboardingStepUseCase>()
    private val updateOnboardingStepUseCase = mockk<UpdateOnboardingStepUseCase>(relaxed = true)

    private lateinit var viewModel: OnboardingViewModel

    @Before
    fun setUp() {
        every { getOnboardingStepUseCase.invoke() } returns OnboardingStep.FIRST
        viewModel = OnboardingViewModel(
            getOnboardingStepUseCase = getOnboardingStepUseCase,
            updateOnboardingStepUseCase = updateOnboardingStepUseCase
        )
    }

    @Test
    fun `init loads saved onboarding step`() {
        verify(exactly = 1) { getOnboardingStepUseCase.invoke() }
        assertEquals(OnboardingStep.FIRST, viewModel.state.value)
    }

    @Test
    fun `next moves through onboarding steps and updates repository`() {
        viewModel.next()
        assertEquals(OnboardingStep.SECOND, viewModel.state.value)
        verify { updateOnboardingStepUseCase.invoke(OnboardingStep.SECOND) }

        viewModel.next()
        assertEquals(OnboardingStep.THIRD, viewModel.state.value)
        verify { updateOnboardingStepUseCase.invoke(OnboardingStep.THIRD) }

        viewModel.next()
        assertEquals(OnboardingStep.COMPLETED, viewModel.state.value)
        verify { updateOnboardingStepUseCase.invoke(OnboardingStep.COMPLETED) }
    }

    @Test
    fun `next on completed step does not update state again`() {
        every { getOnboardingStepUseCase.invoke() } returns OnboardingStep.COMPLETED
        viewModel = OnboardingViewModel(getOnboardingStepUseCase, updateOnboardingStepUseCase)

        viewModel.next()

        assertEquals(OnboardingStep.COMPLETED, viewModel.state.value)
        verify(exactly = 0) { updateOnboardingStepUseCase.invoke(any()) }
    }

    @Test
    fun `back moves to previous step and updates repository`() {
        every { getOnboardingStepUseCase.invoke() } returns OnboardingStep.THIRD
        viewModel = OnboardingViewModel(getOnboardingStepUseCase, updateOnboardingStepUseCase)

        viewModel.back()

        assertEquals(OnboardingStep.SECOND, viewModel.state.value)
        verify { updateOnboardingStepUseCase.invoke(OnboardingStep.SECOND) }
    }

    @Test
    fun `back on first step does not update state`() {
        viewModel.back()

        assertEquals(OnboardingStep.FIRST, viewModel.state.value)
        verify(exactly = 0) { updateOnboardingStepUseCase.invoke(any()) }
    }

    @Test
    fun `skip moves to completed step and updates repository`() {
        viewModel.skip()

        assertEquals(OnboardingStep.COMPLETED, viewModel.state.value)
        verify(exactly = 1) { updateOnboardingStepUseCase.invoke(OnboardingStep.COMPLETED) }
    }
}
