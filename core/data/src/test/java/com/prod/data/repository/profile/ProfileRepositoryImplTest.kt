package com.prod.data.repository.profile

import com.prod.data.remote.PhotoUrlResolver
import com.prod.data.remote.TokenStorage
import com.prod.data.remote.generated.apis.ProfileApi
import com.prod.data.remote.generated.models.OnboardingDto
import com.prod.data.remote.generated.models.UpdateProfileDto
import com.prod.data.testutil.RepositoryFixtures
import com.prod.data.testutil.successResponse
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.Profile
import com.prod.domain.profile.model.ProfileChanges
import com.prod.domain.profile.model.ProfileDraft
import com.prod.domain.profile.model.ProfilePhoto
import io.ktor.http.HttpHeaders
import io.ktor.client.request.forms.FormPart
import io.ktor.client.request.forms.InputProvider
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProfileRepositoryImplTest {

    private lateinit var profileApi: ProfileApi
    private lateinit var tokenStorage: TokenStorage
    private lateinit var photoUrlResolver: PhotoUrlResolver
    private lateinit var repository: ProfileRepositoryImpl

    @Before
    fun setUp() {
        profileApi = mockk(relaxed = true)
        tokenStorage = mockk(relaxed = true)
        photoUrlResolver = PhotoUrlResolver("https://example.com")
        every { tokenStorage.requireToken() } returns RepositoryFixtures.token
        repository = ProfileRepositoryImpl(profileApi, tokenStorage, photoUrlResolver)
    }

    @Test
    fun `complete onboarding sends request and returns mapped profile`() = runTest {
        val requestSlot = slot<OnboardingDto>()
        coEvery { profileApi.completeOnboarding(capture(requestSlot)) } returns successResponse(
            RepositoryFixtures.myProfileResponse(
                RepositoryFixtures.myProfile(
                    id = RepositoryFixtures.userId,
                    name = "Alex",
                    streak = 4,
                    bio = "About Alex"
                )
            )
        )

        val result = repository.completeOnboarding(
            ProfileDraft(
                name = "Alex",
                birthDate = RepositoryFixtures.birthDate,
                gender = Gender.MALE,
                lookingFor = listOf(Gender.FEMALE),
                bio = "About Alex",
                lifestyleTags = listOf("morning_coffee", "evening_sport")
            )
        )

        assertEquals("Alex", requestSlot.captured.name)
        assertEquals(RepositoryFixtures.birthDate, requestSlot.captured.birthDate)
        assertEquals(OnboardingDto.Gender.MALE, requestSlot.captured.gender)
        assertEquals(listOf(OnboardingDto.LookingFor.FEMALE), requestSlot.captured.lookingFor)
        assertEquals("About Alex", requestSlot.captured.bio)
        assertEquals(setOf(OnboardingDto.SelectedTags.MORNING_COFFEE, OnboardingDto.SelectedTags.EVENING_SPORT), requestSlot.captured.selectedTags)
        assertEquals(expectedProfile(streak = 4, bio = "About Alex"), result)
        verify(exactly = 1) { tokenStorage.requireToken() }
    }

    @Test
    fun `update profile sends request and returns mapped profile`() = runTest {
        val requestSlot = slot<UpdateProfileDto>()
        coEvery { profileApi.updateProfile(capture(requestSlot)) } returns successResponse(
            RepositoryFixtures.myProfileResponse(
                RepositoryFixtures.myProfile(
                    streak = 9,
                    bio = "Updated bio"
                )
            )
        )

        val result = repository.updateProfile(
            ProfileChanges(
                name = "Alex Updated",
                birthDate = RepositoryFixtures.birthDate,
                bio = "Updated bio",
                lookingFor = listOf(Gender.FEMALE),
                selectedTags = listOf("morning_coffee", "evening_sport")
            )
        )

        assertEquals("Alex Updated", requestSlot.captured.name)
        assertEquals("Updated bio", requestSlot.captured.bio)
        assertEquals(listOf(UpdateProfileDto.LookingFor.FEMALE), requestSlot.captured.lookingFor)
        assertEquals(setOf(UpdateProfileDto.SelectedTags.MORNING_COFFEE, UpdateProfileDto.SelectedTags.EVENING_SPORT), requestSlot.captured.selectedTags)
        assertEquals(expectedProfile(streak = 9, bio = "Updated bio"), result)
        verify(exactly = 1) { tokenStorage.requireToken() }
    }

    @Test
    fun `update profile keeps nullable fields nullable in request`() = runTest {
        val requestSlot = slot<UpdateProfileDto>()
        coEvery { profileApi.updateProfile(capture(requestSlot)) } returns successResponse(
            RepositoryFixtures.myProfileResponse()
        )

        val result = repository.updateProfile(ProfileChanges())

        assertNull(requestSlot.captured.name)
        assertNull(requestSlot.captured.bio)
        assertNull(requestSlot.captured.lookingFor)
        assertNull(requestSlot.captured.selectedTags)
        assertEquals(expectedProfile(streak = 7, bio = "About Alex"), result)
        verify(exactly = 1) { tokenStorage.requireToken() }
    }

    @Test
    fun `upload photo sends multipart request and returns photo`() = runTest {
        val partSlot = slot<FormPart<InputProvider>>()
        coEvery { profileApi.uploadPhoto(capture(partSlot)) } returns successResponse(
            RepositoryFixtures.photoUploadResponse(url = "https://example.com/new-photo.png")
        )

        val result = repository.uploadPhoto(
            photoBytes = byteArrayOf(1, 2, 3),
            fileName = "avatar.png",
            contentType = "image/png"
        )

        val part = partSlot.captured
        val disposition = part.headers[HttpHeaders.ContentDisposition]!!
        assertTrue(disposition.contains("filename=\"avatar.png\""))
        assertEquals("image/png", part.headers[HttpHeaders.ContentType])
        assertEquals(ProfilePhoto(url = "https://example.com/new-photo.png"), result)
        verify(exactly = 1) { tokenStorage.requireToken() }
    }

    @Test
    fun `upload photo uses fallback content type when not provided`() = runTest {
        val partSlot = slot<FormPart<InputProvider>>()
        coEvery { profileApi.uploadPhoto(capture(partSlot)) } returns successResponse(
            RepositoryFixtures.photoUploadResponse(url = "https://example.com/without-type.png")
        )

        val result = repository.uploadPhoto(
            photoBytes = byteArrayOf(9, 8, 7),
            fileName = "avatar.jpg",
            contentType = null
        )

        val part = partSlot.captured
        val disposition = part.headers[HttpHeaders.ContentDisposition]!!
        assertTrue(disposition.contains("filename=\"avatar.jpg\""))
        assertEquals("application/octet-stream", part.headers[HttpHeaders.ContentType])
        assertEquals(ProfilePhoto(url = "https://example.com/without-type.png"), result)
        verify(exactly = 1) { tokenStorage.requireToken() }
    }

    private fun expectedProfile(
        streak: Int,
        bio: String
    ): Profile = Profile(
        id = RepositoryFixtures.userId,
        email = "user@example.com",
        name = "Alex",
        birthDate = RepositoryFixtures.birthDate,
        gender = Gender.MALE,
        lookingFor = listOf(Gender.FEMALE),
        streak = streak,
        onboardingComplete = true,
        createdAt = RepositoryFixtures.createdAt,
        age = 29,
        bio = bio,
        photoUrl = "https://example.com/photo.jpg"
    )
}
