package com.mahdiwafy.keyvault.common.service.settings

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.NetworkProxyConfig

interface VaultSettingsReadWriteRepository : VaultSettingsReadRepository {
    fun setHibpApiToken(
        token: String?,
    ): IO<Unit>

    fun setNetworkProxy(
        config: NetworkProxyConfig,
    ): IO<Unit>
}
