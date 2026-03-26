package com.prod.data.repository.push

import android.content.SharedPreferences
import androidx.core.content.edit

class PushTokenLocalStore(
    private val prefs: SharedPreferences,
) {

    fun saveCurrentToken(token: String) {
        prefs.edit { putString(KEY_CURRENT_TOKEN, token) }
    }

    fun getCurrentToken(): String? {
        return prefs.getString(KEY_CURRENT_TOKEN, null)
    }

    fun saveLastSyncedState(
        token: String,
        userId: String,
    ) {
        prefs.edit {
            putString(KEY_LAST_SYNCED_TOKEN, token)
            putString(KEY_LAST_SYNCED_USER_ID, userId)
        }
    }

    fun getLastSyncedToken(): String? {
        return prefs.getString(KEY_LAST_SYNCED_TOKEN, null)
    }

    fun getLastSyncedUserId(): String? {
        return prefs.getString(KEY_LAST_SYNCED_USER_ID, null)
    }

    fun clearSyncedState() {
        prefs.edit {
            remove(KEY_LAST_SYNCED_TOKEN)
            remove(KEY_LAST_SYNCED_USER_ID)
        }
    }

    private companion object {
        const val KEY_CURRENT_TOKEN = "push_current_token"
        const val KEY_LAST_SYNCED_TOKEN = "push_last_synced_token"
        const val KEY_LAST_SYNCED_USER_ID = "push_last_synced_user_id"
    }
}
