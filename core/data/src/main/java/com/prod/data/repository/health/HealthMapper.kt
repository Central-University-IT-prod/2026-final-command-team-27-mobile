package com.prod.data.repository.health

import com.prod.data.remote.generated.models.HealthResponseDto
import com.prod.domain.health.model.SystemHealth

internal object HealthMapper {

    fun healthResponseToDomain(api: HealthResponseDto): SystemHealth = SystemHealth(
        overall = statusToDomain(api.status),
        storage = dbToDomain(api.db),
        matching = api.ml?.let { mlToDomain(it) },
        uptimeSeconds = api.uptime.toInt(),
        version = api.version
    )

    private fun statusToDomain(status: String): SystemHealth.State = when (status.uppercase()) {
        "OK" -> SystemHealth.State.OK
        "DEGRADED" -> SystemHealth.State.DEGRADED
        else -> SystemHealth.State.ERROR
    }

    private fun dbToDomain(db: String): SystemHealth.Availability = when (db.uppercase()) {
        "CONNECTED" -> SystemHealth.Availability.AVAILABLE
        else -> SystemHealth.Availability.UNAVAILABLE
    }

    private fun mlToDomain(ml: String): SystemHealth.Availability = when (ml.uppercase()) {
        "AVAILABLE" -> SystemHealth.Availability.AVAILABLE
        else -> SystemHealth.Availability.UNAVAILABLE
    }
}
