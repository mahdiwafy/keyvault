package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.NoAnalytics
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

/** A Google sign-in failed: Google reported an error, or rejected the code. */
class GoogleDriveSignInException(
    cause: Throwable? = null,
) : IllegalStateException("Google sign-in failed.", cause),
    Readable,
    NoAnalytics {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_google_drive_sign_in_failed)
}
