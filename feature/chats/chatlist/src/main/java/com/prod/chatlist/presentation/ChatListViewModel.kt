package com.prod.chatlist.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.data.remote.runSafeCatching
import com.prod.domain.matches.model.Match
import com.prod.domain.matches.model.MatchState
import com.prod.domain.matches.usecase.GetMatchesUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class ChatListViewModel(
    private val getMatchesUseCase: GetMatchesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state.asStateFlow()
    private var autoRefreshJob: Job? = null

    init {
        refresh()
        startAutoRefresh()
    }

    fun onScreenVisible() {
        refresh()
        startAutoRefresh()
    }

    fun onScreenHidden() {
        stopAutoRefresh()
    }

    fun startAutoRefresh() {
        if (autoRefreshJob?.isActive == true) return
        autoRefreshJob = viewModelScope.launch {
            while (isActive) {
                delay(AUTO_REFRESH_INTERVAL_MS)
                refresh()
            }
        }
    }

    fun stopAutoRefresh() {
        autoRefreshJob?.cancel()
        autoRefreshJob = null
    }

    fun refresh() {
        if (_state.value.isLoading || _state.value.isRefreshing) return
        val isFirstLoad = _state.value.matchedUsers.isEmpty()
        viewModelScope.launch {
            _state.update {
                if (isFirstLoad) {
                    it.copy(isLoading = true, hasError = false)
                } else {
                    it.copy(isRefreshing = true, hasError = false)
                }
            }

            runSafeCatching {
                getMatchesUseCase(
                    state = MatchState.ACTIVE,
                    limit = PAGE_SIZE
                ).matches
            }.onSuccess { matches ->
                _state.update {
                    it.copy(
                        matchedUsers = matches.sortedByDescending {
                            it.sortTimestamp()
                        },
                        isLoading = false,
                        isRefreshing = false,
                        hasError = false
                    )
                }
            }.onFailure {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        hasError = true
                    )
                }
            }
        }
    }

    private fun Match.sortTimestamp(): Long {
        return lastMessage?.createdAt?.toEpochMilliseconds()
            ?: createdAt.toEpochMilliseconds()
    }

    private companion object {
        const val PAGE_SIZE = 100
        const val AUTO_REFRESH_INTERVAL_MS = 10_000L
    }
}
