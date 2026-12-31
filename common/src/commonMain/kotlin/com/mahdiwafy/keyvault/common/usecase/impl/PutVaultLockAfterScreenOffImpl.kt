package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutVaultLockAfterScreenOff

class PutVaultLockAfterScreenOffImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutVaultLockAfterScreenOff {
    override fun invoke(screenLock: Boolean): IO<Unit> = settingsReadWriteRepository
        .setVaultScreenLock(screenLock)
}
