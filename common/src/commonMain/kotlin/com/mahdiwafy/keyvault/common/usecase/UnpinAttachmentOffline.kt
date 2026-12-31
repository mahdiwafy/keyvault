package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.attachment.offline.AttachmentOfflineEntity

/**
 * Deletes the offline copy of the attachment from this device.
 */
interface UnpinAttachmentOffline : (AttachmentOfflineEntity.Tag) -> IO<Unit>
