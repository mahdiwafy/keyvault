package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.NetworkProxyConfig
import com.mahdiwafy.keyvault.common.service.settings.VaultSettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutNetworkProxy

class PutNetworkProxyImpl(
    private val vaultSettingsReadWriteRepository: VaultSettingsReadWriteRepository,
) : PutNetworkProxy {
    override fun invoke(config: NetworkProxyConfig): IO<Unit> =
        vaultSettingsReadWriteRepository.setNetworkProxy(config)
}
