package com.prod.onboarding.di

import com.prod.domain.onboarding.usecase.GetOnboardingStepUseCase
import com.prod.domain.onboarding.usecase.UpdateOnboardingStepUseCase
import com.prod.onboarding.presentation.OnboardingViewModel
import io.mockk.every
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

class OnboardingModuleTest {

    private lateinit var koinApplication: KoinApplication

    @Before
    fun setUp() {
        stopKoin()

        val getOnboardingStepUseCase = mockk<GetOnboardingStepUseCase>()
        every { getOnboardingStepUseCase.invoke() } returns com.prod.domain.onboarding.entity.OnboardingStep.FIRST

        koinApplication = startKoin {
            modules(
                module {
                    single { getOnboardingStepUseCase }
                    single { mockk<UpdateOnboardingStepUseCase>(relaxed = true) }
                },
                onboardingModule
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `can resolve OnboardingViewModel`() {
        val viewModel = koinApplication.koin.get<OnboardingViewModel>()

        assertNotNull(viewModel)
    }
}
