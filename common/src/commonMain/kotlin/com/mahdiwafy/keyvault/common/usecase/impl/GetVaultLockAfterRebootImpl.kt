package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetVaultLockAfterReboot
import com.mahdiwafy.keyvault.common.usecase.GetVaultPersist
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

class GetVaultLockAfterRebootImpl(
    settingsReadRepository: SettingsReadRepository,
    getVaultPersist: GetVaultPersist,
) : GetVaultLockAfterReboot {
    private val sharedFlow = combine(
        getVaultPersist(),
        settingsReadRepository.getVaultLockAfterReboot(),
    ) { persist, lockAfterReboot ->
        lockAfterReboot || !persist
    }
        .distinctUntilChanged()

    override fun invoke(): Flow<Boolean> = sharedFlow
}
