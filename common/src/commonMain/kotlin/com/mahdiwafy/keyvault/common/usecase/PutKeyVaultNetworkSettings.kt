package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.core.store.bitwarden.P2pNetwork

/**
 * Changes how this device reaches the other devices of its sync group.
 * The live sync session restarts with the new settings.
 */
interface PutKeyVaultNetworkSettings : (P2pGroupId, P2pNetwork) -> IO<Unit>
