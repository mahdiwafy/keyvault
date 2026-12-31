package com.mahdiwafy.keyvault.feature.attachmentpreview

import com.mahdiwafy.keyvault.common.model.AttachmentPreviewPolicy
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.usecase.CanPreviewAttachment
import com.mahdiwafy.keyvault.feature.navigation.Route

fun createAttachmentPreviewRouteOrNull(
    localCipherId: String,
    remoteCipherId: String?,
    attachment: DSecret.Attachment,
    canPreviewAttachment: CanPreviewAttachment,
    attachmentPreviewRouteFactory: AttachmentPreviewRouteFactory,
): Route? {
    val remoteAttachment = attachment as? DSecret.Attachment.Remote
        ?: return null
    if (canPreviewAttachment(remoteAttachment) != AttachmentPreviewPolicy.Previewable) {
        return null
    }

    return attachmentPreviewRouteFactory.create(
        args = AttachmentPreviewRoute.Args(
            localCipherId = localCipherId,
            remoteCipherId = remoteCipherId,
            attachmentId = remoteAttachment.id,
            fileName = remoteAttachment.fileName,
            encryptedSize = remoteAttachment.size,
        ),
    )
}
