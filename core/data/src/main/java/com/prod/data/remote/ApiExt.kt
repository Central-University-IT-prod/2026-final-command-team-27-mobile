package com.prod.data.remote

import com.prod.data.remote.generated.infrastructure.ApiClient
import com.prod.data.remote.generated.infrastructure.HttpResponse
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException

class ApiException(
    val statusCode: Int,
    val errorCode: String? = null,
    override val message: String = "API error: HTTP $statusCode"
) : RuntimeException(message)

sealed interface UserError {
    data object Network : UserError
    data object InvalidCredentials : UserError
    data object Conflict : UserError
    data object ServerError : UserError
    data object Unknown : UserError
}

fun Throwable.toUserError(): UserError = when {
    this is ApiException && statusCode == 401 -> UserError.InvalidCredentials
    this is ApiException && statusCode == 409 -> UserError.Conflict
    this is ApiException && statusCode in 500..599 -> UserError.ServerError
    this is UnknownHostException -> UserError.Network
    this is ConnectException -> UserError.Network
    this is SocketTimeoutException -> UserError.Network
    this.javaClass.name == "io.ktor.client.plugins.HttpRequestTimeoutException" -> UserError.Network
    cause != null && cause !== this -> cause!!.toUserError()
    else -> UserError.Unknown
}

internal suspend fun <T : Any> HttpResponse<T>.bodyOrThrow(): T {
    if (!success) throw ApiException(statusCode = status)
    return body()
}

internal fun ApiClient.applyToken(tokenStorage: TokenStorage) {
    setBearerToken(tokenStorage.requireToken())
}

inline fun <R> runSafeCatching(block: () -> R): Result<R> {
    return try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e)
    }
}
