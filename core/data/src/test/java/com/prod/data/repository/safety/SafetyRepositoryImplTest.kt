package com.prod.data.repository.safety

import com.prod.data.remote.TokenStorage
import com.prod.data.remote.generated.apis.SafetyApi
import com.prod.data.remote.generated.models.BlockDto
import com.prod.data.remote.generated.models.ReportDto
import com.prod.data.testutil.RepositoryFixtures
import com.prod.data.testutil.successResponse
import com.prod.domain.safety.model.BlockOutcome
import com.prod.domain.safety.model.Complaint
import com.prod.domain.safety.model.ComplaintReason
import com.prod.domain.safety.model.ComplaintReceipt
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SafetyRepositoryImplTest {

    private lateinit var safetyApi: SafetyApi
    private lateinit var tokenStorage: TokenStorage
    private lateinit var repository: SafetyRepositoryImpl

    @Before
    fun setUp() {
        safetyApi = mockk(relaxed = true)
        tokenStorage = mockk(relaxed = true)
        every { tokenStorage.requireToken() } returns RepositoryFixtures.token
        repository = SafetyRepositoryImpl(safetyApi, tokenStorage)
    }

    @Test
    fun `block user sends request and returns mapped outcome`() = runTest {
        val requestSlot = slot<BlockDto>()
        coEvery { safetyApi.blockUser(capture(requestSlot)) } returns successResponse(
            RepositoryFixtures.blockResponse(blocked = true, matchClosed = true)
        )

        val result = repository.blockUser(RepositoryFixtures.targetUserId)

        assertEquals(RepositoryFixtures.targetUserId, requestSlot.captured.targetUserId)
        assertEquals(
            BlockOutcome(
                blocked = true,
                matchClosed = true
            ),
            result
        )
        verify(exactly = 1) { tokenStorage.requireToken() }
    }

    @Test
    fun `report user sends request and returns mapped receipt`() = runTest {
        val requestSlot = slot<ReportDto>()
        coEvery { safetyApi.reportUser(capture(requestSlot)) } returns successResponse(
            RepositoryFixtures.reportResponse(reportId = RepositoryFixtures.reportId)
        )

        val result = repository.reportUser(
            Complaint(
                targetUserId = RepositoryFixtures.targetUserId,
                reason = ComplaintReason.HARASSMENT,
                details = "Too many spam messages"
            )
        )

        assertEquals(RepositoryFixtures.targetUserId, requestSlot.captured.targetUserId)
        assertEquals(ReportDto.Reason.HARASSMENT, requestSlot.captured.reason)
        assertEquals("Too many spam messages", requestSlot.captured.details)
        assertEquals(
            ComplaintReceipt(reportId = RepositoryFixtures.reportId),
            result
        )
        verify(exactly = 1) { tokenStorage.requireToken() }
    }
}
