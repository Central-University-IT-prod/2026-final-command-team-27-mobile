package com.prod.notifications.parser

import android.util.Log
import com.google.firebase.messaging.RemoteMessage
import com.prod.notifications.model.ChatPushPayload

object ChatPushPayloadParser {

    private const val TAG = "PushPayloadParser"

    private val SUPPORTED_TYPES = setOf("MESSAGE", "NEW_LIKE", "MATCH")

    private const val KEY_TYPE = "type"
    private const val KEY_MATCH_ID = "matchId"
    private const val KEY_SENDER_NAME = "senderName"
    private const val KEY_TITLE = "title"
    private const val KEY_BODY = "body"
    private const val KEY_PREVIEW = "preview"
    private const val KEY_CONTENT = "content"

    fun parse(message: RemoteMessage): ChatPushPayload? {
        val data = message.data

        Log.d(TAG, "parse: data=$data")

        if (data.isEmpty()) {
            Log.w(TAG, "parse: data payload is empty, returning null")
            return null
        }

        val type = data[KEY_TYPE]
        if (!isSupportedType(data)) {
            Log.w(TAG, "parse: unsupported type='$type', supported=$SUPPORTED_TYPES, returning null")
            return null
        }

        val payload = when (type) {
            "MESSAGE" -> parseMessagePayload(data)
            "MATCH" -> parseMatchPayload(data)
            "NEW_LIKE" -> parseNewLikePayload(data)
            else -> parseLegacyPayload(data)
        }

        if (payload == null) {
            Log.w(TAG, "parse: failed to create payload for type='$type'")
            return null
        }

        Log.d(TAG, "parse: success type='$type' payload=$payload")
        return payload
    }

    private fun isSupportedType(data: Map<String, String>): Boolean {
        val type = data[KEY_TYPE] ?: return true
        return type in SUPPORTED_TYPES
    }

    private fun resolvePreviewText(data: Map<String, String>): String {
        return data[KEY_BODY]
            ?: data[KEY_PREVIEW]
            ?: data[KEY_CONTENT]
            ?: ""
    }

    private fun parseMessagePayload(data: Map<String, String>): ChatPushPayload.Message? {
        val matchId = data[KEY_MATCH_ID]?.takeIf { it.isNotBlank() }
        if (matchId == null) {
            Log.w(TAG, "parseMessagePayload: missing matchId")
            return null
        }

        val senderName = data[KEY_SENDER_NAME]?.takeIf { it.isNotBlank() }
            ?: data[KEY_TITLE]?.takeIf { it.isNotBlank() }
        val preview = resolvePreviewText(data)

        if (senderName == null && preview.isBlank()) {
            Log.w(TAG, "parseMessagePayload: no senderName and no preview")
            return null
        }

        return ChatPushPayload.Message(
            matchId = matchId,
            senderName = senderName,
            preview = preview,
        )
    }

    private fun parseMatchPayload(data: Map<String, String>): ChatPushPayload.Match? {
        val matchId = data[KEY_MATCH_ID]?.takeIf { it.isNotBlank() }
        if (matchId == null) {
            Log.w(TAG, "parseMatchPayload: missing matchId")
            return null
        }

        return ChatPushPayload.Match(
            matchId = matchId,
            title = data[KEY_TITLE]?.takeIf { it.isNotBlank() },
            body = resolvePreviewText(data),
        )
    }

    private fun parseNewLikePayload(data: Map<String, String>): ChatPushPayload.NewLike {
        return ChatPushPayload.NewLike(
            title = data[KEY_TITLE]?.takeIf { it.isNotBlank() },
            body = resolvePreviewText(data),
        )
    }

    private fun parseLegacyPayload(data: Map<String, String>): ChatPushPayload? {
        val matchId = data[KEY_MATCH_ID]?.takeIf { it.isNotBlank() }
        if (matchId != null) {
            return parseMessagePayload(data)
        }

        val preview = resolvePreviewText(data)
        val title = data[KEY_TITLE]?.takeIf { it.isNotBlank() }
        if (title == null && preview.isBlank()) {
            return null
        }

        return ChatPushPayload.NewLike(
            title = title,
            body = preview,
        )
    }
}
