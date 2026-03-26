package com.prod.debugpanel.di

import com.prod.debugpanel.presentation.DebugPanelViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val debugPanelModule = module {
    viewModelOf(::DebugPanelViewModel)
}
