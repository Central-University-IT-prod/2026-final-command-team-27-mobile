package com.prod.data.repository.auth

import com.prod.data.remote.generated.models.AuthTokensData
import com.prod.data.remote.generated.models.Gender as ApiGender
import com.prod.data.remote.generated.models.MyProfile
import com.prod.data.testutil.RepositoryFixtures
import com.prod.domain.auth.model.Session
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.Profile
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthMapperTest {

    @Test
    fun `authDataToSession maps auth data`() {
        val result = AuthMapper.authDataToSession(
            AuthTokensData(
                token = "session-token",
                userId = RepositoryFixtures.userId,
                onboardingComplete = false
            )
        )

        assertEquals(
            Session(
                token = "session-token",
                userId = RepositoryFixtures.userId,
                onboardingComplete = false
            ),
            result
        )
    }

    @Test
    fun `profileToDomain maps profile including nullable fields`() {
        val result = AuthMapper.profileToDomain(
            RepositoryFixtures.myProfile(
                gender = MyProfile.Gender.FEMALE,
                lookingFor = listOf(MyProfile.LookingFor.MALE, MyProfile.LookingFor.FEMALE),
                bio = null,
                photoUrl = null
            )
        )

        assertEquals(
            Profile(
                id = RepositoryFixtures.userId,
                email = "user@example.com",
                name = "Alex",
                birthDate = RepositoryFixtures.birthDate,
                gender = Gender.FEMALE,
                lookingFor = listOf(Gender.MALE, Gender.FEMALE),
                streak = 7,
                onboardingComplete = true,
                createdAt = RepositoryFixtures.createdAt,
                age = 29,
                bio = null,
                photoUrl = null
            ),
            result
        )
    }

    @Test
    fun `genderToDomain maps all api values`() {
        val result = ApiGender.entries.map(AuthMapper::genderToDomain)

        assertEquals(
            listOf(Gender.MALE, Gender.FEMALE),
            result
        )
    }

    @Test
    fun `genderToApi maps all domain values`() {
        val result = Gender.entries.map(AuthMapper::genderToApi)

        assertEquals(
            listOf(ApiGender.MALE, ApiGender.FEMALE),
            result
        )
    }
}
