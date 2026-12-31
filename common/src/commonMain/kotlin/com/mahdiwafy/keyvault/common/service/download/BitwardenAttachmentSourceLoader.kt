package com.mahdiwafy.keyvault.common.service.download

import arrow.core.left
import com.mahdiwafy.keyvault.common.io.throwIfFatalOrCancellation
import com.mahdiwafy.keyvault.common.model.DownloadAttachmentRequestData
import com.mahdiwafy.keyvault.common.service.crypto.FileEncryptionCodec
import com.mahdiwafy.keyvault.common.service.staging.StagingSpoolFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

internal class BitwardenAttachmentSourceLoader(
    private val httpClientProvider: BitwardenAttachmentHttpClientProvider,
    private val fileEncryptionCodec: FileEncryptionCodec,
    private val stagingSpoolFactory: StagingSpoolFactory,
) {
    fun fileLoader(
        request: DownloadAttachmentRequestData,
        source: DownloadAttachmentRequestData.UrlSource,
        writer: DownloadWriter,
    ): Flow<DownloadProgress> = flow {
        val task = DownloadTaskImpl(
            client = httpClientProvider(request.localCipherId, source.url),
            fileEncryptionCodec = fileEncryptionCodec,
            stagingSpoolFactory = stagingSpoolFactory,
        )
        emitAll(task.fileLoader(source.url, request.encryptionKey, writer))
    }.catch { error ->
        error.throwIfFatalOrCancellation()
        emit(DownloadProgress.Complete(error.left()))
    }
}
