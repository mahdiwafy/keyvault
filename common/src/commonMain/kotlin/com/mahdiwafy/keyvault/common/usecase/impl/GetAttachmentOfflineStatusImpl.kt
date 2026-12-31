package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.attachment.offline.AttachmentOfflineEntity
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentService
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentStatus
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentOfflineStatus
import kotlinx.coroutines.flow.Flow

class GetAttachmentOfflineStatusImpl(
    private val offlineAttachmentService: OfflineAttachmentService,
) : GetAttachmentOfflineStatus {
    override fun invoke(
        tag: AttachmentOfflineEntity.Tag,
    ): Flow<OfflineAttachmentStatus> = offlineAttachmentService.status(tag)
}
