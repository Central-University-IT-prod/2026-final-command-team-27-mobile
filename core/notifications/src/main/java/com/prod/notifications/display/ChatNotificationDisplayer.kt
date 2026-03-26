package com.prod.notifications.display

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.prod.notifications.R
import com.prod.notifications.channel.NotificationChannels
import com.prod.notifications.lifecycle.AppVisibilityObserver
import com.prod.notifications.model.ChatPushPayload
import com.prod.notifications.navigation.PushIntents
class ChatNotificationDisplayer(
    private val context: Context,
    private val notificationChannels: NotificationChannels,
    private val appVisibilityObserver: AppVisibilityObserver,
) {

    fun show(payload: ChatPushPayload) {
        Log.d(TAG, "show: payload=$payload")

        if (shouldSuppress(payload)) {
            Log.d(TAG, "show: suppressed (app is in foreground)")
            return
        }
        if (!hasNotificationPermission()) {
            Log.w(TAG, "show: POST_NOTIFICATIONS permission not granted, skipping")
            return
        }

        notificationChannels.ensureCreated()

        val notification = buildNotification(payload)
        postNotification(payload.notificationId, notification)
        Log.d(TAG, "show: notification posted with id=${payload.notificationId}")
    }

    private fun buildNotification(
        payload: ChatPushPayload,
    ): Notification {
        return when (payload) {
            is ChatPushPayload.Message -> buildMessageNotification(payload)
            is ChatPushPayload.Match -> buildMatchNotification(payload)
            is ChatPushPayload.NewLike -> buildNewLikeNotification(payload)
        }
    }

    private fun buildMessageNotification(
        payload: ChatPushPayload.Message,
    ): Notification {
        val title = payload.senderName
            ?: context.getString(R.string.notification_chat_title_fallback)
        val text = payload.preview.ifBlank {
            context.getString(R.string.notification_chat_text_fallback)
        }

        val builder = NotificationCompat.Builder(
            context,
            NotificationChannels.CHAT_MESSAGES_CHANNEL_ID,
        )
            .setSmallIcon(R.drawable.ic_notification_chat)
            .setColor(ContextCompat.getColor(context, R.color.notification_accent))
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)

        PushIntents.createChatPendingIntent(context, payload.matchId)?.let { intent ->
            builder.setContentIntent(intent)
        }

        return builder.build()
    }

    private fun buildMatchNotification(
        payload: ChatPushPayload.Match,
    ): Notification {
        val title = payload.title
            ?: context.getString(R.string.notification_match_title_fallback)
        val text = payload.body.ifBlank {
            context.getString(R.string.notification_match_text_fallback)
        }

        val builder = NotificationCompat.Builder(
            context,
            NotificationChannels.MATCHES_CHANNEL_ID,
        )
            .setSmallIcon(R.drawable.ic_notification_chat)
            .setColor(ContextCompat.getColor(context, R.color.notification_accent))
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)

        PushIntents.createMatchPendingIntent(context, payload.matchId)?.let { intent ->
            builder.setContentIntent(intent)
        }

        return builder.build()
    }

    private fun buildNewLikeNotification(
        payload: ChatPushPayload.NewLike,
    ): Notification {
        val title = payload.title
            ?: context.getString(R.string.notification_like_title_fallback)
        val text = payload.body.ifBlank {
            context.getString(R.string.notification_like_text_fallback)
        }

        val builder = NotificationCompat.Builder(
            context,
            NotificationChannels.MATCHES_CHANNEL_ID,
        )
            .setSmallIcon(R.drawable.ic_notification_chat)
            .setColor(ContextCompat.getColor(context, R.color.notification_accent))
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)

        PushIntents.createLauncherPendingIntent(context)?.let { intent ->
            builder.setContentIntent(intent)
        }

        return builder.build()
    }

    private fun shouldSuppress(payload: ChatPushPayload): Boolean {
        val isInForeground = appVisibilityObserver.isForeground.value
        Log.d(TAG, "shouldSuppress: foreground=$isInForeground payload=$payload")
        return isInForeground
    }

    private fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true

        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        Log.d(TAG, "hasNotificationPermission: $granted (API ${Build.VERSION.SDK_INT})")
        return granted
    }

    @SuppressLint("MissingPermission")
    private fun postNotification(
        notificationId: Int,
        notification: Notification,
    ) {
        NotificationManagerCompat.from(context)
            .notify(notificationId, notification)
    }

    private companion object {
        const val TAG = "PushNotifDisplayer"
    }
}
