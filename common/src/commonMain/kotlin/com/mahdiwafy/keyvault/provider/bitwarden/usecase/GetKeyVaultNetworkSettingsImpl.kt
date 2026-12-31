package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.common.usecase.GetKeyVaultNetworkSettings
import com.mahdiwafy.keyvault.core.store.bitwarden.P2pNetwork
import com.mahdiwafy.keyvault.provider.keyvault.P2pMembershipStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class GetKeyVaultNetworkSettingsImpl(
    private val membershipStore: P2pMembershipStore,
) : GetKeyVaultNetworkSettings {
    override fun invoke(
        groupId: P2pGroupId,
    ): Flow<P2pNetwork?> = membershipStore
        .observe(groupId)
        .map { membership -> membership?.network }
        .distinctUntilChanged()
}
