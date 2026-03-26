package com.prod.domain.push.repository

interface PushTokenRepository {
    suspend fun syncToken(token: String)
    fun clearLocalState()
}
