package com.prod.chat.presentation

import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.data.remote.runSafeCatching
import com.prod.domain.cashback.model.CashbackStatus
import com.prod.domain.cashback.repository.CashbackRepository
import com.prod.domain.conversations.model.Message
import com.prod.domain.conversations.model.MessageDraft
import com.prod.domain.conversations.model.OutgoingMessage
import com.prod.domain.conversations.model.OutgoingMessageStatus
import com.prod.domain.conversations.repository.OutgoingMessageRepository
import com.prod.domain.conversations.usecase.GetMessagesUseCase
import com.prod.domain.conversations.usecase.SendMessageUseCase
import com.prod.domain.matches.usecase.GetMatchUseCase
import com.prod.domain.meetups.model.MeetupDetails
import com.prod.domain.meetups.usecase.CancelMeetupUseCase
import com.prod.domain.meetups.usecase.CreateMeetupUseCase
import com.prod.domain.meetups.usecase.GetActiveMeetupUseCase
import com.prod.domain.meetups.usecase.RespondToMeetupUseCase
import com.prod.domain.meetups.usecase.UpdateMeetupDetailsUseCase
import com.prod.domain.safety.model.Complaint
import com.prod.domain.safety.model.ComplaintReason
import com.prod.domain.safety.usecase.ReportUserUseCase
import com.prod.domain.session.usecase.GetCurrentUserIdUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.uuid.Uuid

