package com.mahdiwafy.keyvault.android.companion

import com.mahdiwafy.keyvault.common.exception.Readable
import com.mahdiwafy.keyvault.common.io.runCatchingNonFatal
import com.mahdiwafy.keyvault.common.io.throwIfFatalOrCancellation
import com.mahdiwafy.keyvault.feature.auth.companion.CompanionAuthError
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.error_failed_unknown

internal class CompanionAuthTransferException(
    message: String?,
    cause: Throwable,
) : IllegalStateException(message, cause), Readable {
    override val title: TextHolder = message?.let(TextHolder::Value)
        ?: Res.string.error_failed_unknown.wrap()
}

internal suspend fun runCompanionTransfer(
    notifyError: (CompanionAuthError, String?) -> Unit,
    block: suspend () -> Unit,
) {
    try {
        block()
    } catch (e: Throwable) {
        e.throwIfFatalOrCancellation()

        val message = e.message
        runCatchingNonFatal {
            notifyError(
                CompanionAuthError.REQUEST_FAILED,
                message,
            )
        }
        throw CompanionAuthTransferException(
            message = message,
            cause = e,
        )
    }
}
