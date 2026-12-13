package omstu.pin252t.ryazanov.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

internal const val USER_AGENT = "minecraftModList/1.0 (omstu.pin252t.ryazanov)"

internal val networkJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    explicitNulls = false
    coerceInputValues = true
}

internal expect fun platformHttpEngine(): HttpClientEngine

internal fun createHttpClient(): HttpClient = HttpClient(platformHttpEngine()) {
    expectSuccess = true

    defaultRequest {
        headers.append(HttpHeaders.UserAgent, USER_AGENT)
    }

    install(ContentNegotiation) {
        json(networkJson)
    }

    install(HttpTimeout) {
        connectTimeoutMillis = 10_000
        requestTimeoutMillis = 20_000
        socketTimeoutMillis = 20_000
    }
}
