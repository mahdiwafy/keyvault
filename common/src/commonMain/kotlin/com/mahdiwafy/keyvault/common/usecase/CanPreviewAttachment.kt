package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.AttachmentPreviewPolicy
import com.mahdiwafy.keyvault.common.model.DSecret

interface CanPreviewAttachment {
    operator fun invoke(
        fileName: String,
        encryptedSize: Long?,
    ): AttachmentPreviewPolicy

    operator fun invoke(
        attachment: DSecret.Attachment.Remote,
    ): AttachmentPreviewPolicy = invoke(
        fileName = attachment.fileName,
        encryptedSize = attachment.size,
    )
}
