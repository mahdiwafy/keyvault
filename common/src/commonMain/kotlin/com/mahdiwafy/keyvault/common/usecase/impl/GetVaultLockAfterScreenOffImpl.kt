package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetVaultLockAfterScreenOff
import com.mahdiwafy.keyvault.common.usecase.GetVaultPersist
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

class GetVaultLockAfterScreenOffImpl(
    settingsReadRepository: SettingsReadRepository,
    getVaultPersist: GetVaultPersist,
) : GetVaultLockAfterScreenOff {
    private val sharedFlow = combine(
        getVaultPersist(),
        settingsReadRepository.getVaultScreenLock(),
    ) { persist, lockAfterScreenOff ->
        lockAfterScreenOff && !persist
    }
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
