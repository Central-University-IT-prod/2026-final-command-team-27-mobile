package com.prod.data.repository.streak

import com.prod.data.remote.generated.models.ProfileStreak
import com.prod.domain.streak.model.Streak

internal object StreakMapper {

    fun profileStreakToDomain(api: ProfileStreak): Streak = Streak(
        count = api.streak,
        completedToday = api.completedToday
    )
}
