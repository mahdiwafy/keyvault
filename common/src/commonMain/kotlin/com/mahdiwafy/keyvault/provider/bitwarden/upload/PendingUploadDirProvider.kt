package com.mahdiwafy.keyvault.provider.bitwarden.upload

import com.mahdiwafy.keyvault.util.io.atomic.AtomicDirectoryDestination
import com.mahdiwafy.keyvault.util.io.atomic.AtomicFileDestination
import com.mahdiwafy.keyvault.util.io.atomic.AtomicPathComponent

interface PendingUploadDirProvider {
    val locations: PendingUploadLocationResolver
        get() = AbsolutePendingUploadLocations

    suspend fun get(
        scope: PendingUploadScope,
    ): PendingUploadDirectory
}

typealias PendingUploadDirectory = AtomicDirectoryDestination

fun PendingUploadDirectory.destination(
    fileName: AtomicPathComponent,
): AtomicFileDestination = resolve(fileName)
