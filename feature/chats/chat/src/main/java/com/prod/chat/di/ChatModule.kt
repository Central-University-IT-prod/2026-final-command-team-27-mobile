package com.prod.chat.di

import com.prod.chat.presentation.ChatViewModel
import kotlin.uuid.Uuid
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val chatModule = module {
    viewModel { params ->
        ChatViewModel(
            matchId = Uuid.parse(params.get<String>()),
            getMatchUseCase = get(),
            getMessagesUseCase = get(),
            sendMessageUseCase = get(),
            getCurrentUserIdUseCase = get(),
            outgoingMessageRepository = get(),
            reportUserUseCase = get(),
            cashbackRepository = get(),
            prefs = get(),
            createMeetupUseCase = get(),
            getActiveMeetupUseCase = get(),
            respondToMeetupUseCase = get(),
            updateMeetupDetailsUseCase = get(),
            cancelMeetupUseCase = get()
        )
    }
}
