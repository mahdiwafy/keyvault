package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.backup.BackupConfig
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectStoreTestResult

interface TestBackupLocation : (BackupConfig) -> IO<BackupObjectStoreTestResult>
