package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.NoAnalytics
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

/**
 * KeyVault can not get an access token for a Google Drive account without
 * the user: the grant was revoked or expired, or it was issued to an OAuth
 * client of another platform.
 */
class GoogleDriveAuthorizationRequiredException(
    cause: Throwable? = null,
) : IllegalStateException("Google Drive needs the user to sign in again.", cause),
    Readable,
    NoAnalytics {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_google_drive_reauthorize)
}
