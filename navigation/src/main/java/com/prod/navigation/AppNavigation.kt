package com.prod.navigation

import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute

private const val NAV_FADE_MS = 200

@Composable
fun AppNavigation(
    state: NavigationState,
    startDestination: Route,
    authStartDestination: Route = Route.Auth.Login,
    onboardingScreen: @Composable () -> Unit,
    loginScreen: @Composable () -> Unit,
    registerScreen: @Composable () -> Unit,
    formScreen: @Composable () -> Unit,
    mainTabsScreen: @Composable () -> Unit,
    chatDetailScreen: @Composable (matchId: String) -> Unit,
    meetupVerifyScreen: @Composable (matchId: String) -> Unit,
) {
    NavHost(
        navController = state.navHostController,
        startDestination = startDestination,
        enterTransition = { fadeIn(tween(delayMillis = NAV_FADE_MS)) },
        exitTransition = { fadeOut(snap(delayMillis = NAV_FADE_MS)) },
        popEnterTransition = { fadeIn(tween(delayMillis = NAV_FADE_MS)) },
        popExitTransition = { fadeOut(snap(delayMillis = NAV_FADE_MS)) }
    ) {
        composable<Route.Onboarding> {
            onboardingScreen()
        }

        navigation<Route.Auth.Root>(
            startDestination = authStartDestination
        ) {
            composable<Route.Auth.Login> {
                loginScreen()
            }

            composable<Route.Auth.Register> {
                registerScreen()
            }

            composable<Route.Auth.Form> {
                formScreen()
            }
        }

        composable<Route.Main.Root> {
            mainTabsScreen()
        }

        composable<Route.Main.ChatDetail> { entry ->
            val route = entry.toRoute<Route.Main.ChatDetail>()
            chatDetailScreen(route.matchId)
        }

        composable<Route.Main.MeetupVerify> { entry ->
            val route = entry.toRoute<Route.Main.MeetupVerify>()
            meetupVerifyScreen(route.matchId)
        }

    }
}
