package com.prod.data.debug

import com.prod.data.debug.model.DebugLogCategory
import com.prod.data.debug.model.DebugLogEntry
import com.prod.data.debug.model.DebugLogLevel
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val MAX_LOG_ENTRIES = 250

interface DebugLogStore {
    val logs: StateFlow<List<DebugLogEntry>>

    fun log(entry: DebugLogEntry)

    fun clear()
}

class InMemoryDebugLogStore : DebugLogStore {
    private val _logs = MutableStateFlow<List<DebugLogEntry>>(emptyList())

    override val logs: StateFlow<List<DebugLogEntry>> = _logs.asStateFlow()

    override fun log(entry: DebugLogEntry) {
        _logs.value = listOf(entry) + _logs.value.take(MAX_LOG_ENTRIES - 1)
    }

    override fun clear() {
        _logs.value = emptyList()
    }
}

class DebugLogger(
    private val store: DebugLogStore
) {
    fun http(
        title: String,
        message: String,
        source: String,
        level: DebugLogLevel,
        method: String? = null,
        endpoint: String? = null,
        statusCode: Int? = null,
        details: String? = null,
        isMock: Boolean = false
    ) {
        store.log(
            DebugLogEntry(
                id = UUID.randomUUID().toString(),
                category = DebugLogCategory.HTTP,
                level = level,
                title = title,
                message = message,
                timestampMillis = System.currentTimeMillis(),
                source = source,
                details = details,
                method = method,
                endpoint = endpoint,
                statusCode = statusCode,
                isMock = isMock
            )
        )
    }

    fun client(
        title: String,
        message: String,
        source: String,
        level: DebugLogLevel = DebugLogLevel.INFO,
        details: String? = null,
        isMock: Boolean = false
    ) {
        store.log(
            DebugLogEntry(
                id = UUID.randomUUID().toString(),
                category = DebugLogCategory.CLIENT,
                level = level,
                title = title,
                message = message,
                timestampMillis = System.currentTimeMillis(),
                source = source,
                details = details,
                isMock = isMock
            )
        )
    }
}
