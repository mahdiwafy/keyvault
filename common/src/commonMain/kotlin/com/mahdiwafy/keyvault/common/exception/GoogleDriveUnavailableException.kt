package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.NoAnalytics
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

/** This build has no Google OAuth client for the platform, or Google rejected it. */
class GoogleDriveUnavailableException(
    cause: Throwable? = null,
) : IllegalStateException("Google Drive is not available in this build.", cause),
    Readable,
    NoAnalytics {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_google_drive_unavailable)
}
