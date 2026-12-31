package com.mahdiwafy.keyvault.common.usecase

import arrow.core.Either
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DAuthRequest
import kotlinx.coroutines.flow.Flow

/**
 * Returns a pending login request of the account by its id, or
 * `null` once the server no longer lists it as pending.
 */
interface GetAuthRequestById : (AccountId, String) -> Flow<Either<Throwable, DAuthRequest?>>
