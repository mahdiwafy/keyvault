package com.mahdiwafy.keyvault.common.service.attachment.offline

import com.mahdiwafy.keyvault.copy.DataDirectory
import com.mahdiwafy.keyvault.copy.atomicDataDirectory
import com.mahdiwafy.keyvault.util.io.atomic.AtomicPathComponent

class OfflineAttachmentDirProviderDesktop(
    private val dataDirectory: DataDirectory,
) : OfflineAttachmentDirProvider {
    override suspend fun root() = dataDirectory
        .atomicDataDirectory()
        .resolveDirectory(AtomicPathComponent.parse(OFFLINE_ATTACHMENTS_DIRECTORY_NAME))
}
