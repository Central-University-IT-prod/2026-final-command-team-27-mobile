package com.prod.match.di

import com.prod.match.navigation.StartupViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::StartupViewModel)
}
