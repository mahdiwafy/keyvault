package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.attachment.offline.AttachmentOfflineEntity
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentService
import com.mahdiwafy.keyvault.common.usecase.PinAttachmentOffline

class PinAttachmentOfflineImpl(
    private val offlineAttachmentService: OfflineAttachmentService,
) : PinAttachmentOffline {
    override fun invoke(
        tag: AttachmentOfflineEntity.Tag,
    ): IO<Unit> = offlineAttachmentService.pin(tag)
}
