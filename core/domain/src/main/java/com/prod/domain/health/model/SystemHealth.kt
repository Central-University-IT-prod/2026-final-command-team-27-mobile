package com.prod.domain.health.model

data class SystemHealth(
    val overall: State,
    val storage: Availability,
    val matching: Availability? = null,
    val uptimeSeconds: Int,
    val version: String? = null
) {
    enum class State {
        OK,
        DEGRADED,
        ERROR
    }

    enum class Availability {
        AVAILABLE,
        UNAVAILABLE
    }
}
