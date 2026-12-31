package com.mahdiwafy.keyvault.common.service.totp

import arrow.core.Either
import com.mahdiwafy.keyvault.common.model.TotpCode
import com.mahdiwafy.keyvault.common.model.TotpToken
import kotlin.time.Instant

interface TotpService {
    fun generate(
        token: TotpToken,
        timestamp: Instant,
        offset: Int = 0,
    ): Either<Throwable, TotpCode>
}
