package com.prod.data.repository.auth

import com.prod.data.remote.PhotoUrlResolver
import com.prod.data.remote.TokenStorage
import com.prod.data.remote.generated.apis.AuthApi
import com.prod.data.remote.generated.models.LoginDto
import com.prod.data.remote.generated.models.RegisterDto
import com.prod.data.remote.generated.models.UserProfile
import com.prod.data.remote.generated.models.UserProfileResponseDto
import com.prod.data.testutil.RepositoryFixtures
import com.prod.data.testutil.successResponse
import com.prod.domain.auth.model.Credentials
import com.prod.domain.auth.model.Registration
import com.prod.domain.auth.model.Session
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.Profile
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class AuthRepositoryImplTest {

    private lateinit var authApi: AuthApi
    private lateinit var tokenStorage: TokenStorage
    private lateinit var photoUrlResolver: PhotoUrlResolver
    private lateinit var repository: AuthRepositoryImpl

    @Before
    fun setUp() {
        authApi = mockk(relaxed = true)
        tokenStorage = mockk(relaxed = true)
        photoUrlResolver = PhotoUrlResolver("https://example.com")
        repository = AuthRepositoryImpl(authApi, tokenStorage, photoUrlResolver)
    }

    @Test
    fun `register saves session and returns session`() = runTest {
        val registration = Registration(
            email = "new@example.com",
            password = "secret"
        )
        coEvery {
            authApi.register(
                RegisterDto(
                    email = registration.email,
                    password = registration.password
                )
            )
        } returns successResponse(
            RepositoryFixtures.authResponse(
                token = "registered-token",
                userId = RepositoryFixtures.userId,
                onboardingComplete = false
            )
        )

        val result = repository.register(registration)

        assertEquals(
            Session(
                token = "registered-token",
                userId = RepositoryFixtures.userId,
                onboardingComplete = false
            ),
            result
        )
        verify(exactly = 1) {
            tokenStorage.saveSession("registered-token", RepositoryFixtures.userId)
        }
    }

    @Test
    fun `login saves session and returns session`() = runTest {
        val credentials = Credentials(
            email = "user@example.com",
            password = "secret"
        )
        coEvery {
            authApi.login(
                LoginDto(
                    email = credentials.email,
                    password = credentials.password
                )
            )
        } returns successResponse(
            RepositoryFixtures.authResponse(
                token = "login-token",
                userId = RepositoryFixtures.partnerId,
                onboardingComplete = true
            )
        )

        val result = repository.login(credentials)

        assertEquals(
            Session(
                token = "login-token",
                userId = RepositoryFixtures.partnerId,
                onboardingComplete = true
            ),
            result
        )
        verify(exactly = 1) {
            tokenStorage.saveSession("login-token", RepositoryFixtures.partnerId)
        }
    }

    @Test
    fun `get current profile returns mapped profile`() = runTest {
        every { tokenStorage.requireToken() } returns RepositoryFixtures.token
        coEvery { authApi.getCurrentUser() } returns successResponse(
            RepositoryFixtures.userProfileResponse(
                RepositoryFixtures.userProfile(
                    id = RepositoryFixtures.userId,
                    email = "user@example.com",
                    name = "Alex",
                    gender = UserProfile.Gender.MALE,
                    lookingFor = listOf(UserProfile.LookingFor.FEMALE),
                    streak = 12,
                    onboardingComplete = true,
                    age = 29,
                    bio = "About Alex",
                    photoUrl = "https://example.com/photo.jpg"
                )
            )
        )

        val result = repository.getCurrentProfile()

        assertEquals(
            Profile(
                id = RepositoryFixtures.userId,
                email = "user@example.com",
                name = "Alex",
                birthDate = RepositoryFixtures.birthDate,
                gender = Gender.MALE,
                lookingFor = listOf(Gender.FEMALE),
                streak = 12,
                onboardingComplete = true,
                createdAt = RepositoryFixtures.createdAt,
                age = 29,
                bio = "About Alex",
                photoUrl = "https://example.com/photo.jpg"
            ),
            result
        )
        verify(exactly = 1) { tokenStorage.requireToken() }
        coVerify(exactly = 1) { authApi.getCurrentUser() }
    }
}
