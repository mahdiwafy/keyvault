package com.mahdiwafy.keyvault.platform

import com.mahdiwafy.keyvault.crypto.privateTemporaryStorageDirectory
import com.mahdiwafy.keyvault.util.io.atomic.AtomicDirectoryDestination

/** App-owned locations evaluated on access, without probing storage during provider construction. */
interface AppleStorageDirectories {
    val data: AtomicDirectoryDestination
    val cache: LocalPath
    val temporary: LocalPath
}

/**
 * Production locations: data in the preflighted App Group, cache and
 * temporary files in their platform directories.
 */
class AppleStorageDirectoriesImpl : AppleStorageDirectories {
    override val data: AtomicDirectoryDestination
        get() = appleKeyVaultAtomicDataDirectory()

    override val cache: LocalPath
        get() = appleKeyVaultCacheDirectory()

    override val temporary: LocalPath
        get() = privateTemporaryStorageDirectory()
}

/** iOS keeps the cache in the system Caches directory, macOS keeps it in the App Group. */
internal expect fun appleKeyVaultCacheDirectory(): LocalPath
