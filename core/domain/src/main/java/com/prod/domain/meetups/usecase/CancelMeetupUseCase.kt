package com.prod.domain.meetups.usecase

import com.prod.domain.meetups.model.Meetup
import com.prod.domain.meetups.repository.MeetupRepository
import kotlin.uuid.Uuid

class CancelMeetupUseCase(
    private val repository: MeetupRepository
) {
    suspend operator fun invoke(matchId: Uuid, meetupId: Uuid): Meetup {
        return repository.cancelMeetup(matchId, meetupId)
    }
}
