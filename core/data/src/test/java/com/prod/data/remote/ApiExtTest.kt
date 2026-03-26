package com.prod.data.remote

import com.prod.data.remote.generated.infrastructure.ApiClient
import com.prod.data.remote.generated.infrastructure.HttpResponse
import com.prod.data.testutil.successResponse
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test

class ApiExtTest {

    @Test
    fun `bodyOrThrow returns body when response is successful`() = runTest {
        val response = successResponse("payload")

        val result = response.bodyOrThrow()

        assertEquals("payload", result)
    }

    @Test
    fun `bodyOrThrow throws ApiException when response is unsuccessful`() = runTest {
        val response = mockk<HttpResponse<String>> {
            every { success } returns false
            every { status } returns 409
        }

        val error = try {
            response.bodyOrThrow()
            fail("Expected ApiException")
            return@runTest
        } catch (exception: ApiException) {
            exception
        }

        assertEquals(409, error.statusCode)
        assertEquals("API error: HTTP 409", error.message)
        assertNull(error.errorCode)
    }

    @Test
    fun `applyToken sets bearer token from storage`() {
        val apiClient = mockk<ApiClient>(relaxed = true)
        val tokenStorage = mockk<TokenStorage>()
        every { tokenStorage.requireToken() } returns "token-123"

        apiClient.applyToken(tokenStorage)

        verify(exactly = 1) { tokenStorage.requireToken() }
        verify(exactly = 1) { apiClient.setBearerToken("token-123") }
    }
}
