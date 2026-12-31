package com.mahdiwafy.keyvault.apple.settings

import com.mahdiwafy.keyvault.common.service.backup.AppleFolderBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.BackupLocalObjectStoreFactoryTag
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.BackupRepository
import com.mahdiwafy.keyvault.common.service.backup.BackupRepositoryZipImpl
import com.mahdiwafy.keyvault.common.service.backup.BackupRunService
import com.mahdiwafy.keyvault.common.service.backup.BackupSchedulerWorker
import com.mahdiwafy.keyvault.common.service.backup.SelectableBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.usecase.RunBackupNow
import com.mahdiwafy.keyvault.common.usecase.TestBackupLocation
import com.mahdiwafy.keyvault.di.withKoin
import com.mahdiwafy.keyvault.platform.withTestAppleStorage
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlinx.coroutines.test.runTest
import org.koin.core.qualifier.named

class AppleBackupModuleTest {
    @Test
    fun nativeAppResolvesBackupEntryPoints() = runTest {
        withTestAppleStorage { directories ->
            directories.withKoin { koin ->
                assertIs<AppleFolderBackupObjectStoreFactory>(
                    koin.get<BackupObjectStoreFactory>(named(BackupLocalObjectStoreFactoryTag)),
                )
                assertIs<SelectableBackupObjectStoreFactory>(koin.get<BackupObjectStoreFactory>())
                assertIs<BackupRepositoryZipImpl>(koin.get<BackupRepository>())
                assertNotNull(koin.get<BackupRunService>())
                assertNotNull(koin.get<RunBackupNow>())
                assertNotNull(koin.get<TestBackupLocation>())
                assertNotNull(koin.get<BackupSchedulerWorker>())
            }
        }
    }
}
