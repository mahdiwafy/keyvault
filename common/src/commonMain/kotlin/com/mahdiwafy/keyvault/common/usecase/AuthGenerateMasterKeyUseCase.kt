package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.core.session.usecase.AuthMasterKeyUseCase

/**
 * Generates a new random master key, wrapped with the key that
 * the password derives with the given key derivation.
 */
interface AuthGenerateMasterKeyUseCase : (MasterKdf.Argon2id) -> AuthMasterKeyUseCase
