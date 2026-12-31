package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.NoAnalytics
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.error_google_drive_backup_folder_missing

/** The backup folder was deleted from Google Drive, or is in its trash. */
class GoogleDriveBackupFolderMissingException :
    IllegalStateException("The Google Drive backup folder is missing."),
    Readable,
    NoAnalytics {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_google_drive_backup_folder_missing)
}
