package com.prod.notifications.navigation

enum class PushNavigationTarget {
    CHAT,
    MATCH,
}

data class PendingPushNavigation(
    val matchId: String,
    val target: PushNavigationTarget,
    val nonce: Long,
)
