package com.prod.domain.profile.model

import kotlin.uuid.Uuid

data class PublicProfile(
    val id: Uuid,
    val name: String,
    val age: Int,
    val gender: Gender,
    val photoUrl: String,
    val city: String? = null,
    val bio: String? = null,
    val tags: List<LifestyleTag> = emptyList()
)
