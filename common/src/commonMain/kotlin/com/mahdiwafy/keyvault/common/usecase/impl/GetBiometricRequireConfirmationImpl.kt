package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetBiometricRequireConfirmation
import kotlinx.coroutines.flow.Flow

class GetBiometricRequireConfirmationImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetBiometricRequireConfirmation {
    private val sharedFlow = settingsReadRepository.getBiometricRequireConfirmation()

    override fun invoke(): Flow<Boolean> = sharedFlow
}
