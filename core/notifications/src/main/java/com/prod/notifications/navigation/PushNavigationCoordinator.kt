package com.prod.notifications.navigation

import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PushNavigationCoordinator {

    private val _pendingNavigation =
        MutableStateFlow<PendingPushNavigation?>(null)

    val pendingNavigation: StateFlow<PendingPushNavigation?> =
        _pendingNavigation.asStateFlow()

    fun handleIntent(intent: Intent?) {
        val navigation = PushIntents.extractNavigation(intent)
            ?: return
        _pendingNavigation.value = navigation
    }

    fun clearPendingNavigation(navigation: PendingPushNavigation) {
        _pendingNavigation.update { current ->
            if (current == navigation) null else current
        }
    }
}
