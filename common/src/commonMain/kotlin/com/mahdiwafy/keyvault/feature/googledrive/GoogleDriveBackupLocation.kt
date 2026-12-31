package com.mahdiwafy.keyvault.feature.googledrive

import com.mahdiwafy.keyvault.common.model.GoogleDriveLocation
import com.mahdiwafy.keyvault.common.service.backup.BackupStoreConfig

/** The Google Drive settings that pick the folder of the backups. */
fun BackupStoreConfig.GoogleDrive.toSettingsRoute() = GoogleDriveSettingsRoute(
    args = GoogleDriveSettingsRoute.Args(
        account = account,
        folderName = folderName.orEmpty(),
        purpose = GoogleDriveSettingsRoute.Purpose.Folder,
    ),
)

fun GoogleDriveLocation.Folder.toBackupStoreConfig() = BackupStoreConfig.GoogleDrive(
    account = account,
    folderId = folderId,
    folderName = folderName,
)
