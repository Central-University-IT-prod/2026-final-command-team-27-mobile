package com.prod.domain.meetups.usecase

import com.prod.domain.meetups.model.Meetup
import com.prod.domain.meetups.repository.MeetupRepository
import kotlin.uuid.Uuid

class RespondToMeetupUseCase(
    private val repository: MeetupRepository
) {
    suspend operator fun invoke(matchId: Uuid, meetupId: Uuid, accept: Boolean): Meetup {
        return repository.respondToMeetup(matchId, meetupId, accept)
    }
}
