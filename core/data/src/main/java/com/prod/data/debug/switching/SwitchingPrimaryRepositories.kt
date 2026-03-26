package com.prod.data.debug.switching

import com.prod.data.debug.DebugDataSourceResolver
import com.prod.data.debug.DebugLogger
import com.prod.data.debug.json.DebugJsonPresetManager
import com.prod.data.debug.model.DebugDomain
import com.prod.data.debug.model.DebugLogLevel
import com.prod.data.debug.mock.MockProfileRepository
import com.prod.data.debug.mock.MockRecommendationsRepository
import com.prod.data.debug.mock.MockStreakRepository
import com.prod.data.repository.profile.ProfileRepositoryImpl
import com.prod.data.repository.recommendations.RecommendationsRepositoryImpl
import com.prod.data.repository.streak.StreakRepositoryImpl
import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.model.Profile
import com.prod.domain.profile.model.ProfileChanges
import com.prod.domain.profile.model.ProfileDraft
import com.prod.domain.profile.model.ProfilePhoto
import com.prod.domain.profile.repository.ProfileRepository
import com.prod.domain.recommendations.model.RecommendationFeed
import com.prod.domain.recommendations.repository.RecommendationsRepository
import com.prod.domain.streak.model.Streak
import com.prod.domain.streak.repository.StreakRepository

class SwitchingProfileRepository(
    private val liveRepository: ProfileRepositoryImpl,
    private val mockRepository: MockProfileRepository,
    private val resolver: DebugDataSourceResolver,
    private val logger: DebugLogger,
    private val jsonPresetManager: DebugJsonPresetManager
) : ProfileRepository {
    override suspend fun getMyProfile(): Profile = delegate(
        action = "Загружен профиль из mock store"
    ) { it.getMyProfile() }

    override suspend fun completeOnboarding(draft: ProfileDraft): Profile = delegate(
        action = "Онбординг профиля завершён на mock source"
    ) { it.completeOnboarding(draft) }

    override suspend fun updateProfile(changes: ProfileChanges): Profile = delegate(
        action = "Профиль обновлён через mock source"
    ) { it.updateProfile(changes) }

    override suspend fun uploadPhoto(
        photoBytes: ByteArray,
        fileName: String,
        contentType: String?
    ): ProfilePhoto = delegate(
        action = "Фото профиля обновлено через mock source"
    ) { it.uploadPhoto(photoBytes, fileName, contentType) }

    override suspend fun getAvailableTags(): List<LifestyleTag> = delegate(
        action = "Теги профиля загружены из mock source"
    ) { it.getAvailableTags() }

    private suspend fun <T> delegate(
        action: String,
        block: suspend (ProfileRepository) -> T
    ): T {
        val repository = if (resolver.isMockEnabled(DebugDomain.PROFILE)) {
            logger.client(
                title = "Mock Profile",
                message = action,
                source = "SwitchingProfileRepository",
                level = DebugLogLevel.SUCCESS,
                isMock = true
            )
            mockRepository
        } else if (resolver.isJsonPresetEnabled(DebugDomain.PROFILE) &&
            jsonPresetManager.ensurePresetApplied(
                domain = DebugDomain.PROFILE,
                presetId = resolver.presetIdFor(DebugDomain.PROFILE)
            )
        ) {
            logger.client(
                title = "JSON Profile",
                message = "Профиль отдан из JSON-пресета",
                source = "SwitchingProfileRepository",
                level = DebugLogLevel.SUCCESS,
                isMock = true
            )
            mockRepository
        } else {
            liveRepository
        }
        return block(repository)
    }
}

class SwitchingRecommendationsRepository(
    private val liveRepository: RecommendationsRepositoryImpl,
    private val mockRepository: MockRecommendationsRepository,
    private val resolver: DebugDataSourceResolver,
    private val logger: DebugLogger,
    private val jsonPresetManager: DebugJsonPresetManager
) : RecommendationsRepository {
    override suspend fun getRecommendations(limit: Int?): RecommendationFeed {
        return if (resolver.isMockEnabled(DebugDomain.MATCHING)) {
            logger.client(
                title = "Mock Matching",
                message = "Рекомендации отданы из локального mock source",
                source = "SwitchingRecommendationsRepository",
                level = DebugLogLevel.SUCCESS,
                isMock = true
            )
            mockRepository.getRecommendations(limit)
        } else if (resolver.isJsonPresetEnabled(DebugDomain.MATCHING) &&
            jsonPresetManager.ensurePresetApplied(
                domain = DebugDomain.MATCHING,
                presetId = resolver.presetIdFor(DebugDomain.MATCHING)
            )
        ) {
            logger.client(
                title = "JSON Matching",
                message = "Рекомендации отданы из JSON-пресета",
                source = "SwitchingRecommendationsRepository",
                level = DebugLogLevel.SUCCESS,
                isMock = true
            )
            mockRepository.getRecommendations(limit)
        } else {
            liveRepository.getRecommendations(limit)
        }
    }
}

class SwitchingStreakRepository(
    private val liveRepository: StreakRepositoryImpl,
    private val mockRepository: MockStreakRepository,
    private val resolver: DebugDataSourceResolver,
    private val logger: DebugLogger,
    private val jsonPresetManager: DebugJsonPresetManager
) : StreakRepository {
    override suspend fun getCurrentStreak(): Streak {
        return if (resolver.isMockEnabled(DebugDomain.STREAK)) {
            logger.client(
                title = "Mock Streak",
                message = "Текущий стрик загружен из mock source",
                source = "SwitchingStreakRepository",
                level = DebugLogLevel.SUCCESS,
                isMock = true
            )
            mockRepository.getCurrentStreak()
        } else if (resolver.isJsonPresetEnabled(DebugDomain.STREAK) &&
            jsonPresetManager.ensurePresetApplied(
                domain = DebugDomain.STREAK,
                presetId = resolver.presetIdFor(DebugDomain.STREAK)
            )
        ) {
            logger.client(
                title = "JSON Streak",
                message = "Стрик загружен из JSON-пресета",
                source = "SwitchingStreakRepository",
                level = DebugLogLevel.SUCCESS,
                isMock = true
            )
            mockRepository.getCurrentStreak()
        } else {
            liveRepository.getCurrentStreak()
        }
    }

    override suspend fun incrementStreak(): Streak {
        return if (resolver.isMockEnabled(DebugDomain.STREAK)) {
            logger.client(
                title = "Mock Streak",
                message = "Инкремент стрика выполнен локально",
                source = "SwitchingStreakRepository",
                level = DebugLogLevel.SUCCESS,
                isMock = true
            )
            mockRepository.incrementStreak()
        } else if (resolver.isJsonPresetEnabled(DebugDomain.STREAK) &&
            jsonPresetManager.ensurePresetApplied(
                domain = DebugDomain.STREAK,
                presetId = resolver.presetIdFor(DebugDomain.STREAK)
            )
        ) {
            logger.client(
                title = "JSON Streak",
                message = "Инкремент стрика выполнен поверх JSON-пресета",
                source = "SwitchingStreakRepository",
                level = DebugLogLevel.SUCCESS,
                isMock = true
            )
            mockRepository.incrementStreak()
        } else {
            liveRepository.incrementStreak()
        }
    }
}
