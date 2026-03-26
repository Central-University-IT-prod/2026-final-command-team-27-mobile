package com.prod.meetup_verify.di

import com.prod.meetup_verify.presentation.MeetupVerifyViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val meetupVerifyModule = module {
    viewModel { params ->
        MeetupVerifyViewModel(
            matchId = params.get(),
            cashbackRepository = get()
        )
    }
}
