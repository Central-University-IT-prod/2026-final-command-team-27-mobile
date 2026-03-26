package com.prod.data.debug.mock

import com.prod.domain.common.PageInfo
import com.prod.domain.matches.model.Match
import com.prod.domain.matches.model.MatchClosure
import com.prod.domain.matches.model.MatchPage
import com.prod.domain.matches.model.MatchState
import com.prod.domain.matches.repository.MatchesRepository
import kotlin.uuid.Uuid

class MockMatchesRepository(
    private val store: DebugMockDataStore
) : MatchesRepository {
    override suspend fun getMatches(
        state: MatchState?,
        limit: Int?,
        offset: Int?
    ): MatchPage {
        val filtered = store.getMatches(limit = null)
            .filter { state == null || it.state == state }
            .drop(offset ?: 0)
        val visible = limit?.let { filtered.take(it) } ?: filtered
        return MatchPage(
            matches = visible,
            pageInfo = PageInfo(
                total = filtered.size,
                hasMore = limit != null && filtered.size > limit
            )
        )
    }

    override suspend fun getMatch(matchId: Uuid): Match =
        store.getMatch(matchId)

    override suspend fun closeMatch(matchId: Uuid): MatchClosure {
        store.closeMatch(matchId)
        return MatchClosure(closed = true)
    }
}
