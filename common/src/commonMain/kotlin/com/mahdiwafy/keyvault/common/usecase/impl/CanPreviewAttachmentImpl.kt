package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.AttachmentPreviewLimits
import com.mahdiwafy.keyvault.common.model.AttachmentPreviewPolicy
import com.mahdiwafy.keyvault.common.model.isAttachmentPreviewSupported
import com.mahdiwafy.keyvault.common.usecase.CanPreviewAttachment

class CanPreviewAttachmentImpl : CanPreviewAttachment {
    override fun invoke(
        fileName: String,
        encryptedSize: Long?,
    ): AttachmentPreviewPolicy {
        if (!isAttachmentPreviewSupported(fileName)) {
            return AttachmentPreviewPolicy.UnsupportedType
        }
        // The reasoning behind the maximum size is that we are
        // holding the entire file in memory after downloading it,
        // therefore we are very susceptible to the OOMs.
        val maxEncryptedSize = AttachmentPreviewLimits.MAX_ENCRYPTED_BYTES
        if (encryptedSize != null && encryptedSize > maxEncryptedSize) {
            return AttachmentPreviewPolicy.TooLarge(
                maxBytes = maxEncryptedSize,
                actualBytes = encryptedSize,
            )
        }

        return AttachmentPreviewPolicy.Previewable
    }
}
