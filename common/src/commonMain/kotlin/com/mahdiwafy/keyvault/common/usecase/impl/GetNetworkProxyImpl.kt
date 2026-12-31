package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.VaultSettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetNetworkProxy
import kotlinx.coroutines.flow.distinctUntilChanged

class GetNetworkProxyImpl(
    vaultSettingsReadRepository: VaultSettingsReadRepository,
) : GetNetworkProxy {
    private val sharedFlow = vaultSettingsReadRepository.getNetworkProxy()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
