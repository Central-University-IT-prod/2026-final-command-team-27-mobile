package com.prod.match.app

import android.app.Application
import com.prod.auth.login.di.loginModule
import com.prod.auth.register.di.registerModule
import com.prod.chat.di.chatModule
import com.prod.chatlist.di.chatListModule
import com.prod.debugpanel.di.debugPanelModule
import com.prod.form.di.formModule
import com.prod.match.di.appModule
import com.prod.match.di.debugModule
import com.prod.match.di.domainModule
import com.prod.match.di.dataModule
import com.prod.match.di.networkModule
import com.prod.matching.di.matchingModule
import com.prod.meetup_verify.di.meetupVerifyModule
import com.prod.notifications.di.notificationsModule
import com.prod.notifications.lifecycle.AppVisibilityObserver
import com.prod.onboarding.di.onboardingModule
import com.prod.profile.di.profileModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin

class MatchApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MatchApplication)
            modules(
                appModule,
                domainModule,
                dataModule,
                debugModule,
                networkModule,
                notificationsModule,
                onboardingModule,
                loginModule,
                registerModule,
                formModule,
                matchingModule,
                chatListModule,
                chatModule,
                debugPanelModule,
                profileModule,
                meetupVerifyModule
            )
        }

        GlobalContext.get().get<AppVisibilityObserver>()
    }
}
