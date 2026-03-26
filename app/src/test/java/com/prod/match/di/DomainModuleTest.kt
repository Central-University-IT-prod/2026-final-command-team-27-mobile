package com.prod.match.di

import com.prod.domain.auth.repository.AuthRepository
import com.prod.domain.chat.repository.ChatSocketRepository
import com.prod.domain.auth.usecase.GetCurrentProfileUseCase
import com.prod.domain.auth.usecase.LoginUseCase
import com.prod.domain.auth.usecase.RegisterUseCase
import com.prod.domain.conversations.repository.ConversationsRepository
import com.prod.domain.conversations.usecase.GetMessagesUseCase
import com.prod.domain.conversations.usecase.SendMessageUseCase
import com.prod.domain.health.repository.HealthRepository
import com.prod.domain.health.usecase.GetSystemHealthUseCase
import com.prod.domain.interactions.repository.InteractionsRepository
import com.prod.domain.interactions.usecase.ReactUseCase
import com.prod.domain.matches.repository.MatchesRepository
import com.prod.domain.matches.usecase.CloseMatchUseCase
import com.prod.domain.matches.usecase.GetMatchUseCase
import com.prod.domain.matches.usecase.GetMatchesUseCase
import com.prod.domain.onboarding.repository.OnboardingRepository
import com.prod.domain.onboarding.usecase.GetOnboardingStepUseCase
import com.prod.domain.onboarding.usecase.UpdateOnboardingStepUseCase
import com.prod.domain.profile.repository.ProfileRepository
import com.prod.domain.profile.usecase.CompleteOnboardingUseCase
import com.prod.domain.profile.usecase.GetTagsUseCase
import com.prod.domain.profile.usecase.UpdateProfileUseCase
import com.prod.domain.profile.usecase.UploadPhotoUseCase
import com.prod.domain.push.repository.PushTokenRepository
import com.prod.domain.recommendations.repository.RecommendationsRepository
import com.prod.domain.recommendations.usecase.GetRecommendationsUseCase
import com.prod.domain.safety.repository.SafetyRepository
import com.prod.domain.safety.usecase.BlockUserUseCase
import com.prod.domain.safety.usecase.ReportUserUseCase
import com.prod.domain.session.repository.SessionRepository
import com.prod.domain.session.usecase.CheckAuthStateUseCase
import com.prod.domain.session.usecase.IsAuthenticatedUseCase
import com.prod.domain.session.usecase.LogoutUseCase
import com.prod.domain.streak.repository.StreakRepository
import com.prod.domain.streak.usecase.GetStreakUseCase
import com.prod.domain.streak.usecase.IncrementStreakUseCase
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

class DomainModuleTest {

    private lateinit var koinApplication: KoinApplication

    @Before
    fun setUp() {
        stopKoin()
        koinApplication = startKoin {
            modules(
                module {
                    single<AuthRepository> { mockk(relaxed = true) }
                    single<ConversationsRepository> { mockk(relaxed = true) }
                    single<HealthRepository> { mockk(relaxed = true) }
                    single<InteractionsRepository> { mockk(relaxed = true) }
                    single<MatchesRepository> { mockk(relaxed = true) }
                    single<OnboardingRepository> { mockk(relaxed = true) }
                    single<ProfileRepository> { mockk(relaxed = true) }
                    single<PushTokenRepository> { mockk(relaxed = true) }
                    single<RecommendationsRepository> { mockk(relaxed = true) }
                    single<SafetyRepository> { mockk(relaxed = true) }
                    single<SessionRepository> { mockk(relaxed = true) }
                    single<StreakRepository> { mockk(relaxed = true) }
                    single<ChatSocketRepository> { mockk(relaxed = true) }
                },
                domainModule
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `can resolve GetOnboardingStepUseCase`() {
        assertNotNull(koinApplication.koin.get<GetOnboardingStepUseCase>())
    }

    @Test
    fun `can resolve UpdateOnboardingStepUseCase`() {
        assertNotNull(koinApplication.koin.get<UpdateOnboardingStepUseCase>())
    }

    @Test
    fun `can resolve GetCurrentProfileUseCase`() {
        assertNotNull(koinApplication.koin.get<GetCurrentProfileUseCase>())
    }

    @Test
    fun `can resolve LoginUseCase`() {
        assertNotNull(koinApplication.koin.get<LoginUseCase>())
    }

    @Test
    fun `can resolve RegisterUseCase`() {
        assertNotNull(koinApplication.koin.get<RegisterUseCase>())
    }

    @Test
    fun `can resolve GetMessagesUseCase`() {
        assertNotNull(koinApplication.koin.get<GetMessagesUseCase>())
    }

    @Test
    fun `can resolve SendMessageUseCase`() {
        assertNotNull(koinApplication.koin.get<SendMessageUseCase>())
    }

    @Test
    fun `can resolve GetSystemHealthUseCase`() {
        assertNotNull(koinApplication.koin.get<GetSystemHealthUseCase>())
    }

    @Test
    fun `can resolve ReactUseCase`() {
        assertNotNull(koinApplication.koin.get<ReactUseCase>())
    }

    @Test
    fun `can resolve CloseMatchUseCase`() {
        assertNotNull(koinApplication.koin.get<CloseMatchUseCase>())
    }

    @Test
    fun `can resolve GetMatchesUseCase`() {
        assertNotNull(koinApplication.koin.get<GetMatchesUseCase>())
    }

    @Test
    fun `can resolve GetMatchUseCase`() {
        assertNotNull(koinApplication.koin.get<GetMatchUseCase>())
    }

    @Test
    fun `can resolve CompleteOnboardingUseCase`() {
        assertNotNull(koinApplication.koin.get<CompleteOnboardingUseCase>())
    }

    @Test
    fun `can resolve GetTagsUseCase`() {
        assertNotNull(koinApplication.koin.get<GetTagsUseCase>())
    }

    @Test
    fun `can resolve UpdateProfileUseCase`() {
        assertNotNull(koinApplication.koin.get<UpdateProfileUseCase>())
    }

    @Test
    fun `can resolve UploadPhotoUseCase`() {
        assertNotNull(koinApplication.koin.get<UploadPhotoUseCase>())
    }

    @Test
    fun `can resolve GetRecommendationsUseCase`() {
        assertNotNull(koinApplication.koin.get<GetRecommendationsUseCase>())
    }

    @Test
    fun `can resolve BlockUserUseCase`() {
        assertNotNull(koinApplication.koin.get<BlockUserUseCase>())
    }

    @Test
    fun `can resolve ReportUserUseCase`() {
        assertNotNull(koinApplication.koin.get<ReportUserUseCase>())
    }

    @Test
    fun `can resolve CheckAuthStateUseCase`() {
        assertNotNull(koinApplication.koin.get<CheckAuthStateUseCase>())
    }

    @Test
    fun `can resolve LogoutUseCase`() {
        assertNotNull(koinApplication.koin.get<LogoutUseCase>())
    }

    @Test
    fun `can resolve IsAuthenticatedUseCase`() {
        assertNotNull(koinApplication.koin.get<IsAuthenticatedUseCase>())
    }

    @Test
    fun `can resolve GetStreakUseCase`() {
        assertNotNull(koinApplication.koin.get<GetStreakUseCase>())
    }

    @Test
    fun `can resolve IncrementStreakUseCase`() {
        assertNotNull(koinApplication.koin.get<IncrementStreakUseCase>())
    }
}
