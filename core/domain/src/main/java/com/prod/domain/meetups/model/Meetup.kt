package com.prod.domain.meetups.model

import kotlin.time.Instant
import kotlin.uuid.Uuid

data class Meetup(
    val id: Uuid,
    val matchId: Uuid,
    val creatorId: Uuid,
    val status: MeetupStatus,
    val dateTime: Instant?,
    val latitude: Double?,
    val longitude: Double?,
    val placeName: String?,
    val createdAt: Instant
)
