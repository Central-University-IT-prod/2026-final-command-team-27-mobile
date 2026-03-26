package com.prod.domain.safety.model

import kotlin.uuid.Uuid

data class Complaint(
    val targetUserId: Uuid,
    val reason: ComplaintReason,
    val details: String? = null
)
