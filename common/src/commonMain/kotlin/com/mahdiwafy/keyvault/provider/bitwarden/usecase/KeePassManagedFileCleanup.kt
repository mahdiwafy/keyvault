package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.core.store.bitwarden.FileLocation
import com.mahdiwafy.keyvault.core.store.bitwarden.KeePassToken
import com.mahdiwafy.keyvault.core.store.bitwarden.ServiceToken
import com.mahdiwafy.keyvault.platform.recordException

internal fun cleanupManagedKeePassFiles(
    fileService: FileService,
    tokens: Iterable<ServiceToken>,
) {
    tokens.asSequence()
        .filterIsInstance<KeePassToken>()
        .mapNotNull { token -> token.database.location as? FileLocation.Local }
        .filter { it.managedByApp }
        .forEach { location ->
            deleteManagedKeePassFile(
                fileService = fileService,
                databaseUri = location.uri,
            )
        }
}

private fun deleteManagedKeePassFile(
    fileService: FileService,
    databaseUri: String,
) {
    runCatching {
        fileService.delete(databaseUri)
        databaseUri.parentUriOrNull()
            ?.let(fileService::delete)
    }.onFailure(::recordException)
}

internal fun String.parentUriOrNull(): String? {
    val index = lastIndexOf('/')
    if (index <= "file://".length) {
        return null
    }

    return substring(0, index)
}
