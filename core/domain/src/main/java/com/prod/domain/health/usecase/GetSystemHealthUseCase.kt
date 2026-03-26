package com.prod.domain.health.usecase

import com.prod.domain.health.model.SystemHealth
import com.prod.domain.health.repository.HealthRepository

class GetSystemHealthUseCase(
    private val repository: HealthRepository
) {
    suspend operator fun invoke(): SystemHealth {
        return repository.getSystemHealth()
    }
}