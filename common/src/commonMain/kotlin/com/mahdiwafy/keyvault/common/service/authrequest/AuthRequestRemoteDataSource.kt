package com.mahdiwafy.keyvault.common.service.authrequest

import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DAuthRequest

/** Loads the access requests from the server of an account. */
fun interface AuthRequestRemoteDataSource {
    /**
     * Returns the access requests of the account. The list may also
     * hold the requests that no longer wait for an answer.
     */
    suspend fun list(
        accountId: AccountId,
    ): List<DAuthRequest>
}
