package com.prod.matching.di

import com.prod.domain.interactions.usecase.ReactUseCase
import com.prod.domain.profile.repository.ProfileRepository
import com.prod.domain.recommendations.usecase.GetRecommendationsUseCase
import com.prod.domain.safety.usecase.ReportUserUseCase
import com.prod.domain.streak.usecase.GetStreakUseCase
import com.prod.domain.streak.usecase.IncrementStreakUseCase
import com.prod.matching.presentation.MatchingViewModel
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

class MatchingModuleTest {

    private lateinit var koinApplication: KoinApplication

    @Before
    fun setUp() {
        stopKoin()
        koinApplication = startKoin {
            modules(
                module {
                    single { mockk<GetRecommendationsUseCase>(relaxed = true) }
                    single { mockk<ReactUseCase>(relaxed = true) }
                    single { mockk<ReportUserUseCase>(relaxed = true) }
                    single { mockk<GetStreakUseCase>(relaxed = true) }
                    single { mockk<IncrementStreakUseCase>(relaxed = true) }
                    single { mockk<ProfileRepository>(relaxed = true) }
                },
                matchingModule
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `can resolve MatchingViewModel`() {
        val viewModel = koinApplication.koin.get<MatchingViewModel>()

        assertNotNull(viewModel)
    }
}
