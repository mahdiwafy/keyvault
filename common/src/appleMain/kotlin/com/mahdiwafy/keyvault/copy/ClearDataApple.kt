package com.mahdiwafy.keyvault.copy

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.keyvalue.impl.JsonKeyValueStore
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.ClearData
import com.mahdiwafy.keyvault.platform.LocalPath
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager

class ClearDataApple(
    private val directories: () -> List<LocalPath>,
    private val fingerprintRepository: FingerprintReadWriteRepository,
    private val getStore: (Files) -> JsonKeyValueStore,
) : ClearData {
    @OptIn(ExperimentalForeignApi::class)
    override fun invoke(): IO<Unit> = ioEffect {
        val fileManager = NSFileManager.defaultManager
        directories().forEach { directory ->
            if (fileManager.fileExistsAtPath(directory.value)) {
                check(fileManager.removeItemAtPath(path = directory.value, error = null)) {
                    "Could not erase app data."
                }
            }
        }
        // Reset the same stores held by live repositories. Removing their files
        // alone leaves cached preferences active and able to be written back.
        Files.entries.filter { it != Files.FINGERPRINT }.forEach { file ->
            getStore(file).clearAndCommit().bind()
        }
        // Apple apps keep running after erasure. Update the live authentication flow
        // after removing the vault files so the root returns to vault creation.
        fingerprintRepository.put(null).bind()
    }
}
