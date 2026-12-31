package com.mahdiwafy.keyvault.common.service.download.store

import com.mahdiwafy.keyvault.platform.AppleStorageDirectories
import com.mahdiwafy.keyvault.util.io.atomic.AtomicPathComponent

class DownloadFileStoreApple(directories: AppleStorageDirectories) : NamedDownloadFileStore(
    directory = {
        getDir(directories)
    },
) {
    companion object {
        fun getDir(directories: AppleStorageDirectories) = directories.data
            .resolveDirectory(AtomicPathComponent.parse("downloads"))
    }
}
