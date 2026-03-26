package com.prod.match.di

import android.content.Context
import android.content.SharedPreferences
import com.prod.data.debug.DebugLogger
import com.prod.data.local.database.AppDatabase
import com.prod.data.local.dao.MatchDao
import com.prod.data.local.dao.MessageDao
import com.prod.data.local.dao.OutgoingMessageDao
import com.prod.data.profile.AndroidPhotoUploadSourceResolver
import com.prod.data.repository.auth.AuthRepositoryImpl
import com.prod.data.repository.conversations.ConversationsRepositoryImpl
import com.prod.data.repository.conversations.OutgoingMessageRepositoryImpl
import com.prod.data.repository.health.HealthRepositoryImpl
import com.prod.data.repository.interactions.InteractionsRepositoryImpl
import com.prod.data.repository.matches.MatchesRepositoryImpl
import com.prod.data.repository.onboarding.OnboardingRepositoryImpl
import com.prod.data.repository.profile.ProfileRepositoryImpl
import com.prod.data.repository.recommendations.RecommendationsRepositoryImpl
import com.prod.data.repository.safety.SafetyRepositoryImpl
import com.prod.data.repository.session.SessionRepositoryImpl
import com.prod.data.repository.streak.StreakRepositoryImpl
import com.prod.domain.profile.service.PhotoUploadSourceResolver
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

class DataModuleTest {

    private lateinit var koinApplication: KoinApplication

    @Before
    fun setUp() {
        stopKoin()

        val context = mockk<Context>()
        val sharedPreferences = mockk<SharedPreferences>(relaxed = true)
        every {
            context.getSharedPreferences(any(), any())
        } returns sharedPreferences

        val mockDatabase = mockk<AppDatabase>(relaxed = true)

        koinApplication = startKoin {
            modules(
                module {
                    single<Context> { context }
                    single<DebugLogger> { mockk(relaxed = true) }
                },
                networkModule,
                dataModule,
                module {
                    single<AppDatabase> { mockDatabase }
                    single<MatchDao> { mockk(relaxed = true) }
                    single<MessageDao> { mockk(relaxed = true) }
                    single<OutgoingMessageDao> { mockk(relaxed = true) }
                }
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `can resolve SharedPreferences`() {
        assertNotNull(koinApplication.koin.get<SharedPreferences>())
    }

    @Test
    fun `can resolve PhotoUploadSourceResolver`() {
        assertNotNull(koinApplication.koin.get<PhotoUploadSourceResolver>())
        assertNotNull(koinApplication.koin.get<AndroidPhotoUploadSourceResolver>())
    }

    @Test
    fun `can resolve OnboardingRepositoryImpl`() {
        assertNotNull(koinApplication.koin.get<OnboardingRepositoryImpl>())
    }

    @Test
    fun `can resolve AuthRepositoryImpl`() {
        assertNotNull(koinApplication.koin.get<AuthRepositoryImpl>())
    }

    @Test
    fun `can resolve ConversationsRepositoryImpl`() {
        assertNotNull(koinApplication.koin.get<ConversationsRepositoryImpl>())
    }

    @Test
    fun `can resolve OutgoingMessageRepositoryImpl`() {
        assertNotNull(koinApplication.koin.get<OutgoingMessageRepositoryImpl>())
    }

    @Test
    fun `can resolve HealthRepositoryImpl`() {
        assertNotNull(koinApplication.koin.get<HealthRepositoryImpl>())
    }

    @Test
    fun `can resolve InteractionsRepositoryImpl`() {
        assertNotNull(koinApplication.koin.get<InteractionsRepositoryImpl>())
    }

    @Test
    fun `can resolve MatchesRepositoryImpl`() {
        assertNotNull(koinApplication.koin.get<MatchesRepositoryImpl>())
    }

    @Test
    fun `can resolve ProfileRepositoryImpl`() {
        assertNotNull(koinApplication.koin.get<ProfileRepositoryImpl>())
    }

    @Test
    fun `can resolve RecommendationsRepositoryImpl`() {
        assertNotNull(koinApplication.koin.get<RecommendationsRepositoryImpl>())
    }

    @Test
    fun `can resolve SafetyRepositoryImpl`() {
        assertNotNull(koinApplication.koin.get<SafetyRepositoryImpl>())
    }

    @Test
    fun `can resolve SessionRepositoryImpl`() {
        assertNotNull(koinApplication.koin.get<SessionRepositoryImpl>())
    }

    @Test
    fun `can resolve StreakRepositoryImpl`() {
        assertNotNull(koinApplication.koin.get<StreakRepositoryImpl>())
    }
}
