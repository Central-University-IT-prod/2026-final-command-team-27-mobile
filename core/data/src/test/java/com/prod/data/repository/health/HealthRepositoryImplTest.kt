package com.prod.data.repository.health

import com.prod.data.remote.generated.apis.HealthApi
import com.prod.data.remote.generated.models.HealthResponseDto
import com.prod.data.testutil.RepositoryFixtures
import com.prod.data.testutil.successResponse
import com.prod.domain.health.model.SystemHealth
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class HealthRepositoryImplTest {

    private lateinit var healthApi: HealthApi
    private lateinit var repository: HealthRepositoryImpl

    @Before
    fun setUp() {
        healthApi = mockk(relaxed = true)
        repository = HealthRepositoryImpl(healthApi)
    }

    @Test
    fun `get system health returns mapped health`() = runTest {
        coEvery { healthApi.checkHealth() } returns successResponse(
            RepositoryFixtures.healthResponse(
                status = "DEGRADED",
                db = "CONNECTED",
                ml = "UNAVAILABLE",
                uptime = 123,
                version = "2.0.1"
            )
        )

        val result = repository.getSystemHealth()

        assertEquals(
            SystemHealth(
                overall = SystemHealth.State.DEGRADED,
                storage = SystemHealth.Availability.AVAILABLE,
                matching = SystemHealth.Availability.UNAVAILABLE,
                uptimeSeconds = 123,
                version = "2.0.1"
            ),
            result
        )
    }
}
