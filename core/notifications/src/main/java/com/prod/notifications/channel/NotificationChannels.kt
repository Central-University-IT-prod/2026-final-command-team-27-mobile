package com.prod.notifications.channel

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.getSystemService
import com.prod.notifications.R

class NotificationChannels(private val context: Context) {

    fun ensureCreated() {
        val manager = context.getSystemService<NotificationManager>()
            ?: return

        manager.createNotificationChannel(buildChatMessagesChannel())
        manager.createNotificationChannel(buildMatchesChannel())
    }

    private fun buildChatMessagesChannel(): NotificationChannel {
        return NotificationChannel(
            CHAT_MESSAGES_CHANNEL_ID,
            context.getString(R.string.notification_channel_messages_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(
                R.string.notification_channel_messages_description
            )
            enableLights(true)
            lightColor = context.getColor(R.color.notification_accent)
            setShowBadge(true)
        }
    }

    private fun buildMatchesChannel(): NotificationChannel {
        return NotificationChannel(
            MATCHES_CHANNEL_ID,
            context.getString(R.string.notification_channel_matches_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(
                R.string.notification_channel_matches_description
            )
            enableLights(true)
            lightColor = context.getColor(R.color.notification_accent)
            setShowBadge(true)
        }
    }

    companion object {
        const val CHAT_MESSAGES_CHANNEL_ID = "chat_messages"
        const val MATCHES_CHANNEL_ID = "matches"
    }
}
