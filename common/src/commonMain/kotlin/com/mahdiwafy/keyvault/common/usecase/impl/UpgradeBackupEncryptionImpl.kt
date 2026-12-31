package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.backup.BackupRunService
import com.mahdiwafy.keyvault.common.service.backup.BackupStatus
import com.mahdiwafy.keyvault.common.usecase.UpgradeBackupEncryption

class UpgradeBackupEncryptionImpl(
    private val backupRunService: BackupRunService,
) : UpgradeBackupEncryption {
    override fun invoke(): IO<BackupStatus> = ioEffect {
        backupRunService.upgradeEncryption()
    }
}
