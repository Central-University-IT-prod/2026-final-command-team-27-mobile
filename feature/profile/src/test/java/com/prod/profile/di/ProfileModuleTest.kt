package com.prod.profile.di

import com.prod.domain.profile.repository.ProfileRepository
import com.prod.domain.profile.service.PhotoUploadSourceResolver
import com.prod.domain.profile.usecase.GetTagsUseCase
import com.prod.domain.profile.usecase.UpdateProfileUseCase
import com.prod.domain.profile.usecase.UploadPhotoUseCase
import com.prod.domain.session.usecase.LogoutUseCase
import com.prod.profile.presentation.ProfileViewModel
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

class ProfileModuleTest {

    private lateinit var koinApplication: KoinApplication

    @Before
    fun setUp() {
        stopKoin()
        koinApplication = startKoin {
            modules(
                module {
                    single { mockk<ProfileRepository>(relaxed = true) }
                    single { mockk<GetTagsUseCase>(relaxed = true) }
                    single { mockk<UpdateProfileUseCase>(relaxed = true) }
                    single { mockk<UploadPhotoUseCase>(relaxed = true) }
                    single { mockk<PhotoUploadSourceResolver>(relaxed = true) }
                    single { mockk<LogoutUseCase>(relaxed = true) }
                },
                profileModule
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `can resolve ProfileViewModel`() {
        val viewModel = koinApplication.koin.get<ProfileViewModel>()

        assertNotNull(viewModel)
    }
}
