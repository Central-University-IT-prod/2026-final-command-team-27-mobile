package com.prod.debugpanel.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.data.debug.DebugLogger
import com.prod.data.debug.DebugLogStore
import com.prod.data.debug.DebugPreferences
import com.prod.data.debug.json.DebugJsonApplyResult
import com.prod.data.debug.json.DebugJsonPresetManager
import com.prod.data.debug.model.DebugDataSource
import com.prod.data.debug.model.DebugDomain
import com.prod.data.debug.model.DebugLogCategory
import com.prod.data.debug.model.DebugLogLevel
import com.prod.debugpanel.presentation.model.DebugDomainState
import com.prod.debugpanel.presentation.model.DebugJsonPresetUiState
import com.prod.debugpanel.presentation.model.DebugPanelUiState
import com.prod.debugpanel.presentation.model.DebugSummaryItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn

class DebugPanelViewModel(
    private val debugPreferences: DebugPreferences,
    private val debugLogStore: DebugLogStore,
    private val debugLogger: DebugLogger,
    private val jsonPresetManager: DebugJsonPresetManager
) : ViewModel() {
    private val snackbarMessage = MutableStateFlow<String?>(null)

    val state = combine(
        debugPreferences.settings,
        debugLogStore.logs,
        snackbarMessage
    ) { settings, logs, snackbar ->
        val activeMocks = settings.activeMockCount()
        val activeJsonPresets = settings.activeJsonPresetCount()
        val lastError = logs.firstOrNull { it.level == DebugLogLevel.ERROR }
        DebugPanelUiState(
            domains = DebugDomain.entries.map { domain ->
                DebugDomainState(
                    domain = domain,
                    source = settings.sourceFor(domain),
                    selectedPresetId = settings.presetIdFor(domain),
                    presets = jsonPresetManager.getPresets(domain).map { preset ->
                        DebugJsonPresetUiState(
                            id = preset.id,
                            title = preset.title
                        )
                    }
                )
            },
            logs = logs,
            summary = listOf(
                DebugSummaryItem(
                    title = "Логи",
                    value = logs.size.toString(),
                    hint = "Сохранено событий"
                ),
                DebugSummaryItem(
                    title = "Моки",
                    value = activeMocks.toString(),
                    hint = "Активных режимов подмены"
                ),
                DebugSummaryItem(
                    title = "JSON",
                    value = activeJsonPresets.toString(),
                    hint = "Активных JSON-пресетов"
                ),
                DebugSummaryItem(
                    title = "HTTP",
                    value = logs.count { it.category == DebugLogCategory.HTTP }.toString(),
                    hint = "Сетевых записей"
                ),
                DebugSummaryItem(
                    title = "Ошибки",
                    value = lastError?.let { timeFormatter.format(Date(it.timestampMillis)) } ?: "Нет",
                    hint = "Последняя ошибка"
                )
            ),
            overallScore = if (logs.isEmpty() && activeMocks == 0) "50%" else "100%",
            activeMockCount = activeMocks,
            snackbarMessage = snackbar
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DebugPanelUiState()
    )

    fun onPanelOpened() {
        debugLogger.client(
            title = "Debug Panel",
            message = "Панель диагностики открыта",
            source = "DebugPanelViewModel",
            level = DebugLogLevel.INFO
        )
    }

    fun onSourceSelected(
        domain: DebugDomain,
        source: DebugDataSource
    ) {
        if (source == DebugDataSource.JSON_PRESET) {
            val presetId = debugPreferences.currentSettings().presetIdFor(domain)
            if (presetId == null) {
                snackbarMessage.value = "Сначала выбери JSON-пресет для ${domain.title.lowercase()}."
                return
            }

            when (jsonPresetManager.applyPreset(domain, presetId)) {
                is DebugJsonApplyResult.Success -> {
                }

                is DebugJsonApplyResult.Error -> {
                    snackbarMessage.value = "Некорректный формат JSON для ${domain.title.lowercase()}."
                    return
                }
            }
        }

        debugPreferences.updateSource(domain, source)
        debugLogger.client(
            title = "Data Source",
            message = "${domain.title}: ${source.toDisplayName()}",
            source = "DebugPanelViewModel",
            level = if (source == DebugDataSource.LIVE) {
                DebugLogLevel.SUCCESS
            } else {
                DebugLogLevel.WARNING
            },
            isMock = source != DebugDataSource.LIVE
        )
    }

    fun onJsonPresetSelected(
        domain: DebugDomain,
        presetId: String
    ) {
        when (val result = jsonPresetManager.applyPreset(domain, presetId)) {
            is DebugJsonApplyResult.Success -> {
                debugPreferences.updateJsonPreset(domain, result.presetId)
                debugPreferences.updateSource(domain, DebugDataSource.JSON_PRESET)
                debugLogger.client(
                    title = "JSON Preset",
                    message = "${domain.title}: выбран JSON-пресет",
                    source = "DebugPanelViewModel",
                    level = DebugLogLevel.SUCCESS,
                    isMock = true
                )
            }

            is DebugJsonApplyResult.Error -> {
                snackbarMessage.value = result.userMessage
            }
        }
    }

    fun onClearLogs() {
        debugLogStore.clear()
        debugLogger.client(
            title = "Debug Panel",
            message = "История логов очищена",
            source = "DebugPanelViewModel",
            level = DebugLogLevel.INFO
        )
    }

    fun onResetOverrides() {
        debugPreferences.reset()
        debugLogger.client(
            title = "Debug Panel",
            message = "Все override-режимы сброшены",
            source = "DebugPanelViewModel",
            level = DebugLogLevel.SUCCESS
        )
    }

    fun onSnackbarConsumed() {
        snackbarMessage.value = null
    }

    private companion object {
        val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    }
}

private fun DebugDataSource.toDisplayName(): String = when (this) {
    DebugDataSource.LIVE -> "Live API"
    DebugDataSource.MOCK -> "Моки"
    DebugDataSource.JSON_PRESET -> "JSON"
}
