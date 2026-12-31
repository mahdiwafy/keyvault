package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.backup.BackupStatus

interface MarkBackupAsDirty : () -> IO<BackupStatus>
