package com.prod.notifications.sync

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.prod.domain.push.usecase.SyncPushTokenUseCase
import com.prod.notifications.channel.NotificationChannels
import kotlinx.coroutines.tasks.await

class PushBootstrapper(
    private val context: Context,
    private val notificationChannels: NotificationChannels,
    private val syncPushTokenUseCase: SyncPushTokenUseCase,
) {

    suspend fun initialize() {
        Log.d(TAG, "initialize: creating notification channels")
        notificationChannels.ensureCreated()
        syncCurrentTokenIfPossible()
    }

    suspend fun syncCurrentTokenIfPossible() {
        if (!isFirebaseConfigured()) {
            Log.w(TAG, "Firebase is not configured. Push bootstrap skipped.")
            return
        }

        Log.d(TAG, "syncCurrentTokenIfPossible: Firebase configured, fetching token...")
        val token = fetchToken()
        if (token == null) {
            Log.e(TAG, "syncCurrentTokenIfPossible: failed to fetch FCM token")
            return
        }

        Log.d(TAG, "syncCurrentTokenIfPossible: got FCM token (length=${token.length}), syncing...")
        syncToken(token)
    }

    private fun isFirebaseConfigured(): Boolean {
        val apps = FirebaseApp.getApps(context)
        Log.d(TAG, "isFirebaseConfigured: existing apps=${apps.size}")
        if (apps.isNotEmpty()) return true

        val initialized = FirebaseApp.initializeApp(context) != null
        Log.d(TAG, "isFirebaseConfigured: initializeApp result=$initialized")
        return initialized
    }

    private suspend fun fetchToken(): String? {
        return runCatching {
            FirebaseMessaging.getInstance().token.await()
        }.onFailure { error ->
            Log.e(TAG, "fetchToken: failed", error)
        }.getOrNull()
    }

    private suspend fun syncToken(token: String) {
        runCatching {
            syncPushTokenUseCase(token)
        }
            .onSuccess { Log.d(TAG, "syncToken: successfully synced to backend") }
            .onFailure { error -> Log.e(TAG, "syncToken: failed to sync to backend", error) }
    }

    private companion object {
        const val TAG = "PushBootstrapper"
    }
}
