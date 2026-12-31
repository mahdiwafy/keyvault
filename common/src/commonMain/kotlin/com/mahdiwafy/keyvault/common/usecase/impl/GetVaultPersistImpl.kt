package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetVaultPersist
import kotlinx.coroutines.flow.Flow

class GetVaultPersistImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetVaultPersist {
    private val sharedFlow = settingsReadRepository
        .getVaultPersist()

    override fun invoke(): Flow<Boolean> = sharedFlow
}
