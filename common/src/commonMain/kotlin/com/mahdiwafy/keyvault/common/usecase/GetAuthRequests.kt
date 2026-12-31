package com.mahdiwafy.keyvault.common.usecase

import arrow.core.Either
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DAuthRequest
import kotlinx.coroutines.flow.Flow

/**
 * Returns the pending login requests of the account, newest first,
 * or why the last load failed. Keeps them fresh while collected.
 */
interface GetAuthRequests : (AccountId) -> Flow<Either<Throwable, List<DAuthRequest>>>
