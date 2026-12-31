package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId

/**
 * Loads the pending login requests of the account from its
 * server again.
 */
interface RefreshAuthRequests : (AccountId) -> IO<Unit>
