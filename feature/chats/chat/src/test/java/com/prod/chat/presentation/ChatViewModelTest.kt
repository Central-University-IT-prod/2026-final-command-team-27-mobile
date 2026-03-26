package com.prod.chat.presentation

import android.content.SharedPreferences
import com.prod.core.testing.MainDispatcherRule
import com.prod.domain.cashback.repository.CashbackRepository
import com.prod.domain.conversations.model.Message
import com.prod.domain.conversations.model.MessagePage
import com.prod.domain.conversations.model.OutgoingMessage
import com.prod.domain.conversations.repository.OutgoingMessageRepository
import com.prod.domain.conversations.usecase.GetMessagesUseCase
import com.prod.domain.conversations.usecase.SendMessageUseCase
import com.prod.domain.matches.model.Match
import com.prod.domain.matches.model.MatchState
import com.prod.domain.matches.usecase.GetMatchUseCase
import com.prod.domain.meetups.usecase.CancelMeetupUseCase
import com.prod.domain.meetups.usecase.CreateMeetupUseCase
import com.prod.domain.meetups.usecase.GetActiveMeetupUseCase
import com.prod.domain.meetups.usecase.RespondToMeetupUseCase
import com.prod.domain.meetups.usecase.UpdateMeetupDetailsUseCase
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.PublicProfile
import com.prod.domain.safety.usecase.ReportUserUseCase
import com.prod.domain.session.usecase.GetCurrentUserIdUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalUuidApi::class)
class ChatViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val matchId = Uuid.parse("00000000-0000-0000-0000-000000000100")
    private val currentUserId = Uuid.parse("00000000-0000-0000-0000-000000000001")
    private val partnerUserId = Uuid.parse("00000000-0000-0000-0000-000000000002")

    private lateinit var getMatchUseCase: GetMatchUseCase
    private lateinit var getMessagesUseCase: GetMessagesUseCase
    private lateinit var sendMessageUseCase: SendMessageUseCase
    private lateinit var getCurrentUserIdUseCase: GetCurrentUserIdUseCase
    private lateinit var reportUserUseCase: ReportUserUseCase
    private lateinit var cashbackRepository: CashbackRepository
    private lateinit var prefs: SharedPreferences
    private lateinit var createMeetupUseCase: CreateMeetupUseCase
    private lateinit var getActiveMeetupUseCase: GetActiveMeetupUseCase
    private lateinit var respondToMeetupUseCase: RespondToMeetupUseCase
    private lateinit var updateMeetupDetailsUseCase: UpdateMeetupDetailsUseCase
    private lateinit var cancelMeetupUseCase: CancelMeetupUseCase

    private lateinit var outgoingMessageRepository: FakeOutgoingMessageRepository

    @Before
    fun setUp() {
        getMatchUseCase = mockk()
        getMessagesUseCase = mockk()
        sendMessageUseCase = mockk()
        getCurrentUserIdUseCase = mockk()
        reportUserUseCase = mockk(relaxed = true)
        cashbackRepository = mockk(relaxed = true)
        prefs = mockk(relaxed = true)
        createMeetupUseCase = mockk(relaxed = true)
        getActiveMeetupUseCase = mockk(relaxed = true)
        respondToMeetupUseCase = mockk(relaxed = true)
        updateMeetupDetailsUseCase = mockk(relaxed = true)
        cancelMeetupUseCase = mockk(relaxed = true)

        outgoingMessageRepository = FakeOutgoingMessageRepository()

        coEvery { getCurrentUserIdUseCase() } returns currentUserId
        coEvery { getMatchUseCase(matchId) } returns testMatch()
        coEvery { getMessagesUseCase(any(), any(), any()) } returns MessagePage(emptyList())
        coEvery { sendMessageUseCase(any(), any()) } returns testMessage(
            id = Uuid.parse("00000000-0000-0000-0000-000000000010"),
            senderId = currentUserId,
            content = "fallback"
        )
        coEvery { cashbackRepository.getOffer(any()) } returns null
        coEvery { getActiveMeetupUseCase(any()) } returns null
    }

    @Test
    fun `send message via rest succeeds and replaces optimistic message`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            val confirmedMessage = testMessage(
                id = Uuid.parse("00000000-0000-0000-0000-000000000020"),
                senderId = currentUserId,
                content = "Hello"
            )
            coEvery { sendMessageUseCase(any(), any()) } returns confirmedMessage

            val viewModel = createViewModel()
            runCurrent()

            viewModel.onInputChanged("Hello")
            viewModel.onSendMessage()
            runCurrent()

            clearViewModel(viewModel)

            assertEquals(1, viewModel.state.value.messages.size)
            assertEquals("Hello", viewModel.state.value.messages.single().content)
            assertNull(viewModel.state.value.messages.single().deliveryStatus)
            assertTrue(outgoingMessageRepository.snapshot(matchId).isEmpty())
        }

    @Test
    fun `send message via rest fails and marks message as failed`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            coEvery { sendMessageUseCase(any(), any()) } throws RuntimeException("offline")
            val viewModel = createViewModel()
            runCurrent()

            viewModel.onInputChanged("Hello")
            viewModel.onSendMessage()
            runCurrent()

            clearViewModel(viewModel)

            assertEquals(1, viewModel.state.value.messages.size)
            assertEquals("Hello", viewModel.state.value.messages.single().content)
            assertEquals(ChatDeliveryStatus.FAILED, viewModel.state.value.messages.single().deliveryStatus)
            assertEquals(1, outgoingMessageRepository.snapshot(matchId).size)
        }

    @Test
    fun `polling fetches new messages and deduplicates`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            val message = testMessage(
                id = Uuid.parse("00000000-0000-0000-0000-000000000030"),
                senderId = partnerUserId,
                senderName = "Jamie",
                content = "Hey there"
            )
            var requestCount = 0
            coEvery { getMessagesUseCase(any(), any(), any()) } answers {
                requestCount++
                if (requestCount <= 1) MessagePage(emptyList())
                else MessagePage(listOf(message))
            }

            val viewModel = createViewModel()
            runCurrent()

            testScheduler.advanceTimeBy(5_001)
            runCurrent()

            assertEquals(1, viewModel.state.value.messages.size)
            assertEquals("Hey there", viewModel.state.value.messages.single().content)

            testScheduler.advanceTimeBy(5_001)
            runCurrent()

            assertEquals(1, viewModel.state.value.messages.size)

            clearViewModel(viewModel)
        }

    private fun createViewModel(): ChatViewModel {
        return ChatViewModel(
            matchId = matchId,
            getMatchUseCase = getMatchUseCase,
            getMessagesUseCase = getMessagesUseCase,
            sendMessageUseCase = sendMessageUseCase,
            getCurrentUserIdUseCase = getCurrentUserIdUseCase,
            outgoingMessageRepository = outgoingMessageRepository,
            reportUserUseCase = reportUserUseCase,
            cashbackRepository = cashbackRepository,
            prefs = prefs,
            createMeetupUseCase = createMeetupUseCase,
            getActiveMeetupUseCase = getActiveMeetupUseCase,
            respondToMeetupUseCase = respondToMeetupUseCase,
            updateMeetupDetailsUseCase = updateMeetupDetailsUseCase,
            cancelMeetupUseCase = cancelMeetupUseCase
        )
    }

    private fun testMatch(): Match = Match(
        id = matchId,
        profile = PublicProfile(
            id = partnerUserId,
            name = "Jamie",
            age = 27,
            gender = Gender.FEMALE,
            photoUrl = ""
        ),
        state = MatchState.ACTIVE,
        conversationStarters = listOf("Hi"),
        createdAt = Instant.fromEpochMilliseconds(0)
    )

    private fun testMessage(
        id: Uuid,
        senderId: Uuid,
        senderName: String = "You",
        content: String
    ): Message = Message(
        id = id,
        senderId = senderId,
        senderName = senderName,
        content = content,
        createdAt = Instant.fromEpochMilliseconds(System.currentTimeMillis())
    )

    private fun clearViewModel(viewModel: ChatViewModel) {
        viewModel.javaClass.getDeclaredMethod("onCleared").apply {
            isAccessible = true
            invoke(viewModel)
        }
    }

    private class FakeOutgoingMessageRepository : OutgoingMessageRepository {
        private val messages = MutableStateFlow<List<OutgoingMessage>>(emptyList())

        override fun observeByMatch(matchId: Uuid): Flow<List<OutgoingMessage>> {
            return messages.map { current ->
                current.filter { it.matchId == matchId }.sortedBy { it.createdAt.toEpochMilliseconds() }
            }
        }

        override suspend fun upsert(message: OutgoingMessage) {
            messages.value = messages.value
                .filterNot { it.localId == message.localId } + message
        }

        override suspend fun getByMatch(matchId: Uuid): List<OutgoingMessage> {
            return messages.value.filter { it.matchId == matchId }
        }

        override suspend fun delete(localId: String) {
            messages.value = messages.value.filterNot { it.localId == localId }
        }

        fun snapshot(matchId: Uuid): List<OutgoingMessage> {
            return messages.value.filter { it.matchId == matchId }.sortedBy { it.createdAt.toEpochMilliseconds() }
        }
    }
}
