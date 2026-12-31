package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.FingerprintPassword
import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterPassword

/**
 * Wraps the given master key with the key that the password derives
 * with the given key derivation, under a new salt.
 */
interface RewrapMasterKeyUseCase : (
    MasterKey,
    MasterPassword,
    MasterKdf.Argon2id,
) -> IO<FingerprintPassword.Wrapped>
