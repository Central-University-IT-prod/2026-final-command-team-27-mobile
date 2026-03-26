package com.prod.data.repository.health

import com.prod.data.remote.bodyOrThrow
import com.prod.data.remote.generated.apis.HealthApi
import com.prod.domain.health.model.SystemHealth
import com.prod.domain.health.repository.HealthRepository

class HealthRepositoryImpl(
    private val healthApi: HealthApi
) : HealthRepository {

    override suspend fun getSystemHealth(): SystemHealth {
        val response = healthApi.checkHealth().bodyOrThrow()
        return HealthMapper.healthResponseToDomain(response)
    }
}
