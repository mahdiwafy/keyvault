package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.model.GoogleDriveLocation
import com.mahdiwafy.keyvault.common.model.S3Location
import com.mahdiwafy.keyvault.common.model.WebDavLocation

data class AddKeePassAccountParams(
    val mode: Mode,
    val dbUri: String,
    val dbFileName: String,
    val managedByApp: Boolean = false,
    val webDav: WebDavLocation.File? = null,
    val s3: S3Location.Object? = null,
    /** For a new database, its file ID is reserved, and the file does not exist yet. */
    val googleDrive: GoogleDriveLocation.File? = null,
    val dbAccessToken: String? = null,
    val keyUri: String?,
    val keyAccessToken: String? = null,
    val password: String,
    val syncMode: SyncMode = SyncMode.Queued,
) {
    init {
        require(listOfNotNull(webDav, s3, googleDrive).size <= 1) {
            "A KeePass database has a single location."
        }
    }

    sealed interface Mode {
        data class New(
            val allowOverwrite: Boolean,
        ) : Mode

        data object Open : Mode
    }

    enum class SyncMode {
        Queued,
        Direct,
    }
}
