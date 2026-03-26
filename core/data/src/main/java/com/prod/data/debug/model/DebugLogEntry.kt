package com.prod.data.debug.model

data class DebugLogEntry(
    val id: String,
    val category: DebugLogCategory,
    val level: DebugLogLevel,
    val title: String,
    val message: String,
    val timestampMillis: Long,
    val source: String,
    val details: String? = null,
    val method: String? = null,
    val endpoint: String? = null,
    val statusCode: Int? = null,
    val isMock: Boolean = false
)

enum class DebugLogCategory {
    HTTP,
    CLIENT
}

enum class DebugLogLevel {
    INFO,
    SUCCESS,
    WARNING,
    ERROR
}
