package com.mahdiwafy.keyvault.common.service.download

import com.mahdiwafy.keyvault.common.service.session.BitwardenAttachmentSessionAccess
import arrow.core.left
import arrow.core.right
import com.mahdiwafy.keyvault.common.io.throwIfFatalOrCancellation
import com.mahdiwafy.keyvault.common.model.DownloadAttachmentRequestData
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.service.session.AttachmentSessionAccess
import com.mahdiwafy.keyvault.common.service.session.NativeAttachmentSessionAccess
import com.mahdiwafy.keyvault.common.service.session.OfflineAttachmentSessionAccess
import com.mahdiwafy.keyvault.common.service.staging.StagingSpoolFactory
import com.mahdiwafy.keyvault.common.service.text.Base32Service
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenCipherRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext

interface DownloadAttachmentSourceLoader {
    fun fileLoader(
        request: DownloadAttachmentRequestData,
        writer: DownloadWriter,
    ): Flow<DownloadProgress>
}

internal class DownloadAttachmentSessionUnavailableException : IllegalStateException(
    "The vault session is not available.",
)

class DownloadAttachmentSourceLoaderImpl internal constructor(
    private val downloadTask: DownloadTask,
    private val getVaultSession: GetVaultSession,
    private val sessionAccess: AttachmentSessionAccess,
    private val bitwardenSessionAccess: BitwardenAttachmentSessionAccess,
    private val offlineSessionAccess: OfflineAttachmentSessionAccess,
    private val nativeSessionAccess: NativeAttachmentSessionAccess,
) : DownloadAttachmentSourceLoader {
    override fun fileLoader(
        request: DownloadAttachmentRequestData,
        writer: DownloadWriter,
    ): Flow<DownloadProgress> = when (val source = request.source) {
        is DownloadAttachmentRequestData.DirectSource -> downloadTask.fileLoader(
            data = source.data,
            key = request.encryptionKey,
            writer = writer,
        )

        is DownloadAttachmentRequestData.UrlSource ->
            withSessionLoader(bitwardenSessionAccess::invoke) { loader ->
                loader.fileLoader(request, source, writer)
            }

        
        // The key of the copy lives in the vault, so
        // only an unlocked vault can read it.
        is DownloadAttachmentRequestData.OfflineCopySource ->
            withSessionLoader(offlineSessionAccess::invoke) { reader ->
                reader.fileLoader(request, writer)
            }

        is DownloadAttachmentRequestData.NativeSource ->
            withSessionLoader(nativeSessionAccess::invoke) { loader ->
                loader.fileLoader(request, source, writer)
            }

        is DownloadAttachmentRequestData.KeePassSource ->
            flowOf(DownloadProgress.Complete(UnsupportedOperationException("KeePass attachments are no longer supported.").left()))
    }

    /**
     * Loads with what the unlocked vault session provides, or completes with
     * [DownloadAttachmentSessionUnavailableException] if there is none.
     */
    private fun <T : Any> withSessionLoader(
        access: (MasterSession.Key) -> T?,
        load: (T) -> Flow<DownloadProgress>,
    ): Flow<DownloadProgress> = flow {
        val loader = (getVaultSession().first() as? MasterSession.Key)
            ?.let(access)
        if (loader != null) {
            emitAll(load(loader))
        } else {
            emit(DownloadProgress.Loading())
            emit(DownloadProgress.Complete(DownloadAttachmentSessionUnavailableException().left()))
        }
    }
}

