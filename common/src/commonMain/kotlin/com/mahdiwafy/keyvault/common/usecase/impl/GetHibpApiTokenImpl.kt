package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.VaultSettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetHibpApiToken

class GetHibpApiTokenImpl(
    vaultSettingsReadRepository: VaultSettingsReadRepository,
) : GetHibpApiToken {
    private val sharedFlow = vaultSettingsReadRepository.getHibpApiToken()

    override fun invoke() = sharedFlow
}
