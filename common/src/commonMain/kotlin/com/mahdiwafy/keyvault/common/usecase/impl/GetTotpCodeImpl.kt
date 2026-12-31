package com.mahdiwafy.keyvault.common.usecase.impl

import arrow.core.Either
import com.mahdiwafy.keyvault.common.model.TotpCode
import com.mahdiwafy.keyvault.common.model.TotpToken
import com.mahdiwafy.keyvault.common.usecase.GetTotpCode
import com.mahdiwafy.keyvault.common.usecase.GetTotpCodeWithOffset
import kotlinx.coroutines.flow.Flow

class GetTotpCodeImpl(
    private val getTotpCodeWithOffset: GetTotpCodeWithOffset,
) : GetTotpCode {
    override fun invoke(
        token: TotpToken,
    ): Flow<Either<Throwable, TotpCode>> = getTotpCodeWithOffset(token, 0)
}
