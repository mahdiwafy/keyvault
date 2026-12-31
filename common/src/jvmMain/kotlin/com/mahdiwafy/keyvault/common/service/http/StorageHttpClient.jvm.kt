package com.mahdiwafy.keyvault.common.service.http

import io.ktor.client.HttpClient

internal actual fun createStorageHttpClient(
    appHttpClient: HttpClient,
): HttpClient = HttpClient(appHttpClient.engine) {
    followRedirects = false
}
