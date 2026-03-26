package com.prod.domain.safety.repository

import com.prod.domain.safety.model.BlockOutcome
import com.prod.domain.safety.model.Complaint
import com.prod.domain.safety.model.ComplaintReceipt
import kotlin.uuid.Uuid

interface SafetyRepository {
    suspend fun blockUser(targetUserId: Uuid): BlockOutcome

    suspend fun reportUser(complaint: Complaint): ComplaintReceipt
}
