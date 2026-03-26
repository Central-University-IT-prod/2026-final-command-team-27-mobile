package com.prod.data.repository.safety

import com.prod.data.remote.TokenStorage
import com.prod.data.remote.applyToken
import com.prod.data.remote.bodyOrThrow
import com.prod.data.remote.generated.apis.SafetyApi
import com.prod.data.remote.generated.models.BlockDto
import com.prod.data.remote.generated.models.ReportDto
import com.prod.domain.safety.model.Complaint
import com.prod.domain.safety.model.BlockOutcome
import com.prod.domain.safety.model.ComplaintReceipt
import com.prod.domain.safety.repository.SafetyRepository
import kotlin.uuid.Uuid

class SafetyRepositoryImpl(
    private val safetyApi: SafetyApi,
    private val tokenStorage: TokenStorage
) : SafetyRepository {

    override suspend fun blockUser(targetUserId: Uuid): BlockOutcome {
        safetyApi.applyToken(tokenStorage)

        val response = safetyApi.blockUser(
            BlockDto(targetUserId = targetUserId)
        ).bodyOrThrow()

        return SafetyMapper.blockResultToDomain(response.data)
    }

    override suspend fun reportUser(complaint: Complaint): ComplaintReceipt {
        safetyApi.applyToken(tokenStorage)

        val response = safetyApi.reportUser(
            ReportDto(
                targetUserId = complaint.targetUserId,
                reason = SafetyMapper.complaintReasonToApi(complaint.reason),
                details = complaint.details
            )
        ).bodyOrThrow()

        return SafetyMapper.reportResultToDomain(response.data)
    }
}
