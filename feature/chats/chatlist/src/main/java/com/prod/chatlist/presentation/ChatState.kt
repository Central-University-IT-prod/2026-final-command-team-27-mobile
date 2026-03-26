package com.prod.chatlist.presentation

import com.prod.domain.matches.model.Match

data class ChatState(
    val matchedUsers: List<Match> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val hasError: Boolean = false
)
