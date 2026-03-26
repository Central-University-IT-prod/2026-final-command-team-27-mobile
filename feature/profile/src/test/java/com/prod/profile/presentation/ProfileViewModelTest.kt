package com.prod.profile.presentation

import com.prod.core.testing.MainDispatcherRule
import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.repository.ProfileRepository
import com.prod.domain.profile.service.PhotoUploadSourceResolver
import com.prod.domain.profile.usecase.GetTagsUseCase
import com.prod.domain.profile.usecase.UpdateProfileUseCase
import com.prod.domain.profile.usecase.UploadPhotoUseCase
import com.prod.domain.session.usecase.LogoutUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var profileRepository: ProfileRepository
    private lateinit var getTagsUseCase: GetTagsUseCase
    private lateinit var updateProfileUseCase: UpdateProfileUseCase
    private lateinit var uploadPhotoUseCase: UploadPhotoUseCase
    private lateinit var photoUploadSourceResolver: PhotoUploadSourceResolver
    private lateinit var logoutUseCase: LogoutUseCase
    private lateinit var viewModel: ProfileViewModel

    @Before
    fun setUp() {
        profileRepository = mockk(relaxed = true)
        getTagsUseCase = mockk()
        updateProfileUseCase = mockk(relaxed = true)
        uploadPhotoUseCase = mockk(relaxed = true)
        photoUploadSourceResolver = mockk(relaxed = true)
        logoutUseCase = mockk(relaxed = true)
        coEvery { getTagsUseCase() } returns listOf(
            LifestyleTag(tag = "sport", label = "Спорт", emoji = "⚽"),
        )
        viewModel = ProfileViewModel(
            profileRepository,
            getTagsUseCase,
            updateProfileUseCase,
            uploadPhotoUseCase,
            photoUploadSourceResolver,
            logoutUseCase
        )
    }

    @Test
    fun `initial state is not editing`() = runTest {
        advanceUntilIdle()
        assertEquals(false, viewModel.state.value.isEditing)
    }
}
