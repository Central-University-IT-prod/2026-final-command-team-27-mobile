package com.prod.data.repository.interactions

import com.prod.data.remote.generated.models.CreateInteractionDto
import com.prod.data.remote.generated.models.InteractionResult
import com.prod.data.testutil.RepositoryFixtures
import com.prod.domain.interactions.model.ReactionAction
import com.prod.domain.interactions.model.ReactionOutcome
import org.junit.Assert.assertEquals
import org.junit.Test

class InteractionsMapperTest {

    @Test
    fun `reactionActionToApi maps all domain values`() {
        val result = ReactionAction.entries.map(InteractionsMapper::reactionActionToApi)

        assertEquals(
            listOf(CreateInteractionDto.Action.LIKE, CreateInteractionDto.Action.SKIP),
            result
        )
    }

    @Test
    fun `interactionResultToDomain maps all api results`() {
        val recorded = InteractionsMapper.interactionResultToDomain(
            InteractionResult(
                result = InteractionResult.Result.NOTED,
                matchId = null
            )
        )
        val matched = InteractionsMapper.interactionResultToDomain(
            InteractionResult(
                result = InteractionResult.Result.MATCH_CREATED,
                matchId = RepositoryFixtures.matchId
            )
        )

        assertEquals(
            ReactionOutcome(
                status = ReactionOutcome.Status.RECORDED,
                matchId = null
            ),
            recorded
        )
        assertEquals(
            ReactionOutcome(
                status = ReactionOutcome.Status.MATCHED,
                matchId = RepositoryFixtures.matchId
            ),
            matched
        )
    }
}
