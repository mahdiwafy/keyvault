package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.attachment.offline.AttachmentOfflineEntity

/**
 * Keeps a copy of the synced attachment on this device, so it
 * opens without network.
 */
interface PinAttachmentOffline : (AttachmentOfflineEntity.Tag) -> IO<Unit>
