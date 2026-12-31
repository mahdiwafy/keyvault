package com.mahdiwafy.keyvault.common.service.download

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DownloadAttachmentRequestData
import com.mahdiwafy.keyvault.common.model.RemoveAttachmentRequest

interface DownloadService {
    fun download(
        request: DownloadAttachmentRequestData,
    ): IO<Unit>

    fun remove(
        request: RemoveAttachmentRequest,
    ): IO<Unit>
}
