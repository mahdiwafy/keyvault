package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.backup.BackupConfig
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectStoreTestResult
import com.mahdiwafy.keyvault.common.usecase.TestBackupLocation

class TestBackupLocationImpl(
    private val backupObjectStoreFactory: BackupObjectStoreFactory,
) : TestBackupLocation {
    override fun invoke(
        config: BackupConfig,
    ): IO<BackupObjectStoreTestResult> = ioEffect {
        backupObjectStoreFactory.test(config.store)
    }
}
