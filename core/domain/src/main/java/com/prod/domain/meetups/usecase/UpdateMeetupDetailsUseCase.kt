package com.prod.domain.meetups.usecase

import com.prod.domain.meetups.model.Meetup
import com.prod.domain.meetups.model.MeetupDetails
import com.prod.domain.meetups.repository.MeetupRepository
import kotlin.uuid.Uuid

class UpdateMeetupDetailsUseCase(
    private val repository: MeetupRepository
) {
    suspend operator fun invoke(matchId: Uuid, meetupId: Uuid, details: MeetupDetails): Meetup {
        return repository.updateMeetupDetails(matchId, meetupId, details)
    }
}
