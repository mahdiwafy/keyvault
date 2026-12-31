package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.attachment.offline.AttachmentOfflineEntity
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentService
import com.mahdiwafy.keyvault.common.usecase.UnpinAttachmentOffline

class UnpinAttachmentOfflineImpl(
    private val offlineAttachmentService: OfflineAttachmentService,
) : UnpinAttachmentOffline {
    override fun invoke(
        tag: AttachmentOfflineEntity.Tag,
    ): IO<Unit> = offlineAttachmentService.unpin(tag)
}
