package com.prod.chatlist.di

import com.prod.chatlist.presentation.ChatListViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val chatListModule = module {
    viewModelOf(::ChatListViewModel)
}
