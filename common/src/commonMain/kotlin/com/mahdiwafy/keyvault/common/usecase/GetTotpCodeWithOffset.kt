package com.mahdiwafy.keyvault.common.usecase

import arrow.core.Either
import com.mahdiwafy.keyvault.common.model.TotpCode
import com.mahdiwafy.keyvault.common.model.TotpToken
import kotlinx.coroutines.flow.Flow

interface GetTotpCodeWithOffset : (TotpToken, Int) -> Flow<Either<Throwable, TotpCode>>
