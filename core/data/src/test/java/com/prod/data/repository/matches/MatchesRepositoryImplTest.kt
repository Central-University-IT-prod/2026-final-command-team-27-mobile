package com.prod.data.repository.matches

import com.prod.data.local.dao.MatchDao
import com.prod.data.remote.PhotoUrlResolver
import com.prod.data.remote.TokenStorage
import com.prod.data.remote.generated.apis.MatchesApi
import com.prod.data.remote.generated.models.MatchSummary
import com.prod.data.testutil.RepositoryFixtures
import com.prod.data.testutil.successResponse
import com.prod.domain.common.PageInfo
import com.prod.domain.conversations.model.Message
import com.prod.domain.matches.model.Match
import com.prod.domain.matches.model.MatchClosure
import com.prod.domain.matches.model.MatchPage
import com.prod.domain.matches.model.MatchState
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.PublicProfile
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class MatchesRepositoryImplTest {

    private lateinit var matchesApi: MatchesApi
    private lateinit var tokenStorage: TokenStorage
    private lateinit var photoUrlResolver: PhotoUrlResolver
    private lateinit var matchDao: MatchDao
    private lateinit var repository: MatchesRepositoryImpl

    @Before
    fun setUp() {
        matchesApi = mockk(relaxed = true)
        tokenStorage = mockk(relaxed = true)
        photoUrlResolver = PhotoUrlResolver("https://example.com")
        matchDao = mockk(relaxed = true)
        every { tokenStorage.requireToken() } returns RepositoryFixtures.token
        repository = MatchesRepositoryImpl(matchesApi, tokenStorage, photoUrlResolver, matchDao)
    }

    @Test
    fun `get matches returns mapped page`() = runTest {
        coEvery {
            matchesApi.getMatches(
                status = "ACTIVE",
                limit = 10,
                offset = 5
            )
        } returns successResponse(
            RepositoryFixtures.matchListResponse(
                matches = listOf(
                    RepositoryFixtures.matchSummary(
                        id = RepositoryFixtures.matchId,
                        status = MatchSummary.Status.ACTIVE,
                        lastMessage = RepositoryFixtures.matchLastMessage(
                            senderName = "Alex",
                            content = "Hello there"
                        )
                    )
                ),
                total = 7,
                hasMore = true
            )
        )

        val result = repository.getMatches(
            state = MatchState.ACTIVE,
            limit = 10,
            offset = 5
        )

        assertEquals(
            MatchPage(
                matches = listOf(expectedMatch()),
                pageInfo = PageInfo(total = 7, hasMore = true)
            ),
            result
        )
        verify(exactly = 1) { tokenStorage.requireToken() }
    }

    @Test
    fun `get matches supports nullable filters and missing page info`() = runTest {
        coEvery {
            matchesApi.getMatches(
                status = null,
                limit = null,
                offset = null
            )
        } returns successResponse(
            RepositoryFixtures.matchListResponse(
                matches = listOf(
                    RepositoryFixtures.matchSummary(
                        status = MatchSummary.Status.CLOSED,
                        lastMessage = null,
                        unreadCount = 0
                    )
                ),
                total = 1,
                hasMore = false
            )
        )

        val result = repository.getMatches(
            state = null,
            limit = null,
            offset = null
        )

        assertEquals(1, result.matches.size)
        assertEquals(MatchState.CLOSED, result.matches.single().state)
        assertEquals(PageInfo(total = 1, hasMore = false), result.pageInfo)
        assertEquals(null, result.matches.single().compatibility)
        assertEquals(null, result.matches.single().lastMessage)
        assertEquals(0, result.matches.single().unreadCount)
        verify(exactly = 1) { tokenStorage.requireToken() }
    }

    @Test
    fun `get match returns mapped match`() = runTest {
        coEvery { matchesApi.getMatch(matchId = RepositoryFixtures.matchId.toString()) } returns successResponse(
            RepositoryFixtures.matchDetailResponse(
                RepositoryFixtures.matchSummary(
                    id = RepositoryFixtures.matchId,
                    status = MatchSummary.Status.CLOSED,
                    unreadCount = 0
                )
            )
        )

        val result = repository.getMatch(RepositoryFixtures.matchId)

        assertEquals(
            expectedMatch(
                state = MatchState.CLOSED,
                lastMessage = null,
                unreadCount = 0
            ),
            result
        )
        verify(exactly = 1) { tokenStorage.requireToken() }
    }

    @Test
    fun `close match returns closure`() = runTest {
        coEvery { matchesApi.unmatch(matchId = RepositoryFixtures.matchId.toString()) } returns successResponse(
            RepositoryFixtures.unmatchResponse(closed = true)
        )

        val result = repository.closeMatch(RepositoryFixtures.matchId)

        assertEquals(MatchClosure(closed = true), result)
        verify(exactly = 1) { tokenStorage.requireToken() }
        coVerify(exactly = 1) { matchesApi.unmatch(RepositoryFixtures.matchId.toString()) }
    }

    private fun expectedMatch(
        state: MatchState = MatchState.ACTIVE,
        lastMessage: Message? = Message(
            id = RepositoryFixtures.messageId,
            senderId = RepositoryFixtures.userId,
            senderName = "Alex",
            content = "Hello there",
            createdAt = RepositoryFixtures.createdAt
        ),
        unreadCount: Int? = 2
    ): Match = Match(
        id = RepositoryFixtures.matchId,
        profile = PublicProfile(
            id = RepositoryFixtures.partnerId,
            name = "Jamie",
            age = 27,
            gender = Gender.FEMALE,
            photoUrl = "https://example.com/partner.jpg",
            bio = "Partner bio"
        ),
        state = state,
        conversationStarters = listOf("Coffee or tea?"),
        createdAt = RepositoryFixtures.createdAt,
        compatibility = null,
        lastMessage = lastMessage,
        unreadCount = unreadCount
    )
}
