package com.mahdiwafy.keyvault.provider.bitwarden.upload

import com.mahdiwafy.keyvault.copy.DataDirectory
import com.mahdiwafy.keyvault.copy.atomicDataDirectory
import com.mahdiwafy.keyvault.util.io.atomic.AtomicPathComponent

class PendingUploadDirProviderDesktop(
    private val dataDirectory: DataDirectory,
) : PendingUploadDirProvider {

    private val portable = dataDirectory.portableRoot?.let { PortablePendingUploadLocations(dataDirectory) }

    override val locations: PendingUploadLocationResolver = portable ?: AbsolutePendingUploadLocations

    override suspend fun get(
        scope: PendingUploadScope,
    ) = dataDirectory
        .atomicDataDirectory()
        .resolveDirectory(AtomicPathComponent.parse(scope.namespace))
        .resolveDirectory(AtomicPathComponent.parse(scope.accountId))
        .also { portable?.checkDirectory(scope) }
}
