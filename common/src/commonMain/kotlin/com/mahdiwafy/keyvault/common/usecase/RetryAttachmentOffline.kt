package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.attachment.offline.AttachmentOfflineEntity

/**
 * Tries to make the offline copy of the attachment again after a failure.
 */
interface RetryAttachmentOffline : (AttachmentOfflineEntity.Tag) -> IO<Unit>
