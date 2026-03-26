package com.prod.match.push

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prod.navigation.NavigationState
import com.prod.notifications.navigation.PushNavigationTarget
import com.prod.notifications.navigation.PushNavigationCoordinator
import org.koin.compose.koinInject

@Composable
fun PushNavigationEffect(
    navigationState: NavigationState,
    isMainReachable: Boolean,
    coordinator: PushNavigationCoordinator = koinInject(),
) {
    val pending by coordinator.pendingNavigation.collectAsStateWithLifecycle()

    LaunchedEffect(pending, isMainReachable) {
        val nav = pending ?: return@LaunchedEffect
        if (!isMainReachable) return@LaunchedEffect

        when (nav.target) {
            PushNavigationTarget.CHAT -> navigationState.openChat(nav.matchId)
            PushNavigationTarget.MATCH -> navigationState.openMatch(nav.matchId)
        }
        coordinator.clearPendingNavigation(nav)
    }
}
