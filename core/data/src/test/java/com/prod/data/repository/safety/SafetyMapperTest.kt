package com.prod.data.repository.safety

import com.prod.data.remote.generated.models.ReportDto
import com.prod.data.testutil.RepositoryFixtures
import com.prod.domain.safety.model.BlockOutcome
import com.prod.domain.safety.model.ComplaintReason
import com.prod.domain.safety.model.ComplaintReceipt
import org.junit.Assert.assertEquals
import org.junit.Test

class SafetyMapperTest {

    @Test
    fun `complaintReasonToApi maps all reasons`() {
        val result = ComplaintReason.entries.map(SafetyMapper::complaintReasonToApi)

        assertEquals(
            listOf(
                ReportDto.Reason.FAKE_PROFILE,
                ReportDto.Reason.INAPPROPRIATE_PHOTO,
                ReportDto.Reason.HARASSMENT,
                ReportDto.Reason.SPAM,
                ReportDto.Reason.OTHER
            ),
            result
        )
    }

    @Test
    fun `blockResultToDomain maps outcome`() {
        val result = SafetyMapper.blockResultToDomain(
            RepositoryFixtures.blockResponse(
                blocked = true,
                matchClosed = false
            ).data
        )

        assertEquals(
            BlockOutcome(
                blocked = true,
                matchClosed = false
            ),
            result
        )
    }

    @Test
    fun `reportResultToDomain maps receipt`() {
        val result = SafetyMapper.reportResultToDomain(
            RepositoryFixtures.reportResponse(
                reportId = RepositoryFixtures.reportId
            ).data
        )

        assertEquals(
            ComplaintReceipt(reportId = RepositoryFixtures.reportId),
            result
        )
    }
}
