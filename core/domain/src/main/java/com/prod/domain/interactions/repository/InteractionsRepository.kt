package com.prod.domain.interactions.repository

import com.prod.domain.interactions.model.Reaction
import com.prod.domain.interactions.model.ReactionOutcome

interface InteractionsRepository {
    suspend fun react(reaction: Reaction): ReactionOutcome
}
