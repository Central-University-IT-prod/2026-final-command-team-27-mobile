package com.prod.data.repository.conversations

import com.prod.data.local.dao.MessageDao
import com.prod.data.remote.TokenStorage
import com.prod.data.remote.generated.apis.ConversationsApi
import com.prod.data.remote.generated.models.SendMessageDto
import com.prod.data.testutil.RepositoryFixtures
import com.prod.data.testutil.successResponse
import com.prod.domain.common.PageInfo
import com.prod.domain.conversations.model.Message
import com.prod.domain.conversations.model.MessageDraft
import com.prod.domain.conversations.model.MessagePage
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ConversationsRepositoryImplTest {

    private lateinit var conversationsApi: ConversationsApi
    private lateinit var tokenStorage: TokenStorage
    private lateinit var messageDao: MessageDao
    private lateinit var repository: ConversationsRepositoryImpl

    @Before
    fun setUp() {
        conversationsApi = mockk(relaxed = true)
        tokenStorage = mockk(relaxed = true)
        messageDao = mockk(relaxed = true)
        every { tokenStorage.requireToken() } returns RepositoryFixtures.token
        repository = ConversationsRepositoryImpl(conversationsApi, tokenStorage, messageDao)
    }

    @Test
    fun `get messages returns mapped page`() = runTest {
        val after = RepositoryFixtures.createdAt
        coEvery {
            conversationsApi.getMessages(
                matchId = RepositoryFixtures.matchId.toString(),
                after = after.toString(),
                limit = 20
            )
        } returns successResponse(
            RepositoryFixtures.messagesResponse(
                messages = listOf(
                    RepositoryFixtures.messageItem(
                        id = RepositoryFixtures.messageId,
                        senderId = RepositoryFixtures.userId,
                        senderName = "Alex",
                        content = "Hello there",
                        createdAt = RepositoryFixtures.createdAt
                    )
                ),
                total = 5,
                hasMore = true
            )
        )

        val result = repository.getMessages(
            matchId = RepositoryFixtures.matchId,
            after = after,
            limit = 20
        )

        assertEquals(
            MessagePage(
                messages = listOf(
                    Message(
                        id = RepositoryFixtures.messageId,
                        senderId = RepositoryFixtures.userId,
                        senderName = "Alex",
                        content = "Hello there",
                        createdAt = RepositoryFixtures.createdAt
                    )
                ),
                pageInfo = PageInfo(total = 5, hasMore = true)
            ),
            result
        )
        verify(exactly = 1) { tokenStorage.requireToken() }
    }

    @Test
    fun `get messages returns empty page when no messages`() = runTest {
        coEvery {
            conversationsApi.getMessages(
                matchId = RepositoryFixtures.matchId.toString(),
                after = null,
                limit = null
            )
        } returns successResponse(
            RepositoryFixtures.messagesResponse(
                messages = emptyList(),
                total = 0,
                hasMore = false
            )
        )

        val result = repository.getMessages(
            matchId = RepositoryFixtures.matchId,
            after = null,
            limit = null
        )

        assertEquals(
            MessagePage(
                messages = emptyList(),
                pageInfo = PageInfo(total = 0, hasMore = false)
            ),
            result
        )
        verify(exactly = 1) { tokenStorage.requireToken() }
    }

    @Test
    fun `send message sends request and returns mapped message`() = runTest {
        val requestSlot = slot<SendMessageDto>()
        coEvery {
            conversationsApi.sendMessage(
                matchId = RepositoryFixtures.matchId.toString(),
                sendMessageDto = capture(requestSlot)
            )
        } returns successResponse(
            RepositoryFixtures.sendMessageResponse(
                RepositoryFixtures.messageItem(
                    id = RepositoryFixtures.messageId,
                    senderId = RepositoryFixtures.userId,
                    senderName = "Alex",
                    content = "New message",
                    createdAt = RepositoryFixtures.updatedAt
                )
            )
        )

        val result = repository.sendMessage(
            matchId = RepositoryFixtures.matchId,
            draft = MessageDraft(
                content = "New message",
                idempotencyKey = "stable-key"
            )
        )

        assertEquals("New message", requestSlot.captured.content)
        assertEquals("stable-key", requestSlot.captured.idempotencyKey)
        assertEquals(
            Message(
                id = RepositoryFixtures.messageId,
                senderId = RepositoryFixtures.userId,
                senderName = "Alex",
                content = "New message",
                createdAt = RepositoryFixtures.updatedAt
            ),
            result
        )
        verify(exactly = 1) { tokenStorage.requireToken() }
        coVerify(exactly = 1) { conversationsApi.sendMessage(RepositoryFixtures.matchId.toString(), any()) }
    }
}
