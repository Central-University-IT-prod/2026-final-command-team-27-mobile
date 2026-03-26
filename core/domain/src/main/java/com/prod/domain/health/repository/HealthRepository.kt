package com.prod.domain.health.repository

import com.prod.domain.health.model.SystemHealth

interface HealthRepository {
    suspend fun getSystemHealth(): SystemHealth
}
