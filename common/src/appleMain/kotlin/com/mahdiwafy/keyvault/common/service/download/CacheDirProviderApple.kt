package com.mahdiwafy.keyvault.common.service.download

import com.mahdiwafy.keyvault.platform.AppleStorageDirectories
import com.mahdiwafy.keyvault.platform.LocalPath

class CacheDirProviderApple(
    private val directories: AppleStorageDirectories,
) : CacheDirProvider {
    override suspend fun get(): LocalPath = directories.cache

    override fun getBlocking(): LocalPath = directories.cache
}
