package com.prod.match.di

import com.prod.data.debug.DebugDataSourceResolver
import com.prod.data.debug.DebugLogger
import com.prod.data.debug.DebugPreferences
import com.prod.data.debug.DebugLogStore
import com.prod.data.debug.InMemoryDebugLogStore
import com.prod.data.debug.SharedPrefsDebugPreferences
import com.prod.data.debug.json.DebugJsonPresetManager
import com.prod.data.debug.json.DebugJsonPresetRepository
import com.prod.data.debug.mock.DebugMockDataStore
import com.prod.data.debug.mock.MockChatSocketRepository
import com.prod.data.debug.mock.MockConversationsRepository
import com.prod.data.debug.mock.MockInteractionsRepository
import com.prod.data.debug.mock.MockMatchesRepository
import com.prod.data.debug.mock.MockProfileRepository
import com.prod.data.debug.mock.MockRecommendationsRepository
import com.prod.data.debug.mock.MockSafetyRepository
import com.prod.data.debug.mock.MockStreakRepository
import com.prod.data.debug.switching.SwitchingChatSocketRepository
import com.prod.data.debug.switching.SwitchingConversationsRepository
import com.prod.data.debug.switching.SwitchingInteractionsRepository
import com.prod.data.debug.switching.SwitchingMatchesRepository
import com.prod.data.debug.switching.SwitchingProfileRepository
import com.prod.data.debug.switching.SwitchingRecommendationsRepository
import com.prod.data.debug.switching.SwitchingSafetyRepository
import com.prod.data.debug.switching.SwitchingStreakRepository
import com.prod.domain.chat.repository.ChatSocketRepository
import com.prod.domain.conversations.repository.ConversationsRepository
import com.prod.domain.interactions.repository.InteractionsRepository
import com.prod.domain.matches.repository.MatchesRepository
import com.prod.domain.profile.repository.ProfileRepository
import com.prod.domain.recommendations.repository.RecommendationsRepository
import com.prod.domain.safety.repository.SafetyRepository
import com.prod.domain.streak.repository.StreakRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val debugModule = module {
    single<DebugPreferences> { SharedPrefsDebugPreferences(get()) }
    singleOf(::InMemoryDebugLogStore) bind DebugLogStore::class
    singleOf(::DebugLogger)
    singleOf(::DebugDataSourceResolver)
    singleOf(::DebugJsonPresetRepository)
    singleOf(::DebugJsonPresetManager)

    singleOf(::DebugMockDataStore)
    singleOf(::MockProfileRepository)
    singleOf(::MockRecommendationsRepository)
    singleOf(::MockMatchesRepository)
    singleOf(::MockConversationsRepository)
    singleOf(::MockStreakRepository)
    singleOf(::MockInteractionsRepository)
    singleOf(::MockSafetyRepository)
    singleOf(::MockChatSocketRepository)

    singleOf(::SwitchingProfileRepository) bind ProfileRepository::class
    singleOf(::SwitchingRecommendationsRepository) bind RecommendationsRepository::class
    singleOf(::SwitchingMatchesRepository) bind MatchesRepository::class
    singleOf(::SwitchingConversationsRepository) bind ConversationsRepository::class
    singleOf(::SwitchingStreakRepository) bind StreakRepository::class
    singleOf(::SwitchingInteractionsRepository) bind InteractionsRepository::class
    singleOf(::SwitchingSafetyRepository) bind SafetyRepository::class
    singleOf(::SwitchingChatSocketRepository) bind ChatSocketRepository::class
}
