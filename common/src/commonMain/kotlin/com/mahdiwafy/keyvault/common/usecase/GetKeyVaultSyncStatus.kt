package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DKeyVaultSyncStatus
import com.mahdiwafy.keyvault.common.model.P2pGroupId
import kotlinx.coroutines.flow.Flow

/**
 * Returns the status of the live sync session of the sync group, and what
 * this device knows about the other devices of the group.
 */
interface GetKeyVaultSyncStatus : (P2pGroupId) -> Flow<DKeyVaultSyncStatus>
