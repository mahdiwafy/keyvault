package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.PlatformTemporaryArtifactRootRegistry
import com.mahdiwafy.keyvault.common.TemporaryArtifactMaintenance
import com.mahdiwafy.keyvault.common.TemporaryArtifactMaintenanceImpl
import com.mahdiwafy.keyvault.common.TemporaryArtifactRoot
import com.mahdiwafy.keyvault.common.service.download.CacheDirProvider
import com.mahdiwafy.keyvault.common.service.staging.StagingSpoolFactory
import com.mahdiwafy.keyvault.common.service.staging.StagingSpoolObserver
import com.mahdiwafy.keyvault.crypto.PrivateTemporaryDirProvider
import com.mahdiwafy.keyvault.crypto.staging.DefaultStagingSpoolFactory
import com.mahdiwafy.keyvault.util.io.artifact.sweepTemporaryArtifacts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.koin.dsl.module

/** Staging and cleanup services backed by the platform's temporary storage. */
internal class ApplicationTemporaryStorageModule {
    val module = module {
        single<StagingSpoolObserver> {
            StagingSpoolObserver.NoOp
        }

        single<StagingSpoolFactory> {
            DefaultStagingSpoolFactory(
                observer = get(),
                directoryProvider = get(),
            )
        }

        single<TemporaryArtifactMaintenance> {
            val temporaryDirProvider = get<PrivateTemporaryDirProvider>()
            TemporaryArtifactMaintenanceImpl(
                roots = buildList {
                    add(
                        TemporaryArtifactRoot(
                            label = "private-temporary",
                            provideDirectory = {
                                withContext(Dispatchers.IO) {
                                    temporaryDirProvider.get()
                                }
                            },
                        ),
                    )
                    getOrNull<CacheDirProvider>()?.let { cacheDirProvider ->
                        add(
                            TemporaryArtifactRoot(
                                label = "cache",
                                provideDirectory = cacheDirProvider::get,
                            ),
                        )
                    }
                    addAll(get<PlatformTemporaryArtifactRootRegistry>().values)
                },
                sweeper = { directory, olderThan ->
                    withContext(Dispatchers.IO) {
                        sweepTemporaryArtifacts(
                            directory = directory,
                            olderThan = olderThan,
                        )
                    }
                },
                logRepository = get(),
            )
        }
    }
}
