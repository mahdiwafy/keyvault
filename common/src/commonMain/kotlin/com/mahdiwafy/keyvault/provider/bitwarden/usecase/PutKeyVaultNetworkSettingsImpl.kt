package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.common.usecase.PutKeyVaultNetworkSettings
import com.mahdiwafy.keyvault.core.store.bitwarden.P2pNetwork
import com.mahdiwafy.keyvault.core.store.bitwarden.normalized
import com.mahdiwafy.keyvault.provider.keyvault.P2pMembershipStore
import kotlinx.coroutines.Dispatchers

/**
 * Saves the settings in the sync group membership. The session runs with the
 * membership, so changed settings start it over, see [com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionRegistry].
 */
class PutKeyVaultNetworkSettingsImpl(
    private val membershipStore: P2pMembershipStore,
) : PutKeyVaultNetworkSettings {
    override fun invoke(
        groupId: P2pGroupId,
        network: P2pNetwork,
    ): IO<Unit> = ioEffect(Dispatchers.Default) {
        val normalized = network.normalized()
        membershipStore.update(groupId) { membership ->
            membership.copy(network = normalized)
        }
        Unit
    }
}
