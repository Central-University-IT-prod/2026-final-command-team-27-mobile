package com.prod.data.debug.mock

import com.prod.domain.safety.model.BlockOutcome
import com.prod.domain.safety.model.Complaint
import com.prod.domain.safety.model.ComplaintReceipt
import com.prod.domain.safety.repository.SafetyRepository
import kotlin.uuid.Uuid

class MockSafetyRepository : SafetyRepository {
    override suspend fun blockUser(targetUserId: Uuid): BlockOutcome =
        BlockOutcome(
            blocked = true,
            matchClosed = true
        )

    override suspend fun reportUser(complaint: Complaint): ComplaintReceipt =
        ComplaintReceipt(reportId = Uuid.random())
}
