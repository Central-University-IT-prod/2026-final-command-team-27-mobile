package com.prod.auth.register.di

import com.prod.auth.register.presentation.RegisterViewModel
import com.prod.domain.auth.usecase.RegisterUseCase
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

class RegisterModuleTest {

    private lateinit var koinApplication: KoinApplication

    @Before
    fun setUp() {
        stopKoin()
        koinApplication = startKoin {
            modules(
                module {
                    single { mockk<RegisterUseCase>() }
                },
                registerModule
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `can resolve RegisterViewModel`() {
        val viewModel = koinApplication.koin.get<RegisterViewModel>()

        assertNotNull(viewModel)
    }
}
