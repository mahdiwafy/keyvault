package com.mahdiwafy.keyvault.common.service.download

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.DownloadAttachmentRequestData
import com.mahdiwafy.keyvault.common.model.RemoveAttachmentRequest
import com.mahdiwafy.keyvault.common.service.attachment.offline.offlineAttachmentUrl
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.text.Base32Service
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DownloadServiceImpl(
    private val downloadManager: DownloadManager,
    private val cryptoGenerator: CryptoGenerator,
    private val base32Service: Base32Service,
) : DownloadService {
    override fun download(
        request: DownloadAttachmentRequestData,
    ): IO<Unit> = ioEffect {
        val tag = DownloadInfoEntity.AttachmentDownloadTag(
            localCipherId = request.localCipherId,
            remoteCipherId = request.remoteCipherId,
            attachmentId = request.attachmentId,
        )

        val source = when (val source = request.source) {
            is DownloadAttachmentRequestData.DirectSource -> {
                // We want to encode the data in the url, so the file loader
                // that expects the URL to be unique per file doesn't break.
                val url = withContext(Dispatchers.Default) {
                    val hashData = cryptoGenerator.hashSha256(source.data)
                    val hash = base32Service.encodeToString(hashData).replace("=", "")
                    "keepass-attachment://$hash"
                }
                DownloadQueueRequest.Source.Direct(
                    url = url,
                    urlIsOneTime = true,
                    data = source.data,
                )
            }

            is DownloadAttachmentRequestData.UrlSource -> DownloadQueueRequest.Source.Url(
                url = source.url,
                urlIsOneTime = source.urlIsOneTime,
            )

            // KeePass is no longer supported; this branch should never be reached
            // since KeePass accounts are filtered out at the token level.
            is DownloadAttachmentRequestData.KeePassSource -> throw UnsupportedOperationException("KeePass attachments are no longer supported.")

            is DownloadAttachmentRequestData.OfflineCopySource -> DownloadQueueRequest.Source.Offline(
                url = offlineAttachmentUrl(
                    localCipherId = request.localCipherId,
                    attachmentId = request.attachmentId,
                ),
            )

            // The journal keeps the blob's id and the name, as for the others; never its key.
            is DownloadAttachmentRequestData.NativeSource -> DownloadQueueRequest.Source.Native(
                url = source.url,
                expectedSize = source.expectedSize,
            )
        }
        downloadManager.queue(
            DownloadQueueRequest(
                tag = tag,
                source = source,
                name = request.name,
                key = request.encryptionKey,
                scheduleBackground = true,
            ),
        )
    }

    override fun remove(
        request: RemoveAttachmentRequest,
    ): IO<Unit> = ioEffect {
        when (request) {
            is RemoveAttachmentRequest.ByDownloadId -> request.handle()
            is RemoveAttachmentRequest.ByLocalCipherAttachment -> request.handle()
        }
    }

    private suspend fun RemoveAttachmentRequest.ByDownloadId.handle() {
        downloadManager.removeByDownloadId(downloadId)
    }

    private suspend fun RemoveAttachmentRequest.ByLocalCipherAttachment.handle() {
        val ref = DownloadInfoEntity.AttachmentDownloadTag(
            localCipherId = localCipherId,
            remoteCipherId = remoteCipherId,
            attachmentId = attachmentId,
        )
        downloadManager.removeByTag(tag = ref)
    }
}
