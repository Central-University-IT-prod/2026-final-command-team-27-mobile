package com.prod.data.repository.matches

import com.prod.data.remote.generated.models.MatchSummary
import com.prod.data.testutil.RepositoryFixtures
import com.prod.domain.conversations.model.Message
import com.prod.domain.matches.model.Match
import com.prod.domain.matches.model.MatchState
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.PublicProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MatchesMapperTest {

    @Test
    fun `match state mappings cover both directions`() {
        assertEquals(
            listOf(MatchState.ACTIVE, MatchState.CLOSED),
            MatchSummary.Status.entries.map(MatchesMapper::matchStateToDomain)
        )
        assertEquals(
            listOf("ACTIVE", "CLOSED"),
            MatchState.entries.map(MatchesMapper::matchStateToApiString)
        )
    }

    @Test
    fun `matchSummaryToDomain maps nested match data`() {
        val result = MatchesMapper.matchSummaryToDomain(
            RepositoryFixtures.matchSummary(
                lastMessage = RepositoryFixtures.matchLastMessage(
                    senderName = "Alex",
                    content = "Hello there"
                )
            )
        )

        assertEquals(expectedMatch(), result)
    }

    @Test
    fun `matchSummaryToDomain keeps optional fields null when absent`() {
        val result = MatchesMapper.matchSummaryToDomain(
            RepositoryFixtures.matchSummary(
                status = MatchSummary.Status.CLOSED,
                lastMessage = null,
                unreadCount = 0
            )
        )

        assertEquals(MatchState.CLOSED, result.state)
        assertNull(result.compatibility)
        assertNull(result.lastMessage)
        assertEquals(0, result.unreadCount)
    }

    @Test
    fun `messageItemToDomain maps values`() {
        val message = MatchesMapper.messageItemToDomain(
            RepositoryFixtures.messageItem(
                senderName = "Taylor",
                content = "Ping"
            )
        )

        assertEquals(
            Message(
                id = RepositoryFixtures.messageId,
                senderId = RepositoryFixtures.userId,
                senderName = "Taylor",
                content = "Ping",
                createdAt = RepositoryFixtures.createdAt
            ),
            message
        )
    }

    private fun expectedMatch(): Match = Match(
        id = RepositoryFixtures.matchId,
        profile = PublicProfile(
            id = RepositoryFixtures.partnerId,
            name = "Jamie",
            age = 27,
            gender = Gender.FEMALE,
            photoUrl = "https://example.com/partner.jpg",
            bio = "Partner bio"
        ),
        state = MatchState.ACTIVE,
        conversationStarters = listOf("Coffee or tea?"),
        createdAt = RepositoryFixtures.createdAt,
        compatibility = null,
        lastMessage = Message(
            id = RepositoryFixtures.messageId,
            senderId = RepositoryFixtures.userId,
            senderName = "Alex",
            content = "Hello there",
            createdAt = RepositoryFixtures.createdAt
        ),
        unreadCount = 2
    )
}
