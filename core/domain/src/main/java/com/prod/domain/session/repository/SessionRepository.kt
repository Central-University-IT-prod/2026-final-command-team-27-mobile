package com.prod.domain.session.repository

import kotlin.uuid.Uuid

interface SessionRepository {
    fun getToken(): String?
    fun getCurrentUserId(): Uuid?
    fun isSessionValid(): Boolean
    fun isAuthenticated(): Boolean
    fun clearSession()
}
