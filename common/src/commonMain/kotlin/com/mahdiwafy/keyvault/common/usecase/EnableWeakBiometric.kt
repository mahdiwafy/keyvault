package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.WithBiometric

/**
 * Enrolls Class 2 (weak) biometric unlock, e.g. face unlock. Opt-in
 * only; the settings UI gates this behind elevated access.
 */
interface EnableWeakBiometric : () -> IO<WithBiometric>

interface DisableWeakBiometric : () -> IO<Unit>
