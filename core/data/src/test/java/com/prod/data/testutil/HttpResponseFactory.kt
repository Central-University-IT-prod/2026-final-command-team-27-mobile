package com.prod.data.testutil

import com.prod.data.remote.generated.infrastructure.HttpResponse
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk

internal fun <T : Any> successResponse(body: T): HttpResponse<T> =
    mockk {
        every { success } returns true
        every { status } returns 200
        coEvery { this@mockk.body() } returns body
    }
