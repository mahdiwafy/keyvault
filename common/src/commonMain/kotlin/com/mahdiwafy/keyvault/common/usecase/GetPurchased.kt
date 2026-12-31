package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.exception.PremiumException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.handleErrorTap
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.model.Premium
import com.mahdiwafy.keyvault.common.model.isActive
import com.mahdiwafy.keyvault.platform.recordException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface GetPurchased : () -> Flow<Premium>

fun <T> IO<T>.premium(
    getPurchased: GetPurchased,
    predicate: IO<Boolean> = io(true),
): IO<T> = premium(
    getPurchased = { getPurchased().map { it.isActive } },
    predicate = predicate,
)

fun <T> IO<T>.premium(
    getPurchased: () -> Flow<Boolean>,
    predicate: IO<Boolean> = io(true),
): IO<T> = ioEffect {
    val isPremium = getPurchased()
        .toIO()
        .handleErrorTap { e ->
            val newException = RuntimeException(
                "Failed to obtain the Purchase status.",
                e,
            )
            recordException(newException)
        }
        .bind()
    if (!isPremium) {
        val needsPremium = predicate
            .bind()
        if (needsPremium) {
            throw PremiumException()
        }
    }

    bind()
}

fun <T> IO<T>.unit() = map { Unit }
