package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DKeyVaultDevice
import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.usecase.GetKeyVaultDevices
import com.mahdiwafy.keyvault.feature.p2psync.crypto.P2pCrypto
import com.mahdiwafy.keyvault.provider.keyvault.observeP2pGroup
import kotlinx.coroutines.flow.Flow

class GetKeyVaultDevicesImpl(
    private val db: VaultDatabaseManager,
    private val crypto: P2pCrypto,
) : GetKeyVaultDevices {
    override fun invoke(
        groupId: P2pGroupId,
    ): Flow<List<DKeyVaultDevice>> = db.observeP2pGroup(groupId) { database ->
        database.keyvaultDevices(groupId, crypto)
    }
}
