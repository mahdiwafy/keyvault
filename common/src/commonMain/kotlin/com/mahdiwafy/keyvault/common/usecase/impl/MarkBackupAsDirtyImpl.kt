package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.backup.BackupConfigRepository
import com.mahdiwafy.keyvault.common.service.backup.BackupStatus
import com.mahdiwafy.keyvault.common.usecase.MarkBackupAsDirty

class MarkBackupAsDirtyImpl(
    private val backupConfigRepository: BackupConfigRepository,
) : MarkBackupAsDirty {
    override fun invoke(): IO<BackupStatus> = backupConfigRepository
        .markDirty()
}
