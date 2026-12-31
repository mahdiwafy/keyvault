package com.mahdiwafy.keyvault.common.service.settings

import com.mahdiwafy.keyvault.common.model.NetworkProxyConfig
import kotlinx.coroutines.flow.Flow

interface VaultSettingsReadRepository {
    fun getHibpApiToken(): Flow<String?>

    fun getNetworkProxy(): Flow<NetworkProxyConfig>
}
