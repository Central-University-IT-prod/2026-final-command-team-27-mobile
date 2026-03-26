package com.prod.auth.login.di

import com.prod.auth.login.presentation.LoginViewModel
import com.prod.domain.auth.usecase.LoginUseCase
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

class LoginModuleTest {

    private lateinit var koinApplication: KoinApplication

    @Before
    fun setUp() {
        stopKoin()
        koinApplication = startKoin {
            modules(
                module {
                    single { mockk<LoginUseCase>() }
                },
                loginModule
            )
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `can resolve LoginViewModel`() {
        val viewModel = koinApplication.koin.get<LoginViewModel>()

        assertNotNull(viewModel)
    }
}
