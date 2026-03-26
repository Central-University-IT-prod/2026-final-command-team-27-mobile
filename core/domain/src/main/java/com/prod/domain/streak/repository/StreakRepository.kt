package com.prod.domain.streak.repository

import com.prod.domain.streak.model.Streak

interface StreakRepository {

    suspend fun getCurrentStreak(): Streak

    suspend fun incrementStreak(): Streak
}
