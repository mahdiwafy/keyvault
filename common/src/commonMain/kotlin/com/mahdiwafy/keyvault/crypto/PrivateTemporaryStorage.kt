package com.mahdiwafy.keyvault.crypto

import com.mahdiwafy.keyvault.platform.LocalPath
import com.mahdiwafy.keyvault.util.io.InternalKeyVaultIoApi

internal typealias PrivateTemporaryStorage =
    com.mahdiwafy.keyvault.util.io.scratch.PrivateTemporaryStorage

/**
 * Returns the directory that hosts private scratch storage on this platform;
 * the orphan sweeper reclaims stale artifacts from it at startup.
 */
internal expect fun privateTemporaryStorageDirectory(): LocalPath

@OptIn(InternalKeyVaultIoApi::class)
internal fun createPrivateTemporaryStorage(
    directory: LocalPath = privateTemporaryStorageDirectory(),
): PrivateTemporaryStorage =
    com.mahdiwafy.keyvault.util.io.scratch.createPrivateTemporaryStorage(
        directory = directory,
    )
