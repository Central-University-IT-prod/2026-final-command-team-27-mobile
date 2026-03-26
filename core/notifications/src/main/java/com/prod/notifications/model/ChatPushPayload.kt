package com.prod.notifications.model

sealed interface ChatPushPayload {
    val matchId: String?
    val notificationId: Int

    data class Message(
        override val matchId: String,
        val senderName: String?,
        val preview: String
    ) : ChatPushPayload {
        override val notificationId: Int = "$matchId#message".hashCode()
    }

    data class Match(
        override val matchId: String,
        val title: String?,
        val body: String
    ) : ChatPushPayload {
        override val notificationId: Int = "$matchId#match".hashCode()
    }

    data class NewLike(
        val title: String?,
        val body: String
    ) : ChatPushPayload {
        override val matchId: String? = null
        override val notificationId: Int = "new_like#$body".hashCode()
    }
}
