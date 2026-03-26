@file:OptIn(ExperimentalUuidApi::class)

package com.prod.chat.presentation

import com.prod.domain.cashback.model.CashbackOffer
import com.prod.domain.meetups.model.Meetup
import com.prod.domain.safety.model.ComplaintReason
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

enum class ChatError {
    SEND_FAILED,
    LOAD_FAILED,
    MATCH_CLOSED
}

enum class ChatDeliveryStatus {
    PENDING,
    SENDING,
    RETRYING,
    FAILED
}

data class ChatMessageItem(
    val key: String,
    val serverId: Uuid? = null,
    val localId: String? = null,
    val senderId: Uuid,
    val senderName: String,
    val content: String,
    val createdAt: Instant,
    val readAt: Instant? = null,
    val deliveryStatus: ChatDeliveryStatus? = null
)

data class ChatState(
    val matchId: String = "",
    val messages: List<ChatMessageItem> = emptyList(),
    val promptSuggestions: List<String> = emptyList(),
    val partnerName: String = "",
    val partnerAge: Int = 0,
    val partnerUserId: Uuid? = null,
    val inputText: String = "",
    val currentUserId: Uuid? = null,
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val error: ChatError? = null,
    val report: ReportState = ReportState(),
    val snackbar: ChatSnackbarMessage? = null,
    val cashbackOffer: CashbackOffer? = null,
    val cashbackDismissed: Boolean = false,
    val activeMeetup: Meetup? = null,
    val isMeetupLoading: Boolean = false,
    val showDateTimePicker: Boolean = false,
    val showLocationPicker: Boolean = false
)

data class ReportState(
    val isVisible: Boolean = false,
    val targetUserId: Uuid? = null,
    val selectedReason: ComplaintReason? = null,
    val details: String = "",
    val isSubmitting: Boolean = false
)

sealed interface ChatSnackbarMessage {
    data object ReportSuccess : ChatSnackbarMessage
    data object ReportError : ChatSnackbarMessage
    data object CashbackSuccess : ChatSnackbarMessage
    data object MeetupError : ChatSnackbarMessage
}
