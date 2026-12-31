package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.combine
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.RemoveAttachmentRequest
import com.mahdiwafy.keyvault.common.service.download.DownloadService
import com.mahdiwafy.keyvault.common.usecase.RemoveAttachment

/**
 * @author Wafy
 */
class RemoveAttachmentImpl(
    private val downloadService: DownloadService,
) : RemoveAttachment {
    companion object {
        private const val THREAD_BUCKET_SIZE = 10
    }

    override fun invoke(
        requests: List<RemoveAttachmentRequest>,
    ): IO<Unit> = requests
        .map { request ->
            downloadService.remove(request)
        }
        .combine(bucket = THREAD_BUCKET_SIZE)
        .map { Unit }
}
