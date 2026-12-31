package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.combine
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.DownloadAttachmentRequest
import com.mahdiwafy.keyvault.common.service.download.DownloadService
import com.mahdiwafy.keyvault.common.usecase.DownloadAttachment
import com.mahdiwafy.keyvault.common.usecase.DownloadAttachmentMetadata

/**
 * @author Wafy
 */
class DownloadAttachmentImpl2(
    private val downloadAttachmentMetadata: DownloadAttachmentMetadata,
    private val downloadService: DownloadService,
) : DownloadAttachment {
    companion object {
        private const val THREAD_BUCKET_SIZE = 10
    }

    override fun invoke(
        requests: List<DownloadAttachmentRequest>,
    ): IO<Unit> = requests
        .map { request ->
            downloadAttachmentMetadata(request)
                .flatMap(downloadService::download)
        }
        .combine(bucket = THREAD_BUCKET_SIZE)
        .map { Unit }
}
