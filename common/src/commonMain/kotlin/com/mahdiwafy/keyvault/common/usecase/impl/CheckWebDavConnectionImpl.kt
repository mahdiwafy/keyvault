package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.WebDavLocation
import com.mahdiwafy.keyvault.common.service.deleteProbeQuietly
import com.mahdiwafy.keyvault.common.service.webdav.WebDavClientFactory
import com.mahdiwafy.keyvault.common.service.webdav.parseWebDavKeePassFileUrl
import com.mahdiwafy.keyvault.common.service.webdav.toWebDavAuthorization
import com.mahdiwafy.keyvault.common.usecase.CheckWebDavConnection
import com.mahdiwafy.keyvault.util.io.readByteArrayAndClose
import com.mahdiwafy.keyvault.util.webdav.WebDavClient
import com.mahdiwafy.keyvault.util.webdav.WebDavClientConfig
import com.mahdiwafy.keyvault.util.webdav.WebDavWriteMode
import kotlin.random.Random
import kotlin.time.Clock

class CheckWebDavConnectionImpl(
    private val clientFactory: WebDavClientFactory,
) : CheckWebDavConnection {
    override fun invoke(
        location: WebDavLocation,
    ): IO<Unit> = ioEffect {
        when (location) {
            is WebDavLocation.Collection -> testReadWrite(
                client = createClient(
                    baseUrl = location.url,
                    location = location,
                ),
            )

            is WebDavLocation.File -> {
                val fileUrl = parseWebDavKeePassFileUrl(location.url)
                testRead(
                    client = createClient(
                        baseUrl = fileUrl.baseUrl,
                        location = location,
                    ),
                    path = fileUrl.path,
                )
            }
        }
    }

    private suspend fun createClient(
        baseUrl: String,
        location: WebDavLocation,
    ): WebDavClient = clientFactory.create(
        WebDavClientConfig(
            baseUrl = baseUrl,
            authorization = location.toWebDavAuthorization(),
        ),
    )

    private suspend fun testReadWrite(
        client: WebDavClient,
    ) {
        val probePath = createWebDavConnectionProbePath()
        val payload = WEBDAV_CONNECTION_CHECK_PAYLOAD
        try {
            client.open()
            client.write(
                path = probePath,
                mode = WebDavWriteMode.Create,
                bytes = payload,
            )
            val read = client.read(probePath).readByteArrayAndClose()
            check(payload.contentEquals(read)) {
                "WebDAV probe read returned different bytes."
            }
        } finally {
            deleteProbeQuietly { client.delete(probePath) }
            client.close()
        }
    }

    private suspend fun testRead(
        client: WebDavClient,
        path: String,
    ) {
        try {
            client.open()
            val resource = client.stat(path)
                ?: throw IllegalStateException("The WebDAV resource does not exist.")
            check(!resource.isCollection) {
                "The WebDAV resource is not a file."
            }
        } finally {
            client.close()
        }
    }
}

private fun createWebDavConnectionProbePath(): String {
    val timestamp = Clock.System.now().toEpochMilliseconds()
    val nonce = Random.nextLong().toString().replace("-", "n")
    return "health-check/$timestamp-$nonce.probe"
}

private val WEBDAV_CONNECTION_CHECK_PAYLOAD =
    "keyvault-webdav-test\n".encodeToByteArray()
