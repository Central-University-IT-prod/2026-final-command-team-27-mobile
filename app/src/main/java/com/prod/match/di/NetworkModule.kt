package com.prod.match.di

import android.util.Log
import com.prod.data.debug.DebugLogger
import com.prod.data.debug.model.DebugLogLevel
import com.prod.match.BuildConfig
import com.prod.data.remote.PhotoUrlResolver
import com.prod.data.remote.TokenStorage
import com.prod.data.socket.ChatSocketService
import com.prod.data.remote.generated.apis.AuthApi
import com.prod.data.remote.generated.apis.CashbackApi
import com.prod.data.remote.generated.apis.ConversationsApi
import com.prod.data.remote.generated.apis.HealthApi
import com.prod.data.remote.generated.apis.InteractionsApi
import com.prod.data.remote.generated.apis.MatchesApi
import com.prod.data.remote.generated.apis.MeetupsApi
import com.prod.data.remote.generated.apis.ProfileApi
import com.prod.data.remote.generated.apis.RecommendationsApi
import com.prod.data.remote.generated.apis.SafetyApi
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

private const val BASE_URL = BuildConfig.BASE_URL
private const val MEDIA_BASE_URL = BuildConfig.MEDIA_BASE_URL
private const val WS_BASE_URL = BuildConfig.WS_BASE_URL
private const val HTTP_LOG_TAG = "KtorHttp"

private const val CONNECT_TIMEOUT_MS = 10_000L
private const val REQUEST_TIMEOUT_MS = 15_000L
private const val SOCKET_TIMEOUT_MS = 15_000L

private fun createHttpClientConfig(
    debugLogger: DebugLogger
): (HttpClientConfig<*>) -> Unit {
    return {
        it.install(HttpTimeout) {
            connectTimeoutMillis = CONNECT_TIMEOUT_MS
            requestTimeoutMillis = REQUEST_TIMEOUT_MS
            socketTimeoutMillis = SOCKET_TIMEOUT_MS
        }

        it.install(ContentNegotiation) {
            json(
                json = Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                }
            )
        }

        it.install(DebugHttpLogPlugin(debugLogger))
        it.HttpResponseValidator {
            handleResponseExceptionWithRequest { cause, request ->
                debugLogger.http(
                    title = "HTTP Exception",
                    message = cause.message ?: "Не удалось выполнить запрос",
                    source = HTTP_LOG_TAG,
                    level = DebugLogLevel.ERROR,
                    method = request.method.value,
                    endpoint = request.url.toString(),
                    details = request.url.toString()
                )
            }
        }

        if (BuildConfig.DEBUG) {
            it.install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        Log.d(HTTP_LOG_TAG, message)
                    }
                }
                level = LogLevel.ALL
                sanitizeHeader { header -> header == HttpHeaders.Authorization }
            }
        }
    }
}

val networkModule = module {
    singleOf(::TokenStorage)
    single { PhotoUrlResolver(MEDIA_BASE_URL) }

    single { AuthApi(baseUrl = BASE_URL, httpClientConfig = createHttpClientConfig(get())) }
    single { ProfileApi(baseUrl = BASE_URL, httpClientConfig = createHttpClientConfig(get())) }
    single { RecommendationsApi(baseUrl = BASE_URL, httpClientConfig = createHttpClientConfig(get())) }
    single { InteractionsApi(baseUrl = BASE_URL, httpClientConfig = createHttpClientConfig(get())) }
    single { MatchesApi(baseUrl = BASE_URL, httpClientConfig = createHttpClientConfig(get())) }
    single { CashbackApi(baseUrl = BASE_URL, httpClientConfig = createHttpClientConfig(get())) }
    single { ConversationsApi(baseUrl = BASE_URL, httpClientConfig = createHttpClientConfig(get())) }
    single { MeetupsApi(baseUrl = BASE_URL, httpClientConfig = createHttpClientConfig(get())) }
    single { SafetyApi(baseUrl = BASE_URL, httpClientConfig = createHttpClientConfig(get())) }
    single { HealthApi(baseUrl = BASE_URL, httpClientConfig = createHttpClientConfig(get())) }
    single { ChatSocketService(baseUrl = WS_BASE_URL, tokenStorage = get()) }
}

private fun DebugHttpLogPlugin(
    debugLogger: DebugLogger
) = createClientPlugin("DebugHttpLogPlugin") {
    onRequest { request, _ ->
        debugLogger.http(
            title = "HTTP Request",
            message = request.url.toString(),
            source = HTTP_LOG_TAG,
            level = DebugLogLevel.INFO,
            method = request.method.value,
            endpoint = request.url.toString()
        )
    }

    onResponse { response ->
        val statusCode = response.status.value
        val request = response.call.request
        debugLogger.http(
            title = "HTTP Response",
            message = "${response.status.value} ${response.status.description}",
            source = HTTP_LOG_TAG,
            level = if (statusCode in 200..299) {
                DebugLogLevel.SUCCESS
            } else {
                DebugLogLevel.WARNING
            },
            method = request.method.value,
            endpoint = request.url.toString(),
            statusCode = statusCode,
            details = request.url.toString()
        )
    }
}
