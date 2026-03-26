package com.prod.data.repository.auth

import com.prod.data.remote.PhotoUrlResolver
import com.prod.data.remote.TokenStorage
import com.prod.data.remote.applyToken
import com.prod.data.remote.bodyOrThrow
import com.prod.data.remote.generated.apis.AuthApi
import com.prod.data.remote.generated.models.LoginDto
import com.prod.data.remote.generated.models.RegisterDto
import com.prod.domain.auth.model.Credentials
import com.prod.domain.auth.model.Registration
import com.prod.domain.auth.model.Session
import com.prod.domain.auth.repository.AuthRepository
import com.prod.domain.profile.model.Profile

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage,
    private val photoUrlResolver: PhotoUrlResolver
) : AuthRepository {

    override suspend fun register(registration: Registration): Session {
        val response = authApi.register(
            RegisterDto(
                email = registration.email,
                password = registration.password
            )
        ).bodyOrThrow()

        val session = AuthMapper.authDataToSession(response.data)
        tokenStorage.saveSession(session.token, session.userId)
        return session
    }

    override suspend fun login(credentials: Credentials): Session {
        val response = authApi.login(
            LoginDto(
                email = credentials.email,
                password = credentials.password
            )
        ).bodyOrThrow()

        val session = AuthMapper.authDataToSession(response.data)
        tokenStorage.saveSession(session.token, session.userId)
        return session
    }

    override suspend fun getCurrentProfile(): Profile {
        authApi.applyToken(tokenStorage)
        val response = authApi.getCurrentUser().bodyOrThrow()
        return AuthMapper.userProfileToDomain(response.data, photoUrlResolver)
    }
}
