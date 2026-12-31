package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.P2pGroupId

/**
 * Renames this device in the sync group. The device signs its roster
 * record with the new name, and the other devices show it once they sync.
 */
interface PutKeyVaultDeviceLabel : (P2pGroupId, String) -> IO<Unit>
