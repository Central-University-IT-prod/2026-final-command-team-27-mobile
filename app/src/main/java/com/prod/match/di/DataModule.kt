package com.prod.match.di

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import com.prod.data.local.database.AppDatabase
import com.prod.data.profile.AndroidPhotoUploadSourceResolver
import com.prod.data.repository.auth.AuthRepositoryImpl
import com.prod.data.socket.ChatSocketRepositoryImpl
import com.prod.data.repository.conversations.ConversationsRepositoryImpl
import com.prod.data.repository.conversations.OutgoingMessageRepositoryImpl
import com.prod.data.repository.health.HealthRepositoryImpl
import com.prod.data.repository.interactions.InteractionsRepositoryImpl
import com.prod.data.repository.matches.MatchesRepositoryImpl
import com.prod.data.repository.onboarding.OnboardingRepositoryImpl
import com.prod.data.repository.profile.ProfileRepositoryImpl
import com.prod.data.repository.push.PushTokenLocalStore
import com.prod.data.repository.push.PushTokenRepositoryImpl
import com.prod.data.repository.recommendations.RecommendationsRepositoryImpl
import com.prod.data.repository.safety.SafetyRepositoryImpl
import com.prod.data.repository.session.SessionRepositoryImpl
import com.prod.data.repository.cashback.CashbackRepositoryImpl
import com.prod.data.repository.meetups.MeetupRepositoryImpl
import com.prod.data.repository.streak.StreakRepositoryImpl
import com.prod.domain.auth.repository.AuthRepository
import com.prod.domain.cashback.repository.CashbackRepository
import com.prod.domain.conversations.repository.OutgoingMessageRepository
import com.prod.domain.meetups.repository.MeetupRepository
import com.prod.domain.health.repository.HealthRepository
import com.prod.domain.onboarding.repository.OnboardingRepository
import com.prod.domain.profile.service.PhotoUploadSourceResolver
import com.prod.domain.push.repository.PushTokenRepository
import com.prod.domain.session.repository.SessionRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

private const val PREFS_NAME = "match_prefs"
private const val DB_NAME = "match_db"

val dataModule = module {
    single<SharedPreferences> {
        get<Context>().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    single {
        Room.databaseBuilder(get<Context>(), AppDatabase::class.java, DB_NAME)
            .fallbackToDestructiveMigration()
            .build()
    }

    single { get<AppDatabase>().matchDao() }

    single { get<AppDatabase>().messageDao() }

    single { get<AppDatabase>().outgoingMessageDao() }

    singleOf(::AndroidPhotoUploadSourceResolver) bind PhotoUploadSourceResolver::class

    singleOf(::OnboardingRepositoryImpl) bind OnboardingRepository::class

    singleOf(::AuthRepositoryImpl) bind AuthRepository::class
    singleOf(::SessionRepositoryImpl) bind SessionRepository::class
    singleOf(::PushTokenLocalStore)
    singleOf(::PushTokenRepositoryImpl) bind PushTokenRepository::class

    singleOf(::ConversationsRepositoryImpl)
    singleOf(::OutgoingMessageRepositoryImpl) bind OutgoingMessageRepository::class
    singleOf(::ChatSocketRepositoryImpl)

    singleOf(::HealthRepositoryImpl) bind HealthRepository::class

    singleOf(::InteractionsRepositoryImpl)

    singleOf(::MatchesRepositoryImpl)

    singleOf(::ProfileRepositoryImpl)

    singleOf(::RecommendationsRepositoryImpl)

    singleOf(::SafetyRepositoryImpl)

    singleOf(::StreakRepositoryImpl)

    singleOf(::CashbackRepositoryImpl) bind CashbackRepository::class

    singleOf(::MeetupRepositoryImpl) bind MeetupRepository::class
}
