package com.prod.data.repository.safety

import com.prod.data.remote.generated.models.BlockResult
import com.prod.data.remote.generated.models.ReportDto
import com.prod.data.remote.generated.models.ReportResult
import com.prod.domain.safety.model.BlockOutcome
import com.prod.domain.safety.model.ComplaintReason
import com.prod.domain.safety.model.ComplaintReceipt

internal object SafetyMapper {

    fun complaintReasonToApi(domain: ComplaintReason): ReportDto.Reason = when (domain) {
        ComplaintReason.FAKE_PROFILE -> ReportDto.Reason.FAKE_PROFILE
        ComplaintReason.INAPPROPRIATE_PHOTO -> ReportDto.Reason.INAPPROPRIATE_PHOTO
        ComplaintReason.HARASSMENT -> ReportDto.Reason.HARASSMENT
        ComplaintReason.SPAM -> ReportDto.Reason.SPAM
        ComplaintReason.OTHER -> ReportDto.Reason.OTHER
    }

    fun blockResultToDomain(api: BlockResult): BlockOutcome = BlockOutcome(
        blocked = api.blocked,
        matchClosed = api.matchClosed
    )

    fun reportResultToDomain(api: ReportResult): ComplaintReceipt = ComplaintReceipt(
        reportId = api.reportId
    )
}
