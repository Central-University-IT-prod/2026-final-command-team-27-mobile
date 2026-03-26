package com.prod.match.di

import android.content.SharedPreferences
import com.prod.data.debug.DebugLogger
import com.prod.data.remote.TokenStorage
import com.prod.data.remote.generated.apis.AuthApi
import com.prod.data.remote.generated.apis.ConversationsApi
import com.prod.data.remote.generated.apis.HealthApi
import com.prod.data.remote.generated.apis.InteractionsApi
import com.prod.data.remote.generated.apis.MatchesApi
import com.prod.data.remote.generated.apis.ProfileApi
import com.prod.data.remote.generated.apis.RecommendationsApi
import com.prod.data.remote.generated.apis.SafetyApi
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

class NetworkModuleTest {

    private lateinit var koinApplication: KoinApplication

    @Before
    fun setUp() {
        stopKoin()
        koinApplication = startKoin {
            modules(
                module {
                    single<SharedPreferences> { mockk(relaxed = true) }
                    single<DebugLogger> { mockk(relaxed = true) }
                },
                networkModule
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `can resolve TokenStorage`() {
        assertNotNull(koinApplication.koin.get<TokenStorage>())
    }

    @Test
    fun `can resolve AuthApi`() {
        assertNotNull(koinApplication.koin.get<AuthApi>())
    }

    @Test
    fun `can resolve ProfileApi`() {
        assertNotNull(koinApplication.koin.get<ProfileApi>())
    }

    @Test
    fun `can resolve RecommendationsApi`() {
        assertNotNull(koinApplication.koin.get<RecommendationsApi>())
    }

    @Test
    fun `can resolve InteractionsApi`() {
        assertNotNull(koinApplication.koin.get<InteractionsApi>())
    }

    @Test
    fun `can resolve MatchesApi`() {
        assertNotNull(koinApplication.koin.get<MatchesApi>())
    }

    @Test
    fun `can resolve ConversationsApi`() {
        assertNotNull(koinApplication.koin.get<ConversationsApi>())
    }

    @Test
    fun `can resolve SafetyApi`() {
        assertNotNull(koinApplication.koin.get<SafetyApi>())
    }

    @Test
    fun `can resolve HealthApi`() {
        assertNotNull(koinApplication.koin.get<HealthApi>())
    }
}
