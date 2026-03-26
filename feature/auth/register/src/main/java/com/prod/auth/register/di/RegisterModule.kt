package com.prod.auth.register.di

import com.prod.auth.register.presentation.RegisterViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val registerModule = module {
    viewModelOf(::RegisterViewModel)
}