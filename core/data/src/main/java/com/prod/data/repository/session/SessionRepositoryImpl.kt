package com.prod.data.repository.session

import android.util.Base64
import com.prod.data.remote.TokenStorage
import com.prod.domain.session.repository.SessionRepository
import kotlin.uuid.Uuid
import org.json.JSONObject

class SessionRepositoryImpl(
    private val tokenStorage: TokenStorage
) : SessionRepository {

    override fun getToken(): String? = tokenStorage.getToken()

    override fun getCurrentUserId(): Uuid? = tokenStorage.getUserId()

    override fun isSessionValid(): Boolean {
        val token = tokenStorage.getToken() ?: return false
        return !isJwtExpired(token)
    }

    override fun isAuthenticated(): Boolean = tokenStorage.getToken() != null

    override fun clearSession() {
        tokenStorage.clearSession()
    }

    private fun isJwtExpired(token: String): Boolean {
        return try {
            val parts = token.split(".")
            if (parts.size != JWT_PARTS) return true

            val payloadBytes = Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_PADDING)
            val payload = JSONObject(String(payloadBytes, Charsets.UTF_8))
            val exp = payload.getLong("exp")

            System.currentTimeMillis() / MILLIS_IN_SECOND >= exp
        } catch (_: Exception) {
            true
        }
    }

    private companion object {
        const val JWT_PARTS = 3
        const val MILLIS_IN_SECOND = 1000L
    }
}
