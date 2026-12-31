package com.mahdiwafy.keyvault.common.service.keepass.storage

import com.mahdiwafy.keyvault.common.exception.KeePassDatabaseModifiedExternallyException
import com.mahdiwafy.keyvault.common.exception.KeePassFileAlreadyExistsException
import com.mahdiwafy.keyvault.common.service.keepass.StagedDatabase
import com.mahdiwafy.keyvault.common.service.webdav.WebDavClientFactory
import com.mahdiwafy.keyvault.common.service.webdav.WebDavKeePassFileUrl
import com.mahdiwafy.keyvault.common.service.webdav.takeFileResourceOrNull
import com.mahdiwafy.keyvault.util.webdav.WebDavAuthorization
import com.mahdiwafy.keyvault.util.webdav.WebDavClient
import com.mahdiwafy.keyvault.util.webdav.WebDavClientConfig
import com.mahdiwafy.keyvault.util.webdav.WebDavException
import com.mahdiwafy.keyvault.util.webdav.WebDavResource
import com.mahdiwafy.keyvault.util.webdav.WebDavWriteMode
import com.mahdiwafy.keyvault.util.webdav.WebDavWritePrecondition
import com.mahdiwafy.keyvault.util.webdav.WebDavWriteStrategy
import com.mahdiwafy.keyvault.util.webdav.isRetryableRead
import kotlinx.io.Source

internal class KeePassDatabaseStorageWebDav(
    private val location: WebDavKeePassFileUrl,
    authorization: WebDavAuthorization?,
    private val webDavClientFactory: WebDavClientFactory,
) : KeePassDatabaseStorage {
    override val decodeReadAttempts: Int = 2

    override fun isRetryableReadFailure(e: Exception): Boolean =
        e is WebDavException && e.isRetryableRead

    private val clientConfig = WebDavClientConfig(
        baseUrl = location.baseUrl,
        authorization = authorization,
        noCache = true,
        writeStrategy = WebDavWriteStrategy.AllowLossy,
    )
    private var client: WebDavClient? = null

    override suspend fun exists(): Boolean = stat() != null

    override suspend fun stat(): KeePassDatabaseMetadata? = client()
        .stat(location.path)
        ?.takeFileResourceOrNull()
        ?.toKeePassDatabaseMetadata()

    override suspend fun read(): Source = client().read(location.path)

    override suspend fun publish(
        mode: KeePassDatabaseWriteMode,
        staged: StagedDatabase,
        expected: KeePassDatabaseMetadata?,
    ): KeePassDatabaseMetadata? {
        // Prefer verified temp upload followed by MOVE. Some KeePass WebDAV
        // servers do not implement MOVE, so this client may fall back to a
        // direct PUT; the staged database is replayable for that second upload.
        return try {
            client().write(
                path = location.path,
                mode = when (mode) {
                    KeePassDatabaseWriteMode.Create -> WebDavWriteMode.Create
                    KeePassDatabaseWriteMode.CreateOrReplace -> WebDavWriteMode.CreateOrReplace
                },
                contentLength = staged.size,
                precondition = expected
                    ?.etag
                    ?.takeUnless { it.isBlank() }
                    ?.let(::WebDavWritePrecondition),
                write = staged::replayTo,
            ).toKeePassDatabaseMetadata()
        } catch (e: WebDavException.PreconditionFailed) {
            throw KeePassDatabaseModifiedExternallyException(
                message = "KeePass database was modified externally while publishing.",
                cause = e,
            )
        } catch (e: WebDavException.AlreadyExists) {
            if (mode == KeePassDatabaseWriteMode.Create) {
                throw KeePassFileAlreadyExistsException(e)
            }
            throw e
        }
    }

    private suspend fun client(): WebDavClient {
        client?.let { return it }
        val created = webDavClientFactory.create(clientConfig)
        created.open()
        client = created
        return created
    }
}

private fun WebDavResource.toKeePassDatabaseMetadata(): KeePassDatabaseMetadata =
    KeePassDatabaseMetadata(
        etag = etag,
        lastModified = lastModified,
        size = size,
    )
