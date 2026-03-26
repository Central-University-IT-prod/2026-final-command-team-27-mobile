package com.prod.domain.interactions.usecase

import com.prod.domain.interactions.model.Reaction
import com.prod.domain.interactions.model.ReactionOutcome
import com.prod.domain.interactions.repository.InteractionsRepository

class ReactUseCase(
    private val repository: InteractionsRepository
) {
    suspend operator fun invoke(reaction: Reaction): ReactionOutcome {
        return repository.react(reaction)
    }
}