package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.core.store.bitwarden.P2pNetwork
import kotlinx.coroutines.flow.Flow

/**
 * Returns how this device reaches the other devices of its sync group,
 * or `null` if there is no such group.
 */
interface GetKeyVaultNetworkSettings : (P2pGroupId) -> Flow<P2pNetwork?>
