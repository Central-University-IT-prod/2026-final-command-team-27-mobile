package com.prod.domain.matches.usecase

import com.prod.domain.matches.model.MatchClosure
import com.prod.domain.matches.repository.MatchesRepository
import kotlin.uuid.Uuid

class CloseMatchUseCase(
    private val repository: MatchesRepository
) {
    suspend operator fun invoke(matchId: Uuid): MatchClosure {
        return repository.closeMatch(matchId)
    }
}