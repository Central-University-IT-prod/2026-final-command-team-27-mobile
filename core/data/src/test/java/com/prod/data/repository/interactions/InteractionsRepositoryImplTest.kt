package com.prod.data.repository.interactions

import com.prod.data.remote.TokenStorage
import com.prod.data.remote.generated.apis.InteractionsApi
import com.prod.data.remote.generated.models.CreateInteractionDto
import com.prod.data.remote.generated.models.InteractionResult
import com.prod.data.testutil.RepositoryFixtures
import com.prod.data.testutil.successResponse
import com.prod.domain.interactions.model.Reaction
import com.prod.domain.interactions.model.ReactionAction as DomainReactionAction
import com.prod.domain.interactions.model.ReactionOutcome
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class InteractionsRepositoryImplTest {

    private lateinit var interactionsApi: InteractionsApi
    private lateinit var tokenStorage: TokenStorage
    private lateinit var repository: InteractionsRepositoryImpl

    @Before
    fun setUp() {
        interactionsApi = mockk(relaxed = true)
        tokenStorage = mockk(relaxed = true)
        every { tokenStorage.requireToken() } returns RepositoryFixtures.token
        repository = InteractionsRepositoryImpl(interactionsApi, tokenStorage)
    }

    @Test
    fun `react sends request and returns mapped outcome`() = runTest {
        val requestSlot = slot<CreateInteractionDto>()
        coEvery { interactionsApi.createInteraction(capture(requestSlot)) } returns successResponse(
            RepositoryFixtures.interactionResponse(
                result = InteractionResult.Result.MATCH_CREATED,
                matchId = RepositoryFixtures.matchId
            )
        )

        val result = repository.react(
            Reaction(
                targetUserId = RepositoryFixtures.targetUserId,
                action = DomainReactionAction.LIKE
            )
        )

        assertEquals(RepositoryFixtures.targetUserId, requestSlot.captured.targetUserId)
        assertEquals(CreateInteractionDto.Action.LIKE, requestSlot.captured.action)
        assertTrue(requestSlot.captured.idempotencyKey.isNotBlank())
        assertEquals(
            ReactionOutcome(
                status = ReactionOutcome.Status.MATCHED,
                matchId = RepositoryFixtures.matchId
            ),
            result
        )
        verify(exactly = 1) { tokenStorage.requireToken() }
    }
}
