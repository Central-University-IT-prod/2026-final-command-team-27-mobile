package com.prod.data.remote

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlin.uuid.Uuid

class TokenStorage(private val prefs: SharedPreferences) {

    fun getToken(): String? = prefs.getString(KEY, null)

    fun getUserId(): Uuid? =
        prefs.getString(USER_ID_KEY, null)
            ?.let { storedUserId ->
                runCatching { Uuid.parse(storedUserId) }.getOrNull()
            }

    fun saveSession(token: String, userId: Uuid) {
        prefs.edit {
            putString(KEY, token)
            putString(USER_ID_KEY, userId.toString())
        }
    }

    fun clearSession() {
        prefs.edit {
            remove(KEY)
            remove(USER_ID_KEY)
        }
    }

    fun requireToken(): String =
        getToken() ?: throw IllegalStateException("Authentication required but no token available")

    fun requireUserId(): Uuid =
        getUserId() ?: throw IllegalStateException("Authentication required but no user id available")

    companion object {
        private const val KEY = "auth_token"
        private const val USER_ID_KEY = "auth_user_id"
    }
}
