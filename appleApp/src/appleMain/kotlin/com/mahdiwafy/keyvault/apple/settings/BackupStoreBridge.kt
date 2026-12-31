package com.mahdiwafy.keyvault.apple.settings

import com.mahdiwafy.keyvault.common.service.backup.BackupStoreConfig

/** The store kind as it crosses the Swift bridge. */
internal fun BackupStoreConfig.bridgeKind(): String = when (this) {
    is BackupStoreConfig.Local -> "local"
    is BackupStoreConfig.WebDav -> "webdav"
    is BackupStoreConfig.S3 -> "s3"
    is BackupStoreConfig.GoogleDrive -> "googledrive"
}
