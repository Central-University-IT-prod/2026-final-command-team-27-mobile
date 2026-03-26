package com.prod.data.debug.mock

import com.prod.domain.streak.model.Streak
import com.prod.domain.streak.repository.StreakRepository

class MockStreakRepository(
    private val store: DebugMockDataStore
) : StreakRepository {
    override suspend fun getCurrentStreak(): Streak = store.getStreak()

    override suspend fun incrementStreak(): Streak = store.incrementStreak()
}
