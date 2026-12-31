package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

/**
 * Removes biometric unlock data from both KeyVault's persisted state and the
 * platform's secure key storage.
 */
interface DisableBiometric : () -> IO<Unit>
