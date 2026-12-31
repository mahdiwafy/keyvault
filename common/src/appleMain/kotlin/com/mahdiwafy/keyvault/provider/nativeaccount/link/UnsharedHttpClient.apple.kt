package com.mahdiwafy.keyvault.provider.nativeaccount.link

import com.mahdiwafy.keyvault.common.service.http.KeyVaultHttpUserAgent
import com.mahdiwafy.keyvault.common.service.http.configureKeyVaultHttpClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import kotlinx.serialization.json.Json

/**
 * A client on a URL session of its own, so on connections of its own, with neither the
 * shared cookie store nor the shared cache.
 */
internal actual fun unsharedHttpClient(json: Json): HttpClient = HttpClient(Darwin) {
    engine {
        configureSession {
            setHTTPCookieStorage(null)
            setHTTPShouldSetCookies(false)
            setURLCache(null)
        }
    }
    configureKeyVaultHttpClient(
        json = json,
        userAgent = KeyVaultHttpUserAgent.Curl,
    )
}
