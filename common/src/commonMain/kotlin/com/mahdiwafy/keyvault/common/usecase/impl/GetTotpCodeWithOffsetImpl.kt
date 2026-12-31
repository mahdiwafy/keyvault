package com.mahdiwafy.keyvault.common.usecase.impl

import arrow.core.Either
import com.mahdiwafy.keyvault.common.model.TotpCode
import com.mahdiwafy.keyvault.common.model.TotpToken
import com.mahdiwafy.keyvault.common.service.totp.TotpService
import com.mahdiwafy.keyvault.common.usecase.GetTotpCodeWithOffset
import kotlin.time.Clock
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetTotpCodeWithOffsetImpl(
    private val totpService: TotpService,
) : GetTotpCodeWithOffset {
    override fun invoke(
        token: TotpToken,
        offset: Int,
    ): Flow<Either<Throwable, TotpCode>> = flow {
        while (true) {
            val now = Clock.System.now()

            val zeroCode = totpService.generate(
                token = token,
                timestamp = now,
                offset = 0,
            )
            if (zeroCode is Either.Left) {
                emit(zeroCode)
                break
            }
            zeroCode as Either.Right<TotpCode>
            val code = if (offset != 0) {
                totpService.generate(
                    token = token,
                    timestamp = now,
                    offset = offset,
                )
            } else {
                zeroCode
            }
            emit(code)
            // We want to refresh the code based on the zero-code result, because
            // we do not know when the one with an offset will change.
            when (val counter = zeroCode.value.counter) {
                is TotpCode.TimeBasedCounter -> {
                    // Wait for the code to expire, and then
                    // regenerate it.
                    do {
                        val dt = counter.expiration - Clock.System.now()
                        delay(dt)
                    } while (dt.isPositive())
                }

                is TotpCode.IncrementBasedCounter -> {
                    break
                }
            }
        }
    }
}
