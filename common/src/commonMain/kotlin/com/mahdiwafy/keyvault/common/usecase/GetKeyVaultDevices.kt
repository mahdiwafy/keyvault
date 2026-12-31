package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.P2pGroupId
import com.mahdiwafy.keyvault.common.model.DKeyVaultDevice
import kotlinx.coroutines.flow.Flow

/**
 * Returns the devices in the sync group, removed ones
 * included; an empty list if there is no such group.
 */
interface GetKeyVaultDevices : (P2pGroupId) -> Flow<List<DKeyVaultDevice>>
