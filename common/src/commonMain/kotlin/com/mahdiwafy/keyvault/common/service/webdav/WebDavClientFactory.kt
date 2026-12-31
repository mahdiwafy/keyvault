package com.mahdiwafy.keyvault.common.service.webdav

import com.mahdiwafy.keyvault.common.usecase.GetWebDavTransactions
import com.mahdiwafy.keyvault.util.webdav.KtorWebDavClient
import com.mahdiwafy.keyvault.util.webdav.WebDavClient
import com.mahdiwafy.keyvault.util.webdav.WebDavClientConfig
import com.mahdiwafy.keyvault.util.webdav.WebDavWriteStrategy
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.first

fun interface WebDavClientFactory {
    /**
     * [WebDavClientConfig.writeStrategy] is the caller's request; the user's
     * "WebDAV transactions" preference may downgrade it to
     * [WebDavWriteStrategy.DirectPut].
     */
    suspend fun create(
        config: WebDavClientConfig,
    ): WebDavClient
}

class KtorWebDavClientFactory(
    private val httpClient: HttpClient,
    private val getWebDavTransactions: GetWebDavTransactions,
) : WebDavClientFactory {
    override suspend fun create(
        config: WebDavClientConfig,
    ): WebDavClient {
        val writeStrategy = if (getWebDavTransactions().first()) {
            config.writeStrategy
        } else {
            WebDavWriteStrategy.DirectPut
        }
        return KtorWebDavClient(
            httpClient = httpClient,
            config = config.copy(writeStrategy = writeStrategy),
        )
    }
}
