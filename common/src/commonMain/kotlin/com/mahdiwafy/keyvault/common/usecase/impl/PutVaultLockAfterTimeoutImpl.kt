package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutVaultLockAfterTimeout
import kotlin.time.Duration

class PutVaultLockAfterTimeoutImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutVaultLockAfterTimeout {
    override fun invoke(duration: Duration?): IO<Unit> = settingsReadWriteRepository
        .setVaultTimeout(duration)
}
