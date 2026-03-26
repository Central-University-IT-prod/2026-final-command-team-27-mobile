package com.prod.matching.di

import com.prod.matching.presentation.MatchingViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val matchingModule = module {
    viewModelOf(::MatchingViewModel)
}
