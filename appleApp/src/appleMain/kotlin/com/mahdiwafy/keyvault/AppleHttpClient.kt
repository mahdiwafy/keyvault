package com.mahdiwafy.keyvault

import com.mahdiwafy.keyvault.common.service.http.KeyVaultHttpUserAgent
import com.mahdiwafy.keyvault.common.service.http.configureKeyVaultHttpClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import kotlinx.serialization.json.Json

internal fun appleHttpClient(
    json: Json,
    userAgent: KeyVaultHttpUserAgent,
) = HttpClient(Darwin) {
    configureKeyVaultHttpClient(
        json = json,
        userAgent = userAgent,
    )
}
