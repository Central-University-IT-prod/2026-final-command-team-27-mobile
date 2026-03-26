package com.prod.data.repository.meetups

import com.prod.data.remote.TokenStorage
import com.prod.data.remote.applyToken
import com.prod.data.remote.bodyOrThrow
import com.prod.data.remote.generated.apis.MeetupsApi
import com.prod.data.remote.generated.models.UpdateMeetupDto
import com.prod.domain.meetups.model.Meetup
import com.prod.domain.meetups.model.MeetupDetails
import com.prod.domain.meetups.model.MeetupStatus
import com.prod.domain.meetups.repository.MeetupRepository
import kotlin.uuid.Uuid
import com.prod.data.remote.generated.models.MeetupItem as ApiMeetupItem

class MeetupRepositoryImpl(
    private val meetupsApi: MeetupsApi,
    private val tokenStorage: TokenStorage
) : MeetupRepository {

    override suspend fun createMeetup(matchId: Uuid): Meetup {
        meetupsApi.applyToken(tokenStorage)
        val response = meetupsApi.createMeetup(matchId.toString()).bodyOrThrow()
        return mapToDomain(response.data)
    }

    override suspend fun getActiveMeetup(matchId: Uuid): Meetup? {
        meetupsApi.applyToken(tokenStorage)
        return try {
            val response = meetupsApi.getActiveMeetup(matchId.toString()).bodyOrThrow()
            mapToDomain(response.data)
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun respondToMeetup(matchId: Uuid, meetupId: Uuid, accept: Boolean): Meetup {
        meetupsApi.applyToken(tokenStorage)
        val response = meetupsApi.updateMeetup(
            matchId = matchId.toString(),
            meetupId = meetupId.toString(),
            updateMeetupDto = UpdateMeetupDto(
                action = if (accept) UpdateMeetupDto.Action.ACCEPT else UpdateMeetupDto.Action.DECLINE
            )
        ).bodyOrThrow()
        return mapToDomain(response.data)
    }

    override suspend fun updateMeetupDetails(
        matchId: Uuid,
        meetupId: Uuid,
        details: MeetupDetails
    ): Meetup {
        meetupsApi.applyToken(tokenStorage)
        val response = meetupsApi.updateMeetup(
            matchId = matchId.toString(),
            meetupId = meetupId.toString(),
            updateMeetupDto = UpdateMeetupDto(
                action = UpdateMeetupDto.Action.UPDATE_DETAILS,
                dateTime = details.dateTime,
                latitude = details.latitude,
                longitude = details.longitude,
                placeName = details.placeName
            )
        ).bodyOrThrow()
        return mapToDomain(response.data)
    }

    override suspend fun cancelMeetup(matchId: Uuid, meetupId: Uuid): Meetup {
        meetupsApi.applyToken(tokenStorage)
        val response = meetupsApi.updateMeetup(
            matchId = matchId.toString(),
            meetupId = meetupId.toString(),
            updateMeetupDto = UpdateMeetupDto(
                action = UpdateMeetupDto.Action.CANCEL
            )
        ).bodyOrThrow()
        return mapToDomain(response.data)
    }

    companion object {
        fun mapToDomain(api: ApiMeetupItem): Meetup = Meetup(
            id = api.id,
            matchId = api.matchId,
            creatorId = api.creatorId,
            status = when (api.status) {
                ApiMeetupItem.Status.PENDING -> MeetupStatus.PENDING
                ApiMeetupItem.Status.ACCEPTED -> MeetupStatus.ACCEPTED
                ApiMeetupItem.Status.DECLINED -> MeetupStatus.DECLINED
                ApiMeetupItem.Status.CANCELLED -> MeetupStatus.CANCELLED
            },
            dateTime = api.dateTime,
            latitude = api.latitude,
            longitude = api.longitude,
            placeName = api.placeName,
            createdAt = api.createdAt
        )
    }
}
