package com.prod.domain.matches.usecase

import com.prod.domain.matches.model.Match
import com.prod.domain.matches.repository.MatchesRepository
import kotlin.uuid.Uuid

class GetMatchUseCase(
    private val repository: MatchesRepository
) {
    suspend operator fun invoke(matchId: Uuid): Match {
        return repository.getMatch(matchId)
    }
}