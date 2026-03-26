package com.prod.notifications.tracking

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ForegroundChatTracker {

    private val _activeMatchId = MutableStateFlow<String?>(null)
    val activeMatchId: StateFlow<String?> = _activeMatchId.asStateFlow()

    fun setActiveMatch(matchId: String) {
        _activeMatchId.update { matchId }
    }

    fun clearActiveMatch(matchId: String? = null) {
        _activeMatchId.update { current ->
            if (matchId == null || current == matchId) null else current
        }
    }
}
