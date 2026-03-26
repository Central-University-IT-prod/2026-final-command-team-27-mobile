package com.prod.data.debug.mock

import com.prod.domain.interactions.model.Reaction
import com.prod.domain.interactions.model.ReactionOutcome
import com.prod.domain.interactions.repository.InteractionsRepository

class MockInteractionsRepository : InteractionsRepository {
    override suspend fun react(reaction: Reaction): ReactionOutcome {
        return ReactionOutcome(
            status = ReactionOutcome.Status.RECORDED,
            matchId = null
        )
    }
}
