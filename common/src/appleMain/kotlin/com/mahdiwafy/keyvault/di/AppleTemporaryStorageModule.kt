package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.PlatformTemporaryArtifactRootRegistry
import com.mahdiwafy.keyvault.common.TemporaryArtifactRoot
import com.mahdiwafy.keyvault.common.service.download.store.DownloadFileStoreApple
import com.mahdiwafy.keyvault.crypto.PrivateTemporaryDirProvider
import com.mahdiwafy.keyvault.platform.AppleStorageDirectories
import com.mahdiwafy.keyvault.platform.AppleStorageDirectoriesImpl
import org.koin.dsl.module

/** Apple directories and cleanup roots shared by staging and artifact maintenance. */
internal class AppleTemporaryStorageModule {
    val module = module {
        single<AppleStorageDirectories> {
            AppleStorageDirectoriesImpl()
        }
        single<PrivateTemporaryDirProvider> {
            val directories = get<AppleStorageDirectories>()
            PrivateTemporaryDirProvider { directories.temporary }
        }
        single {
            val directories = get<AppleStorageDirectories>()
            PlatformTemporaryArtifactRootRegistry(
                listOf(
                    TemporaryArtifactRoot(
                        label = "apple-data",
                        provideDirectory = { directories.data.path },
                    ),
                    TemporaryArtifactRoot(
                        label = "apple-downloads",
                        provideDirectory = { DownloadFileStoreApple.getDir(directories).path },
                    ),
                ),
            )
        }
    }
}
