package com.prod.data.repository.health

import com.prod.data.remote.generated.models.HealthResponseDto
import com.prod.data.testutil.RepositoryFixtures
import com.prod.domain.health.model.SystemHealth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HealthMapperTest {

    @Test
    fun `healthResponseToDomain maps all overall statuses`() {
        val cases = listOf(
            "OK" to SystemHealth.State.OK,
            "DEGRADED" to SystemHealth.State.DEGRADED,
            "ERROR" to SystemHealth.State.ERROR
        )

        cases.forEach { (apiStatus, expected) ->
            val result = HealthMapper.healthResponseToDomain(
                RepositoryFixtures.healthResponse(status = apiStatus)
            )

            assertEquals(expected, result.overall)
        }
    }

    @Test
    fun `healthResponseToDomain maps storage and matching availability`() {
        val result = HealthMapper.healthResponseToDomain(
            RepositoryFixtures.healthResponse(
                db = "DISCONNECTED",
                ml = "UNAVAILABLE"
            )
        )

        assertEquals(SystemHealth.Availability.UNAVAILABLE, result.storage)
        assertEquals(SystemHealth.Availability.UNAVAILABLE, result.matching)
    }

    @Test
    fun `healthResponseToDomain keeps matching null when ml state is absent`() {
        val result = HealthMapper.healthResponseToDomain(
            RepositoryFixtures.healthResponse(ml = null)
        )

        assertNull(result.matching)
    }
}
