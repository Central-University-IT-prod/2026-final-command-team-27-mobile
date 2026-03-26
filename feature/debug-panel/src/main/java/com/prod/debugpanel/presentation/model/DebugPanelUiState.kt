package com.prod.debugpanel.presentation.model

import com.prod.data.debug.model.DebugDataSource
import com.prod.data.debug.model.DebugDomain
import com.prod.data.debug.model.DebugLogCategory
import com.prod.data.debug.model.DebugLogEntry

data class DebugPanelUiState(
    val title: String = "Дебаг-панель",
    val subtitle: String = "Дебаг-панель и клиентская диагностика",
    val domains: List<DebugDomainState> = emptyList(),
    val logs: List<DebugLogEntry> = emptyList(),
    val summary: List<DebugSummaryItem> = emptyList(),
    val overallScore: String = "100%",
    val activeMockCount: Int = 0,
    val snackbarMessage: String? = null
)

data class DebugDomainState(
    val domain: DebugDomain,
    val source: DebugDataSource,
    val selectedPresetId: String? = null,
    val presets: List<DebugJsonPresetUiState> = emptyList()
)

data class DebugSummaryItem(
    val title: String,
    val value: String,
    val hint: String
)

data class DebugJsonPresetUiState(
    val id: String,
    val title: String
)

enum class DebugLogFilter(
    val title: String
) {
    ALL("Все"),
    HTTP("HTTP"),
    CLIENT("Клиент")
}

fun DebugLogFilter.matches(entry: DebugLogEntry): Boolean = when (this) {
    DebugLogFilter.ALL -> true
    DebugLogFilter.HTTP -> entry.category == DebugLogCategory.HTTP
    DebugLogFilter.CLIENT -> entry.category == DebugLogCategory.CLIENT
}
