package com.prod.data.repository.matches

import com.prod.data.local.mapper.LocalMapper
import com.prod.data.local.dao.MatchDao
import com.prod.data.remote.PhotoUrlResolver
import com.prod.data.remote.TokenStorage
import com.prod.data.remote.applyToken
import com.prod.data.remote.bodyOrThrow
import com.prod.data.remote.generated.apis.MatchesApi
import com.prod.domain.common.PageInfo
import com.prod.domain.matches.model.Match
import com.prod.domain.matches.model.MatchClosure
import com.prod.domain.matches.model.MatchPage
import com.prod.domain.matches.model.MatchState
import com.prod.domain.matches.repository.MatchesRepository
import kotlin.uuid.Uuid

class MatchesRepositoryImpl(
    private val matchesApi: MatchesApi,
    private val tokenStorage: TokenStorage,
    private val photoUrlResolver: PhotoUrlResolver,
    private val matchDao: MatchDao
) : MatchesRepository {

    override suspend fun getMatches(
        state: MatchState?,
        limit: Int?,
        offset: Int?
    ): MatchPage {
        return try {
            fetchMatchesFromNetwork(state, limit, offset).also { page ->
                runCatching {
                    cacheMatches(page.matches, isFirstPage = (offset ?: 0) == 0)
                }
            }
        } catch (e: Exception) {
            loadMatchesFromCache(
                state = state,
                limit = limit ?: DEFAULT_PAGE_SIZE,
                offset = offset ?: 0
            ) ?: throw e
        }
    }

    override suspend fun getMatch(matchId: Uuid): Match {
        matchesApi.applyToken(tokenStorage)
        val response = matchesApi.getMatch(matchId = matchId.toString()).bodyOrThrow()
        return MatchesMapper.matchSummaryToDomain(response.data, photoUrlResolver)
    }

    override suspend fun closeMatch(matchId: Uuid): MatchClosure {
        matchesApi.applyToken(tokenStorage)
        val response = matchesApi.unmatch(matchId = matchId.toString()).bodyOrThrow()
        return MatchClosure(closed = response.data.closed)
    }

    private suspend fun fetchMatchesFromNetwork(
        state: MatchState?,
        limit: Int?,
        offset: Int?
    ): MatchPage {
        matchesApi.applyToken(tokenStorage)

        val response = matchesApi.getMatches(
            status = state?.let { MatchesMapper.matchStateToApiString(it) },
            limit = limit,
            offset = offset
        ).bodyOrThrow()

        val data = response.data
        return MatchPage(
            matches = data.matches.map { MatchesMapper.matchSummaryToDomain(it, photoUrlResolver) },
            pageInfo = PageInfo(total = data.meta.total, hasMore = data.meta.hasMore)
        )
    }

    private suspend fun cacheMatches(matches: List<Match>, isFirstPage: Boolean) {
        val entities = matches.map { LocalMapper.matchToEntity(it) }
        if (isFirstPage) {
            matchDao.replaceAll(entities)
        } else {
            matchDao.insertAll(entities)
        }
    }

    private suspend fun loadMatchesFromCache(
        state: MatchState?,
        limit: Int,
        offset: Int
    ): MatchPage? {
        val cached = matchDao.getMatches(
            state = state?.name,
            limit = limit,
            offset = offset
        )
        if (cached.isEmpty()) return null
        return MatchPage(
            matches = cached.map { LocalMapper.entityToMatch(it) }
        )
    }

    private companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}
