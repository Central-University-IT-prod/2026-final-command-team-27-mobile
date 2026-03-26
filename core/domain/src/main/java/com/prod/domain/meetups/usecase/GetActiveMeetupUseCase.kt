package com.prod.domain.meetups.usecase

import com.prod.domain.meetups.model.Meetup
import com.prod.domain.meetups.repository.MeetupRepository
import kotlin.uuid.Uuid

class GetActiveMeetupUseCase(
    private val repository: MeetupRepository
) {
    suspend operator fun invoke(matchId: Uuid): Meetup? {
        return repository.getActiveMeetup(matchId)
    }
}
