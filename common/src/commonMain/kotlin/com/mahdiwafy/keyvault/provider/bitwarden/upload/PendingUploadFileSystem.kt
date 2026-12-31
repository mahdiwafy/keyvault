package com.mahdiwafy.keyvault.provider.bitwarden.upload

import com.mahdiwafy.keyvault.util.io.LocalPath

/** Filesystem operations whose path, link, or failure semantics differ by platform. */
internal interface PendingUploadFileSystem {
    fun list(directory: LocalPath): List<LocalPath>

    fun isRegularFile(path: LocalPath): Boolean

    fun normalizePath(path: String): String

    fun deleteIfExists(path: LocalPath)
}
