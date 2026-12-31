package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.service.attachment.offline.AttachmentOfflineEntity
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentStatus
import kotlinx.coroutines.flow.Flow

interface GetAttachmentOfflineStatus : (AttachmentOfflineEntity.Tag) -> Flow<OfflineAttachmentStatus>
