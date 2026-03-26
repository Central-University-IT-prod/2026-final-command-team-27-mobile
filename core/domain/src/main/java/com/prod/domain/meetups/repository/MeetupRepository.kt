package com.prod.domain.meetups.repository

import com.prod.domain.meetups.model.Meetup
import com.prod.domain.meetups.model.MeetupDetails
import kotlin.uuid.Uuid

interface MeetupRepository {
    suspend fun createMeetup(matchId: Uuid): Meetup
    suspend fun getActiveMeetup(matchId: Uuid): Meetup?
    suspend fun respondToMeetup(matchId: Uuid, meetupId: Uuid, accept: Boolean): Meetup
    suspend fun updateMeetupDetails(matchId: Uuid, meetupId: Uuid, details: MeetupDetails): Meetup
    suspend fun cancelMeetup(matchId: Uuid, meetupId: Uuid): Meetup
}
