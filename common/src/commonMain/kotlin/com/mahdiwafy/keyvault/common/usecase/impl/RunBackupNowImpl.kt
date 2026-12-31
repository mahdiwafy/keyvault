package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.backup.BackupRunService
import com.mahdiwafy.keyvault.common.service.backup.BackupStatus
import com.mahdiwafy.keyvault.common.usecase.RunBackupNow

class RunBackupNowImpl(
    private val backupRunService: BackupRunService,
) : RunBackupNow {
    override fun invoke(): IO<BackupStatus> = ioEffect {
        backupRunService.runManual()
    }
}