class ChatViewModel(
    private val matchId: Uuid,
    private val getMatchUseCase: GetMatchUseCase,
    private val getMessagesUseCase: GetMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase,
    private val outgoingMessageRepository: OutgoingMessageRepository,
    private val reportUserUseCase: ReportUserUseCase,
    private val cashbackRepository: CashbackRepository,
    private val prefs: SharedPreferences,
    private val createMeetupUseCase: CreateMeetupUseCase,
    private val getActiveMeetupUseCase: GetActiveMeetupUseCase,
    private val respondToMeetupUseCase: RespondToMeetupUseCase,
    private val updateMeetupDetailsUseCase: UpdateMeetupDetailsUseCase,
    private val cancelMeetupUseCase: CancelMeetupUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ChatState(matchId = matchId.toString()))
    val state: StateFlow<ChatState> = _state.asStateFlow()

    private var pollingJob: Job? = null
    private var pollCount = 0
    private var confirmedMessages: List<Message> = emptyList()
    private var outgoingMessages: List<OutgoingMessage> = emptyList()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val userId = getCurrentUserIdUseCase()
            _state.update { it.copy(currentUserId = userId) }
            refreshVisibleMessages()
        }
        loadInitialData()
        loadCashbackOffer()
        loadActiveMeetup()
        startPolling()
        observeOutgoingMessages()
    }

    fun onInputChanged(text: String) {
        _state.update { it.copy(inputText = text, error = null) }
    }

    fun onRetry() {
        loadInitialData()
    }

    fun onRetryMessage(localId: String) {
        val outgoing = outgoingMessages.firstOrNull { it.localId == localId } ?: return
        viewModelScope.launch {
            sendViaRest(outgoing)
        }
    }

    fun onPromptSelected(prompt: String) {
        sendText(prompt)
    }

    fun onSendMessage() {
        sendText(_state.value.inputText)
    }

    private fun sendText(rawText: String) {
        val text = rawText.trim()
        val currentUserId = _state.value.currentUserId ?: return
        if (text.isEmpty()) return

        _state.update {
            it.copy(
                inputText = "",
                promptSuggestions = emptyList(),
                error = null
            )
        }

        val outgoing = OutgoingMessage(
            localId = Uuid.random().toString(),
            matchId = matchId,
            content = text,
            idempotencyKey = Uuid.random().toString(),
            createdAt = kotlin.time.Instant.fromEpochMilliseconds(System.currentTimeMillis()),
            status = OutgoingMessageStatus.PENDING,
            attemptCount = 0
        )

        viewModelScope.launch {
            outgoingMessageRepository.upsert(outgoing)
            refreshVisibleMessages(currentUserId = currentUserId)
            sendViaRest(outgoing)
        }
    }

    private fun observeOutgoingMessages() {
        viewModelScope.launch {
            outgoingMessageRepository.observeByMatch(matchId).collect { items ->
                outgoingMessages = items
                refreshVisibleMessages()
            }
        }
    }

    private fun loadInitialData() {
        if (_state.value.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            runSafeCatching {
                val match = getMatchUseCase(matchId)
                val messages = getMessagesUseCase(
                    matchId = matchId,
                    limit = PAGE_SIZE
                ).messages
                match to messages
            }.onSuccess { (match, messages) ->
                confirmedMessages = mergeMessages(emptyList(), messages)
                _state.update {
                    it.copy(
                        partnerName = match.profile.name,
                        partnerAge = match.profile.age,
                        partnerUserId = match.profile.id,
                        promptSuggestions = if (messages.isNotEmpty()) {
                            emptyList()
                        } else {
                            match.conversationStarters
                        },
                        isLoading = false,
                        error = null
                    )
                }
                refreshVisibleMessages()
            }.onFailure {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = ChatError.LOAD_FAILED
                    )
                }
            }
        }
    }

    private fun startPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                delay(POLL_INTERVAL_MS)
                fetchNewMessages()
                pollCount++
                if (pollCount % CASHBACK_POLL_EVERY == 0) {
                    loadCashbackOffer(isRefresh = true)
                }
            }
        }
    }

    private suspend fun fetchNewMessages() {
        val latestTimestamp = confirmedMessages.maxOfOrNull(Message::createdAt)

        runSafeCatching {
            getMessagesUseCase(
                matchId = matchId,
                after = latestTimestamp,
                limit = PAGE_SIZE
            ).messages
        }.onSuccess { messages ->
            if (messages.isEmpty()) return@onSuccess
            messages
                .filter { it.senderId == _state.value.currentUserId }
                .forEach(::confirmEchoedOutgoingMessage)
            confirmedMessages = mergeMessages(confirmedMessages, messages)
            refreshVisibleMessages()
            _state.update {
                it.copy(
                    promptSuggestions = emptyList()
                )
            }
        }.onFailure {
        }
    }

    private fun mergeMessages(
        current: List<Message>,
        incoming: List<Message>
    ): List<Message> {
        return (current + incoming)
            .associateBy(Message::id)
            .values
            .sortedBy { it.createdAt.toEpochMilliseconds() }
    }

    private suspend fun sendViaRest(outgoing: OutgoingMessage) {
        val attempt = outgoing.nextAttempt(status = OutgoingMessageStatus.RETRYING)
        outgoingMessageRepository.upsert(attempt)

        runSafeCatching {
            sendMessageUseCase(
                matchId = matchId,
                draft = MessageDraft(
                    content = outgoing.content,
                    idempotencyKey = outgoing.idempotencyKey
                )
            )
        }.onSuccess { message ->
            confirmDeliveredOutgoingMessage(attempt.localId, message)
        }.onFailure {
            outgoingMessageRepository.upsert(attempt.copy(status = OutgoingMessageStatus.FAILED))
        }
    }

    private fun confirmEchoedOutgoingMessage(message: Message) {
        val matched = outgoingMessages
            .filter { it.content == message.content }
            .minByOrNull { it.createdAt.toEpochMilliseconds() }
            ?: return

        confirmDeliveredOutgoingMessage(matched.localId, message)
    }

    private fun confirmDeliveredOutgoingMessage(localId: String, message: Message) {
        confirmedMessages = mergeMessages(confirmedMessages, listOf(message))
        outgoingMessages = outgoingMessages.filterNot { it.localId == localId }
        refreshVisibleMessages()
        viewModelScope.launch {
            outgoingMessageRepository.delete(localId)
        }
    }

    private fun refreshVisibleMessages(currentUserId: Uuid? = _state.value.currentUserId) {
        val resolvedCurrentUserId = currentUserId ?: return
        val confirmedItems = confirmedMessages.map { message ->
            ChatMessageItem(
                key = message.id.toString(),
                serverId = message.id,
                senderId = message.senderId,
                senderName = message.senderName,
                content = message.content,
                createdAt = message.createdAt,
                readAt = message.readAt
            )
        }
        val outgoingItems = outgoingMessages.map { outgoing ->
            ChatMessageItem(
                key = "local:${outgoing.localId}",
                localId = outgoing.localId,
                senderId = resolvedCurrentUserId,
                senderName = "",
                content = outgoing.content,
                createdAt = outgoing.createdAt,
                deliveryStatus = outgoing.status.toChatDeliveryStatus()
            )
        }

        _state.update {
            it.copy(
                messages = (confirmedItems + outgoingItems)
                    .sortedBy { item -> item.createdAt.toEpochMilliseconds() }
            )
        }
    }

    private fun loadActiveMeetup() {
        viewModelScope.launch {
            runSafeCatching {
                getActiveMeetupUseCase(matchId)
            }.onSuccess { meetup ->
                _state.update { it.copy(activeMeetup = meetup) }
            }.onFailure {
            }
        }
    }

    fun onCreateMeetup() {
        if (_state.value.isMeetupLoading || _state.value.activeMeetup != null) return
        _state.update { it.copy(isMeetupLoading = true) }

        viewModelScope.launch {
            runSafeCatching {
                createMeetupUseCase(matchId)
            }.onSuccess { meetup ->
                _state.update { it.copy(activeMeetup = meetup, isMeetupLoading = false) }
                loadCashbackOffer(isRefresh = true)
            }.onFailure {
                _state.update { it.copy(isMeetupLoading = false, snackbar = ChatSnackbarMessage.MeetupError) }
            }
        }
    }

    fun onAcceptMeetup() {
        val meetup = _state.value.activeMeetup ?: return
        if (_state.value.isMeetupLoading) return
        _state.update { it.copy(isMeetupLoading = true) }

        viewModelScope.launch {
            runSafeCatching {
                respondToMeetupUseCase(matchId, meetup.id, accept = true)
            }.onSuccess { updated ->
                _state.update { it.copy(activeMeetup = updated, isMeetupLoading = false) }
                loadCashbackOffer(isRefresh = true)
            }.onFailure {
                _state.update { it.copy(isMeetupLoading = false, snackbar = ChatSnackbarMessage.MeetupError) }
            }
        }
    }

    fun onDeclineMeetup() {
        val meetup = _state.value.activeMeetup ?: return
        if (_state.value.isMeetupLoading) return
        _state.update { it.copy(isMeetupLoading = true) }

        viewModelScope.launch {
            runSafeCatching {
                respondToMeetupUseCase(matchId, meetup.id, accept = false)
            }.onSuccess { updated ->
                _state.update { it.copy(activeMeetup = updated, isMeetupLoading = false) }
            }.onFailure {
                _state.update { it.copy(isMeetupLoading = false, snackbar = ChatSnackbarMessage.MeetupError) }
            }
        }
    }

    fun onCancelMeetup() {
        val meetup = _state.value.activeMeetup ?: return
        if (_state.value.isMeetupLoading) return
        _state.update { it.copy(isMeetupLoading = true) }

        viewModelScope.launch {
            runSafeCatching {
                cancelMeetupUseCase(matchId, meetup.id)
            }.onSuccess { updated ->
                _state.update { it.copy(activeMeetup = updated, isMeetupLoading = false) }
            }.onFailure {
                _state.update { it.copy(isMeetupLoading = false, snackbar = ChatSnackbarMessage.MeetupError) }
            }
        }
    }

    fun onShowDateTimePicker() {
        _state.update { it.copy(showDateTimePicker = true) }
    }

    fun onDismissDateTimePicker() {
        _state.update { it.copy(showDateTimePicker = false) }
    }

    fun onDateTimeSelected(epochMillis: Long, hour: Int, minute: Int) {
        val meetup = _state.value.activeMeetup ?: return
        _state.update { it.copy(showDateTimePicker = false, isMeetupLoading = true) }

        val calendar = java.util.Calendar.getInstance().apply {
            timeInMillis = epochMillis
            set(java.util.Calendar.HOUR_OF_DAY, hour)
            set(java.util.Calendar.MINUTE, minute)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val instant = kotlin.time.Instant.fromEpochMilliseconds(calendar.timeInMillis)

        viewModelScope.launch {
            runSafeCatching {
                updateMeetupDetailsUseCase(matchId, meetup.id, MeetupDetails(dateTime = instant))
            }.onSuccess { updated ->
                _state.update { it.copy(activeMeetup = updated, isMeetupLoading = false) }
            }.onFailure {
                _state.update { it.copy(isMeetupLoading = false, snackbar = ChatSnackbarMessage.MeetupError) }
            }
        }
    }

    fun onLocationSelected(latitude: Double, longitude: Double, placeName: String) {
        val meetup = _state.value.activeMeetup ?: return
        _state.update { it.copy(showLocationPicker = false, isMeetupLoading = true) }

        viewModelScope.launch {
            runSafeCatching {
                updateMeetupDetailsUseCase(
                    matchId,
                    meetup.id,
                    MeetupDetails(latitude = latitude, longitude = longitude, placeName = placeName)
                )
            }.onSuccess { updated ->
                _state.update { it.copy(activeMeetup = updated, isMeetupLoading = false) }
            }.onFailure {
                _state.update { it.copy(isMeetupLoading = false, snackbar = ChatSnackbarMessage.MeetupError) }
            }
        }
    }

    fun onShowLocationPicker() {
        _state.update { it.copy(showLocationPicker = true) }
    }

    fun onDismissLocationPicker() {
        _state.update { it.copy(showLocationPicker = false) }
    }

    

    private fun loadCashbackOffer(isRefresh: Boolean = false) {
        viewModelScope.launch {
            val offer = runSafeCatching { cashbackRepository.getOffer(matchId.toString()) }.getOrNull()
            val dismissed = offer != null && withContext(Dispatchers.IO) { isOfferDismissed(offer.id.toString()) }
            _state.update {
                it.copy(
                    cashbackOffer = offer,
                    cashbackDismissed = if (dismissed) {
                        true
                    } else if (isRefresh) {
                        false
                    } else {
                        offer?.status == CashbackStatus.CLAIMED
                    }
                )
            }
        }
    }

    fun onChatResumed() {
        loadCashbackOffer(isRefresh = true)
        loadActiveMeetup()
    }

    fun onDismissCashback() {
        val offerId = _state.value.cashbackOffer?.id?.toString()
        if (offerId != null) {
            prefs.edit { putBoolean("$DISMISSED_PREFIX$offerId", true) }
        }
        _state.update { it.copy(cashbackDismissed = true) }
    }

    private fun isOfferDismissed(offerId: String): Boolean {
        return prefs.getBoolean("$DISMISSED_PREFIX$offerId", false)
    }

    

    fun onReport() {
        val targetId = _state.value.partnerUserId ?: return
        _state.update {
            it.copy(
                report = ReportState(isVisible = true, targetUserId = targetId),
                snackbar = null
            )
        }
    }

    fun onReasonSelected(reason: ComplaintReason) {
        _state.update {
            it.copy(report = it.report.copy(selectedReason = reason, details = ""))
        }
    }

    fun onDetailsChanged(details: String) {
        if (details.length > MAX_DETAILS_LENGTH) return
        _state.update { it.copy(report = it.report.copy(details = details)) }
    }

    fun onSubmitReport() {
        val complaint = _state.value.report.toComplaintOrNull() ?: return

        _state.update {
            it.copy(
                report = it.report.copy(isSubmitting = true),
                snackbar = null
            )
        }

        viewModelScope.launch {
            runSafeCatching {
                reportUserUseCase(complaint)
            }.onSuccess {
                _state.update {
                    it.copy(
                        report = ReportState(),
                        snackbar = ChatSnackbarMessage.ReportSuccess
                    )
                }
            }.onFailure {
                _state.update {
                    it.copy(
                        report = it.report.copy(isSubmitting = false),
                        snackbar = ChatSnackbarMessage.ReportError
                    )
                }
            }
        }
    }

    fun onDismissReport() {
        _state.update { it.copy(report = ReportState()) }
    }

    fun onSnackbarDismissed() {
        _state.update { it.copy(snackbar = null) }
    }

    private fun ReportState.toComplaintOrNull(): Complaint? {
        if (isSubmitting) return null
        val reportTargetUserId = targetUserId ?: return null
        val reportReason = selectedReason ?: return null
        val normalizedDetails = details.trim()

        if (reportReason == ComplaintReason.OTHER && normalizedDetails.isBlank()) return null

        return Complaint(
            targetUserId = reportTargetUserId,
            reason = reportReason,
            details = normalizedDetails.takeIf { it.isNotEmpty() }
        )
    }

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
    }

    private companion object {
        const val POLL_INTERVAL_MS = 5_000L
        const val CASHBACK_POLL_EVERY = 3
        const val PAGE_SIZE = 100
        const val MAX_DETAILS_LENGTH = 300
        const val DISMISSED_PREFIX = "cashback_dismissed_"
    }
}

private fun OutgoingMessage.nextAttempt(status: OutgoingMessageStatus): OutgoingMessage {
    val now = kotlin.time.Instant.fromEpochMilliseconds(System.currentTimeMillis())
    return copy(
        status = status,
        attemptCount = attemptCount + 1,
        lastAttemptAt = now
    )
}

private fun OutgoingMessageStatus.toChatDeliveryStatus(): ChatDeliveryStatus = when (this) {
    OutgoingMessageStatus.PENDING -> ChatDeliveryStatus.PENDING
    OutgoingMessageStatus.SENDING -> ChatDeliveryStatus.SENDING
    OutgoingMessageStatus.RETRYING -> ChatDeliveryStatus.RETRYING
    OutgoingMessageStatus.FAILED -> ChatDeliveryStatus.FAILED
}
