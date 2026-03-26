package com.prod.match.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.prod.auth.login.presentation.LoginScreen
import com.prod.auth.register.presentation.RegisterScreen
import com.prod.chat.presentation.ChatScreen
import com.prod.designkit.components.feedback.DesignKitOfflineBanner
import com.prod.designkit.DesignKitTheme
import com.prod.domain.session.model.AuthState
import com.prod.form.presentation.FormScreen
import com.prod.meetup_verify.presentation.MeetupVerifyScreen
import com.prod.match.push.PushNavigationEffect
import com.prod.match.push.PushSetupEffect
import com.prod.match.network.rememberNetworkAvailable
import com.prod.match.R
import com.prod.navigation.AppNavigation
import com.prod.navigation.Route
import com.prod.navigation.rememberNavigationState
import com.prod.notifications.tracking.ForegroundChatTracker
import com.prod.onboarding.presentation.OnboardingScreen
import androidx.compose.ui.res.stringResource
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun RootScreen() {
    val startupViewModel: StartupViewModel = koinViewModel()
    val startupState by startupViewModel.state.collectAsStateWithLifecycle()

    when (val state = startupState) {
        StartupState.Loading -> SplashScreen()
        is StartupState.Ready -> AppContent(state = state)
    }
}

@Composable
private fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DesignKitTheme.color.background)
    )
}

@Composable
private fun AppContent(state: StartupState.Ready) {
    val navigationState = rememberNavigationState()
    val foregroundChatTracker: ForegroundChatTracker = koinInject()
    val isNetworkAvailable = rememberNetworkAvailable()

    var isMainReachable by remember {
        mutableStateOf(state.authState is AuthState.Authenticated)
    }

    PushNavigationEffect(
        navigationState = navigationState,
        isMainReachable = isMainReachable,
    )

    val startDestination = remember(state) {
        when {
            !state.introCompleted -> Route.Onboarding
            state.authState is AuthState.Authenticated -> Route.Main.Root
            state.authState is AuthState.ProfileSetupRequired -> Route.Auth.Root
            else -> Route.Auth.Root
        }
    }

    val authStartDestination = remember(state) {
        if (state.authState is AuthState.ProfileSetupRequired) Route.Auth.Form
        else Route.Auth.Login
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AppNavigation(
            state = navigationState,
            startDestination = startDestination,
            authStartDestination = authStartDestination,
            onboardingScreen = {
                OnboardingScreen(
                    onComplete = {
                        navigationState.navigateToAuth()
                    }
                )
            },
            loginScreen = {
                LoginScreen(
                    onNavigateToRegister = {
                        navigationState.navigateAndReplace(
                            route = Route.Auth.Register,
                            popUpRoute = Route.Auth.Login
                        )
                    },
                    onLogin = { onboardingComplete ->
                        if (onboardingComplete) {
                            navigationState.navigateToMain()
                        } else {
                            navigationState.navigateToForm()
                        }
                    }
                )
            },
            registerScreen = {
                RegisterScreen(
                    onNavigateToLogin = {
                        navigationState.navigateAndReplace(
                            route = Route.Auth.Login,
                            popUpRoute = Route.Auth.Register
                        )
                    },
                    onRegister = {
                        navigationState.navigateToForm()
                    }
                )
            },
            formScreen = {
                FormScreen(
                    onFormComplete = {
                        navigationState.navigateToMain()
                    }
                )
            },
            mainTabsScreen = {
                DisposableEffect(Unit) {
                    isMainReachable = true
                    onDispose { }
                }

                PushSetupEffect()

                MainTabsScreen(
                    onChatClick = { matchId ->
                        navigationState.openChat(matchId.toString())
                    },
                    onLogout = {
                        isMainReachable = false
                        navigationState.navigateAfterLogout()
                    }
                )
            },
            chatDetailScreen = { matchId ->
                ChatScreen(
                    matchId = matchId,
                    isNetworkAvailable = isNetworkAvailable,
                    onNavigateBack = {
                        navigationState.navHostController.popBackStack()
                    },
                    onNavigateToMeetupVerify = { mId ->
                        navigationState.openMeetupVerify(mId)
                    },
                    onChatVisibilityChanged = { activeMatchId ->
                        if (activeMatchId != null) {
                            foregroundChatTracker.setActiveMatch(activeMatchId)
                        } else {
                            foregroundChatTracker.clearActiveMatch(matchId)
                        }
                    }
                )
            },
            meetupVerifyScreen = { matchId ->
                MeetupVerifyScreen(
                    matchId = matchId,
                    onNavigateBack = {
                        navigationState.navHostController.popBackStack()
                    },
                    onVerified = {
                        navigationState.navHostController.popBackStack()
                    }
                )
            },
        )

        if (!isNetworkAvailable) {
            DesignKitOfflineBanner(
                message = stringResource(R.string.global_no_internet_banner),
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(DesignKitTheme.spacing.md)
            )
        }
    }
}
