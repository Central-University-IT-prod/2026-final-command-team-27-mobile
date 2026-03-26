package com.prod.notifications.di

import com.prod.notifications.channel.NotificationChannels
import com.prod.notifications.display.ChatNotificationDisplayer
import com.prod.notifications.lifecycle.AppVisibilityObserver
import com.prod.notifications.navigation.PushNavigationCoordinator
import com.prod.notifications.permission.PushPermissionTracker
import com.prod.notifications.sync.PushBootstrapper
import com.prod.notifications.tracking.ForegroundChatTracker
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val notificationsModule = module {

    singleOf(::NotificationChannels)
    singleOf(::AppVisibilityObserver)
    singleOf(::ForegroundChatTracker)

    singleOf(::PushPermissionTracker)
    singleOf(::PushNavigationCoordinator)

    singleOf(::ChatNotificationDisplayer)
    singleOf(::PushBootstrapper)
}
