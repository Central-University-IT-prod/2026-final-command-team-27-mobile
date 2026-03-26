package com.prod.domain.matches.usecase

import com.prod.domain.matches.model.MatchPage
import com.prod.domain.matches.model.MatchState
import com.prod.domain.matches.repository.MatchesRepository

class GetMatchesUseCase(
    private val repository: MatchesRepository
) {
    suspend operator fun invoke(
        state: MatchState? = null,
        limit: Int? = null,
        offset: Int? = null
    ): MatchPage {
        return repository.getMatches(
            state = state,
            limit = limit,
            offset = offset
        )
    }
}