package com.prod.notifications.service

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.prod.domain.push.usecase.SyncPushTokenUseCase
import com.prod.notifications.display.ChatNotificationDisplayer
import com.prod.notifications.parser.ChatPushPayloadParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class MatchFirebaseMessagingService :
    FirebaseMessagingService(),
    KoinComponent {

    private val syncPushTokenUseCase by inject<SyncPushTokenUseCase>()
    private val chatNotificationDisplayer by inject<ChatNotificationDisplayer>()

    private val serviceScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    override fun onMessageReceived(message: RemoteMessage) {
        Log.d(TAG, "onMessageReceived: from=${message.from}, data=${message.data}, " +
            "notification={title=${message.notification?.title}, body=${message.notification?.body}}")

        val payload = ChatPushPayloadParser.parse(message)
        if (payload == null) {
            Log.w(TAG, "onMessageReceived: parser returned null, notification dropped")
            return
        }

        Log.d(TAG, "onMessageReceived: parsed payload=$payload")
        chatNotificationDisplayer.show(payload)
    }

    override fun onNewToken(token: String) {
        Log.d(TAG, "onNewToken: received new FCM token (length=${token.length})")
        serviceScope.launch {
            runCatching { syncPushTokenUseCase(token) }
                .onSuccess { Log.d(TAG, "onNewToken: token synced successfully") }
                .onFailure { error ->
                    Log.e(TAG, "onNewToken: failed to sync token", error)
                }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private companion object {
        const val TAG = "MatchFirebaseService"
    }
}
