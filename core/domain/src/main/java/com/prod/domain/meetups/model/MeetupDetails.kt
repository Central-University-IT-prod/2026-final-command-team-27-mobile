package com.prod.domain.meetups.model

import kotlin.time.Instant

data class MeetupDetails(
    val dateTime: Instant? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val placeName: String? = null
)
