package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutVaultLockAfterReboot

class PutVaultLockAfterRebootImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutVaultLockAfterReboot {
    override fun invoke(enabled: Boolean): IO<Unit> = settingsReadWriteRepository
        .setVaultLockAfterReboot(enabled)
}
