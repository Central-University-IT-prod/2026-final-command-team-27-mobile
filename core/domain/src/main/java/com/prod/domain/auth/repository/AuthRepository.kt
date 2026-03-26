package com.prod.domain.auth.repository

import com.prod.domain.auth.model.Credentials
import com.prod.domain.auth.model.Registration
import com.prod.domain.auth.model.Session
import com.prod.domain.profile.model.Profile

interface AuthRepository {
    suspend fun getCurrentProfile(): Profile

    suspend fun login(credentials: Credentials): Session

    suspend fun register(registration: Registration): Session
}
