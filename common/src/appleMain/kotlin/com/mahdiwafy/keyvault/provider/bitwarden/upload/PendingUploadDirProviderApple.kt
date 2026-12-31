package com.mahdiwafy.keyvault.provider.bitwarden.upload

import com.mahdiwafy.keyvault.platform.AppleStorageDirectories
import com.mahdiwafy.keyvault.util.io.atomic.AtomicPathComponent

class PendingUploadDirProviderApple(
    private val directories: AppleStorageDirectories,
) : PendingUploadDirProvider {
    override suspend fun get(
        scope: PendingUploadScope,
    ): PendingUploadDirectory = directories.data
        .resolveDirectory(AtomicPathComponent.parse("pending_uploads"))
        .resolveDirectory(AtomicPathComponent.parse(scope.namespace))
        .resolveDirectory(AtomicPathComponent.parse(scope.accountId))
}
