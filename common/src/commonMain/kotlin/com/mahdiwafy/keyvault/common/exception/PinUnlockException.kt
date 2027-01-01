package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.NoAnalytics
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

/**
 * A PIN unlock attempt failed. [remainingAttempts] is how many more
 * wrong PINs are accepted before PIN unlock is removed; `0` means this
 * attempt exhausted the limit and the protector has been deleted, so
 * the master password is required.
 */
class PinUnlockException(
    val remainingAttempts: Int,
) : RuntimeException("Incorrect PIN"),
    Readable,
    NoAnalytics {
    override val title: TextHolder
        get() = if (remainingAttempts > 0) {
            TextHolder.Res(Res.string.pin_unlock_error_incorrect)
        } else {
            TextHolder.Res(Res.string.pin_unlock_error_locked_out)
        }

    override val text: TextHolder?
        get() = if (remainingAttempts > 0) {
            TextHolder.Formatted(
                Res.string.pin_unlock_error_remaining,
                TextHolder.Value(remainingAttempts.toString()),
            )
        } else {
            TextHolder.Res(Res.string.pin_unlock_error_locked_out_text)
        }
}
