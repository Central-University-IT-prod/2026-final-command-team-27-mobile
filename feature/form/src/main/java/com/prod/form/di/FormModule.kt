package com.prod.form.di

import com.prod.form.presentation.FormViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val formModule = module {
    viewModelOf(::FormViewModel)
}
