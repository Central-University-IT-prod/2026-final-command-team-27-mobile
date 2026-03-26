package com.prod.form.di

import com.prod.domain.profile.usecase.CompleteOnboardingUseCase
import com.prod.domain.profile.usecase.GetTagsUseCase
import com.prod.domain.profile.usecase.UploadPhotoUseCase
import com.prod.domain.profile.service.PhotoUploadSourceResolver
import com.prod.form.presentation.FormViewModel
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

class FormModuleTest {

    private lateinit var koinApplication: KoinApplication

    @Before
    fun setUp() {
        stopKoin()
        koinApplication = startKoin {
            modules(
                module {
                    single<UploadPhotoUseCase> {
                        mockk(relaxed = true)
                    }
                    single<CompleteOnboardingUseCase> {
                        mockk(relaxed = true)
                    }
                    single<PhotoUploadSourceResolver> {
                        mockk(relaxed = true)
                    }
                    single<GetTagsUseCase> {
                        mockk(relaxed = true)
                    }
                },
                formModule
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `can resolve FormViewModel`() {
        val viewModel = koinApplication.koin.get<FormViewModel>()

        assertNotNull(viewModel)
    }
}
