@file:OptIn(ExperimentalUuidApi::class)

package com.prod.match.di

import android.content.Context
import android.content.SharedPreferences
import com.prod.data.profile.AndroidPhotoUploadSourceResolver
import com.prod.data.remote.TokenStorage
import com.prod.data.repository.onboarding.OnboardingRepositoryImpl
import com.prod.domain.auth.model.Credentials
import com.prod.domain.auth.model.Registration
import com.prod.domain.auth.model.Session
import com.prod.domain.auth.repository.AuthRepository
import com.prod.domain.onboarding.repository.OnboardingRepository
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.model.Profile
import com.prod.domain.profile.model.ProfileChanges
import com.prod.domain.profile.model.ProfileDraft
import com.prod.domain.profile.model.ProfilePhoto
import com.prod.domain.profile.repository.ProfileRepository
import com.prod.domain.profile.service.PhotoUploadSourceResolver
import com.prod.domain.session.repository.SessionRepository
import com.prod.domain.streak.model.Streak
import com.prod.domain.streak.repository.StreakRepository
import kotlinx.coroutines.delay
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

private const val PREFS_NAME = "match_prefs"
private const val MOCK_DELAY_MS = 500L

val mockDataModule = module {

    single<SharedPreferences> {
        get<Context>().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    singleOf(::AndroidPhotoUploadSourceResolver) bind PhotoUploadSourceResolver::class

    singleOf(::OnboardingRepositoryImpl) bind OnboardingRepository::class

    single<AuthRepository> {
        val tokenStorage = get<TokenStorage>()

        object : AuthRepository {

            override suspend fun login(credentials: Credentials): Session {
                delay(MOCK_DELAY_MS)
                return Session(
                    token = "mock-token-${Uuid.random()}",
                    userId = Uuid.random(),
                    onboardingComplete = false
                ).also { session ->
                    tokenStorage.saveSession(session.token, session.userId)
                }
            }

            override suspend fun register(registration: Registration): Session {
                delay(MOCK_DELAY_MS)
                return Session(
                    token = "mock-token-${Uuid.random()}",
                    userId = Uuid.random(),
                    onboardingComplete = false
                ).also { session ->
                    tokenStorage.saveSession(session.token, session.userId)
                }
            }

            override suspend fun getCurrentProfile(): Profile {
                return mockProfile()
            }
        }
    }

    single<ProfileRepository> {
        object : ProfileRepository {
            override suspend fun getMyProfile(): Profile {
                delay(MOCK_DELAY_MS)
                return mockProfile()
            }

            override suspend fun completeOnboarding(draft: ProfileDraft): Profile {
                delay(MOCK_DELAY_MS)
                return mockProfile(
                    name = draft.name,
                    birthDate = draft.birthDate,
                    gender = draft.gender,
                    lookingFor = draft.lookingFor,
                    bio = draft.bio,
                    onboardingComplete = true
                )
            }

            override suspend fun updateProfile(changes: ProfileChanges): Profile {
                delay(MOCK_DELAY_MS)
                return mockProfile(
                    name = changes.name ?: "Тест",
                    bio = changes.bio
                )
            }

            override suspend fun uploadPhoto(
                photoBytes: ByteArray,
                fileName: String,
                contentType: String?
            ): ProfilePhoto {
                delay(MOCK_DELAY_MS)
                return ProfilePhoto(url = "https://mock.cdn/photos/$fileName")
            }

            override suspend fun getAvailableTags(): List<LifestyleTag> {
                delay(MOCK_DELAY_MS)
                return listOf(
                    LifestyleTag("sport", "Спорт", "⚽"),
                    LifestyleTag("music", "Музыка", "🎵"),
                    LifestyleTag("travel", "Путешествия", "✈️"),
                )
            }
        }
    }

    single<SessionRepository> {
        val tokenStorage = get<TokenStorage>()

        object : SessionRepository {
            override fun getToken(): String? = tokenStorage.getToken()
            override fun getCurrentUserId(): Uuid? = tokenStorage.getUserId()
            override fun isSessionValid(): Boolean = tokenStorage.getToken() != null
            override fun isAuthenticated(): Boolean = tokenStorage.getToken() != null
            override fun clearSession() = tokenStorage.clearSession()
        }
    }

    single<StreakRepository> {
        object : StreakRepository {
            private var currentStreak = 3

            override suspend fun getCurrentStreak(): Streak {
                delay(MOCK_DELAY_MS)
                return Streak(count = currentStreak, completedToday = false)
            }

            override suspend fun incrementStreak(): Streak {
                delay(MOCK_DELAY_MS)
                currentStreak++
                return Streak(count = currentStreak, completedToday = true)
            }
        }
    }
}

private fun mockProfile(
    name: String = "Тест",
    birthDate: LocalDate = LocalDate(2000, 1, 1),
    gender: Gender = Gender.MALE,
    lookingFor: List<Gender> = listOf(Gender.FEMALE),
    bio: String? = "Тестовый профиль",
    onboardingComplete: Boolean = false
): Profile = Profile(
    id = Uuid.random(),
    email = "mock@test.com",
    name = name,
    birthDate = birthDate,
    gender = gender,
    lookingFor = lookingFor,
    streak = 0,
    onboardingComplete = onboardingComplete,
    createdAt = Instant.fromEpochMilliseconds(System.currentTimeMillis()),
    age = 24,
    bio = bio,
    photoUrl = null,
)
