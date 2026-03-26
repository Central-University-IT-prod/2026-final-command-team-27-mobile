package com.prod.match.di

import com.prod.domain.auth.usecase.GetCurrentProfileUseCase
import com.prod.domain.auth.usecase.LoginUseCase
import com.prod.domain.auth.usecase.RegisterUseCase
import com.prod.domain.conversations.usecase.GetMessagesUseCase
import com.prod.domain.conversations.usecase.SendMessageUseCase
import com.prod.domain.health.usecase.GetSystemHealthUseCase
import com.prod.domain.interactions.usecase.ReactUseCase
import com.prod.domain.meetups.usecase.CancelMeetupUseCase
import com.prod.domain.meetups.usecase.CreateMeetupUseCase
import com.prod.domain.meetups.usecase.GetActiveMeetupUseCase
import com.prod.domain.meetups.usecase.RespondToMeetupUseCase
import com.prod.domain.meetups.usecase.UpdateMeetupDetailsUseCase
import com.prod.domain.matches.usecase.CloseMatchUseCase
import com.prod.domain.matches.usecase.GetMatchUseCase
import com.prod.domain.matches.usecase.GetMatchesUseCase
import com.prod.domain.onboarding.usecase.GetOnboardingStepUseCase
import com.prod.domain.onboarding.usecase.UpdateOnboardingStepUseCase
import com.prod.domain.profile.usecase.CompleteOnboardingUseCase
import com.prod.domain.profile.usecase.GetTagsUseCase
import com.prod.domain.profile.usecase.UpdateProfileUseCase
import com.prod.domain.profile.usecase.UploadPhotoUseCase
import com.prod.domain.push.usecase.SyncPushTokenUseCase
import com.prod.domain.recommendations.usecase.GetRecommendationsUseCase
import com.prod.domain.safety.usecase.BlockUserUseCase
import com.prod.domain.safety.usecase.ReportUserUseCase
import com.prod.domain.session.usecase.CheckAuthStateUseCase
import com.prod.domain.session.usecase.IsAuthenticatedUseCase
import com.prod.domain.session.usecase.GetCurrentUserIdUseCase
import com.prod.domain.session.usecase.LogoutUseCase
import com.prod.domain.streak.usecase.GetStreakUseCase
import com.prod.domain.streak.usecase.IncrementStreakUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val domainModule = module {
    factoryOf(::GetOnboardingStepUseCase)
    factoryOf(::UpdateOnboardingStepUseCase)

    factoryOf(::GetCurrentProfileUseCase)
    factoryOf(::LoginUseCase)
    factoryOf(::RegisterUseCase)

    factoryOf(::GetMessagesUseCase)
    factoryOf(::SendMessageUseCase)

    factoryOf(::CreateMeetupUseCase)
    factoryOf(::GetActiveMeetupUseCase)
    factoryOf(::RespondToMeetupUseCase)
    factoryOf(::UpdateMeetupDetailsUseCase)
    factoryOf(::CancelMeetupUseCase)

    factoryOf(::GetSystemHealthUseCase)

    factoryOf(::ReactUseCase)

    factoryOf(::CloseMatchUseCase)
    factoryOf(::GetMatchesUseCase)
    factoryOf(::GetMatchUseCase)

    factoryOf(::CompleteOnboardingUseCase)
    factoryOf(::GetTagsUseCase)
    factoryOf(::UpdateProfileUseCase)
    factoryOf(::UploadPhotoUseCase)

    factoryOf(::SyncPushTokenUseCase)

    factoryOf(::GetRecommendationsUseCase)

    factoryOf(::BlockUserUseCase)
    factoryOf(::ReportUserUseCase)

    factoryOf(::CheckAuthStateUseCase)
    factoryOf(::GetCurrentUserIdUseCase)
    factoryOf(::IsAuthenticatedUseCase)
    factoryOf(::LogoutUseCase)

    factoryOf(::GetStreakUseCase)
    factoryOf(::IncrementStreakUseCase)
}
