package com.prod.domain.streak.usecase

import com.prod.domain.streak.model.Streak
import com.prod.domain.streak.repository.StreakRepository

class IncrementStreakUseCase(
    private val repository: StreakRepository
) {
    suspend operator fun invoke(): Streak {
        return repository.incrementStreak()
    }
}
