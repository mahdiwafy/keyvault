package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.FingerprintPassword
import com.mahdiwafy.keyvault.core.session.usecase.AuthMasterKeyUseCase

/**
 * Returns the master key that the password opens in the given
 * token, or fails with a password mismatch.
 */
interface AuthConfirmMasterKeyUseCase : (FingerprintPassword) -> AuthMasterKeyUseCase
