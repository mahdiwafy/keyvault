package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.NoAnalytics
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.error_google_drive_file_trashed

/** The file is in the trash of Google Drive, so KeyVault does not use it. */
class GoogleDriveFileTrashedException : IllegalStateException("The Google Drive file is in the trash."),
    Readable,
    NoAnalytics {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_google_drive_file_trashed)
}
