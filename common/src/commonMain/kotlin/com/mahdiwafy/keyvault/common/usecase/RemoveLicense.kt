package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

/**
 * License redeeming: removes the stored key and cached entitlement.
 */
interface RemoveLicense : () -> IO<Unit>
