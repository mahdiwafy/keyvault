package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutBiometricRequireConfirmation

class PutBiometricRequireConfirmationImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutBiometricRequireConfirmation {
    override fun invoke(requireConfirmation: Boolean): IO<Unit> = settingsReadWriteRepository
        .setBiometricRequireConfirmation(requireConfirmation)
}
