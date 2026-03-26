package com.prod.domain.matches.repository

import com.prod.domain.matches.model.Match
import com.prod.domain.matches.model.MatchClosure
import com.prod.domain.matches.model.MatchPage
import com.prod.domain.matches.model.MatchState
import kotlin.uuid.Uuid

interface MatchesRepository {
    suspend fun getMatches(
        state: MatchState? = null,
        limit: Int? = null,
        offset: Int? = null
    ): MatchPage

    suspend fun getMatch(matchId: Uuid): Match

    suspend fun closeMatch(matchId: Uuid): MatchClosure
}
