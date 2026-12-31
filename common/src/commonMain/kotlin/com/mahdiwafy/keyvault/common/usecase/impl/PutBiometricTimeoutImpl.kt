package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutBiometricTimeout
import kotlin.time.Duration

class PutBiometricTimeoutImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutBiometricTimeout {
    override fun invoke(duration: Duration?): IO<Unit> = settingsReadWriteRepository
        .setBiometricTimeout(duration)
}
