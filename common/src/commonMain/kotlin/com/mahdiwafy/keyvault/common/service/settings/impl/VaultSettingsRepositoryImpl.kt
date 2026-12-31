package com.mahdiwafy.keyvault.common.service.settings.impl

import com.mahdiwafy.keyvault.common.model.NetworkProxyConfig
import com.mahdiwafy.keyvault.common.service.keyvalue.VaultSettingsKeyValueStore
import com.mahdiwafy.keyvault.common.service.keyvalue.getSerializable
import com.mahdiwafy.keyvault.common.service.settings.VaultSettingsReadWriteRepository
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class VaultSettingsRepositoryImpl(
    private val store: VaultSettingsKeyValueStore,
    private val json: Json,
) : VaultSettingsReadWriteRepository {
    companion object {
        private const val KEY_HIBP_API_TOKEN = "hibp.api_token"
        private const val KEY_NETWORK_PROXY = "network.proxy"
    }

    private val hibpApiTokenPref =
        store.getString(KEY_HIBP_API_TOKEN, "")

    private val networkProxyPref =
        store.getSerializable(
            json = json,
            key = KEY_NETWORK_PROXY,
            defaultValue = NetworkProxyConfig(),
        )

    override fun setHibpApiToken(
        token: String?,
    ) = hibpApiTokenPref
        .setAndCommit(token?.trim().orEmpty())

    override fun getHibpApiToken() = hibpApiTokenPref
        .map { token ->
            token.takeUnless { it.isEmpty() }
        }

    override fun setNetworkProxy(
        config: NetworkProxyConfig,
    ) = networkProxyPref
        .setAndCommit(config)

    override fun getNetworkProxy() = networkProxyPref
}
