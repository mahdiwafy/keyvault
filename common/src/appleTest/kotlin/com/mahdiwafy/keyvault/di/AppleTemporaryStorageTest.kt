package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.TemporaryArtifactMaintenance
import com.mahdiwafy.keyvault.common.service.download.CacheDirProvider
import com.mahdiwafy.keyvault.common.service.download.CacheDirProviderApple
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.staging.SpoolLimits
import com.mahdiwafy.keyvault.common.service.staging.StagingPurpose
import com.mahdiwafy.keyvault.common.service.staging.StagingSpoolFactory
import com.mahdiwafy.keyvault.platform.AppleStorageDirectories
import com.mahdiwafy.keyvault.platform.LocalPath
import com.mahdiwafy.keyvault.platform.withTestAppleStorage
import com.mahdiwafy.keyvault.keyvault.test.RecordingLogRepository
import com.mahdiwafy.keyvault.util.io.atomic.AtomicDirectoryDestination
import com.mahdiwafy.keyvault.util.io.toKotlinxIoPath
import kotlinx.coroutines.test.runTest
import kotlinx.io.buffered
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readByteArray
import kotlinx.io.writeString
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppleTemporaryStorageTest {
    @Test
    fun stagingSpillUsesTheInjectedDirectoryAndRejectsAnObstructedRoot() = runTest {
        withTestAppleStorage { directories ->
            val application = koinApplication {
                allowOverride(true)
                modules(
                    ApplicationTemporaryStorageModule().module,
                    AppleTemporaryStorageModule().module,
                    module {
                        single<AppleStorageDirectories> { directories }
                        single<LogRepository> { RecordingLogRepository() }
                    },
                )
            }
            try {
                val factory = application.koin.get<StagingSpoolFactory>()
                val bytes = "confidential spill".encodeToByteArray()
                factory.create(StagingPurpose.PendingUploadPlaintext, SpoolLimits(0, 1024)) {
                    IllegalArgumentException("limit")
                }.use { writer ->
                    writer.sink().write(bytes)
                    writer.seal().use { snapshot ->
                        snapshot.openSource().use { assertContentEquals(bytes, it.readByteArray()) }
                    }
                }
                SystemFileSystem.delete(directories.temporary.toKotlinxIoPath())
                // Missing directories may be recreated. A file at the configured
                // location must fail rather than spilling into another directory.
                SystemFileSystem.sink(directories.temporary.toKotlinxIoPath()).buffered().use {
                    it.writeString("not a directory")
                }
                assertFails {
                    factory.create(StagingPurpose.PendingUploadPlaintext, SpoolLimits(0, 1024)) {
                        IllegalArgumentException("limit")
                    }.use { writer ->
                        writer.sink().write(bytes)
                        writer.seal().close()
                    }
                }
            } finally {
                application.close()
            }
        }
    }

    @Test
    fun maintenanceResolvesOnlyTheInjectedDataCacheAndTemporaryRoots() = runTest {
        withTestAppleStorage { fixture ->
            val reads = mutableSetOf<String>()
            val directories = object : AppleStorageDirectories {
                override val data: AtomicDirectoryDestination
                    get() = fixture.data.also { reads += "data" }
                override val cache: LocalPath
                    get() = fixture.cache.also { reads += "cache" }
                override val temporary: LocalPath
                    get() = fixture.temporary.also { reads += "temporary" }
            }
            val logs = RecordingLogRepository()
            val application = koinApplication {
                allowOverride(true)
                modules(
                    ApplicationTemporaryStorageModule().module,
                    AppleTemporaryStorageModule().module,
                    module {
                        single<AppleStorageDirectories> { directories }
                        single<CacheDirProvider> { CacheDirProviderApple(get()) }
                        single<LogRepository> { logs }
                    },
                )
            }
            try {
                application.koin.get<TemporaryArtifactMaintenance>()()
                assertTrue(reads.containsAll(setOf("data", "cache", "temporary")))
                assertFalse(logs.messages.any { "root_resolution_failed" in it })
            } finally {
                application.close()
            }
        }
    }
}
