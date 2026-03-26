package com.prod.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

class NavigationState(
    val navHostController: NavHostController
) {
    fun navigateToAuth() {
        navHostController.navigate(Route.Auth.Root) {
            popUpTo(Route.Onboarding) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun navigateTo(route: Route) {
        navHostController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun navigateAndReplace(route: Route, popUpRoute: Route) {
        navHostController.navigate(route) {
            popUpTo(popUpRoute) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun navigateToMain() {
        navHostController.navigate(Route.Main.Root) {
            popUpTo(Route.Auth.Root) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun navigateAfterLogout() {
        navHostController.navigate(Route.Auth.Root) {
            popUpTo(Route.Main.Root) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun navigateToForm() {
        navHostController.navigate(Route.Auth.Form) {
            popUpTo(Route.Auth.Root) { inclusive = false }
            launchSingleTop = true
        }
    }

    fun openChat(matchId: String) {
        navHostController.navigate(Route.Main.ChatDetail(matchId)) {
            popUpTo(Route.Main.Root) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openMatch(matchId: String) {
        openChat(matchId)
    }

    fun openMeetupVerify(matchId: String) {
        navHostController.navigate(Route.Main.MeetupVerify(matchId)) {
            launchSingleTop = true
        }
    }

    fun popBackStack() {
        navHostController.popBackStack()
    }
}

@Composable
fun rememberNavigationState(
    navHostController: NavHostController = rememberNavController()
): NavigationState {
    return NavigationState(navHostController)
}
