package com.mahdiwafy.keyvault.common.service.http

import com.mahdiwafy.keyvault.common.service.icon.IconLocalRedirectGuard
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.provider.bitwarden.api.BitwardenPersona
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.configureBitwardenHttpRetry
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.CurlUserAgent
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.cache.HttpCache
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.KotlinxSerializationConverter
import kotlinx.serialization.json.Json

/**
 * Installs the plugins shared by the app's HTTP clients. The engine
 * stays platform-specific and is configured by the caller.
 */
fun HttpClientConfig<*>.configureKeyVaultHttpClient(
    json: Json,
    userAgent: KeyVaultHttpUserAgent,
) {
    when (userAgent) {
        KeyVaultHttpUserAgent.Bitwarden -> install(UserAgent) {
            agent = BitwardenPersona.of(CurrentPlatform)
                .userAgent
        }

        KeyVaultHttpUserAgent.Curl -> CurlUserAgent()
    }
    install(ContentNegotiation) {
        register(ContentType.Application.Json, KotlinxSerializationConverter(json))
    }
    install(WebSockets) {
        pingIntervalMillis = HTTP_PING_INTERVAL_MS
    }
    install(HttpCache) {
        // In memory.
    }
    install(HttpRequestRetry) {
        configureBitwardenHttpRetry()
    }
}

/**
 * Installs the plugins of the client that downloads icons from third-party
 * websites. It does not identify as a Bitwarden client, does not retry and
 * does not cache: the image loaders cache the results. A website can not
 * redirect it to a local address.
 */
fun HttpClientConfig<*>.configureKeyVaultIconHttpClient() {
    CurlUserAgent()
    install(IconLocalRedirectGuard)
    install(HttpTimeout) {
        connectTimeoutMillis = ICON_CONNECT_TIMEOUT_MS
        requestTimeoutMillis = ICON_REQUEST_TIMEOUT_MS
    }
}

private const val HTTP_PING_INTERVAL_MS = 20_000L

private const val ICON_CONNECT_TIMEOUT_MS = 10_000L
private const val ICON_REQUEST_TIMEOUT_MS = 15_000L
