package com.mahdiwafy.keyvault.common.service.vault

import com.mahdiwafy.keyvault.common.model.Fingerprint
import kotlinx.coroutines.flow.Flow

/**
 * @author Wafy
 */
interface FingerprintReadRepository {
    /**
     * Returns a flow of tokens to help to identify the password and
     * generate a master key.
     */
    fun get(): Flow<Fingerprint?>
}
