package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.measure
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.AccountTask
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.crypto.GpgCertificateMaterialReconciler
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyMetadataResolver
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDriveClientFactory
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.text.Base32Service
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.service.webdav.KtorWebDavClientFactory
import com.mahdiwafy.keyvault.common.service.s3.S3ClientFactory
import com.mahdiwafy.keyvault.common.service.staging.StagingSpoolFactory
import com.mahdiwafy.keyvault.common.service.webdav.WebDavClientFactory
import com.mahdiwafy.keyvault.common.usecase.GetPasswordStrength
import com.mahdiwafy.keyvault.common.usecase.Watchdog
import com.mahdiwafy.keyvault.core.store.bitwarden.KeePassToken
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.keepass.KeePassSyncCoordinator
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadCoordinator
import kotlinx.serialization.json.Json

class SyncByKeePassTokenImpl internal constructor(
    private val logRepository: LogRepository,
    private val cryptoGenerator: CryptoGenerator,
    private val base32Service: Base32Service,
    private val base64Service: Base64Service,
    private val fileService: FileService,
    private val getPasswordStrength: GetPasswordStrength,
    private val json: Json,
    private val db: VaultDatabaseManager,
    private val pendingUploadCoordinator: PendingUploadCoordinator,
    private val stagingSpoolFactory: StagingSpoolFactory,
    private val webDavClientFactory: WebDavClientFactory,
    private val s3ClientFactory: S3ClientFactory,
    private val googleDriveClientFactory: GoogleDriveClientFactory,
    private val watchdog: Watchdog,
    private val gpgCertificateMaterialReconciler: GpgCertificateMaterialReconciler,
    private val gpgKeyMetadataResolver: GpgKeyMetadataResolver? = null,
) : SyncByKeePassToken {
    companion object {
        private const val TAG = "SyncById.keepass"
    }

    override fun invoke(user: KeePassToken): IO<Unit> = watchdog
        .track(
            accountId = AccountId(user.id),
            accountTask = AccountTask.SYNC,
        ) {
            val coordinator = KeePassSyncCoordinator(
                logRepository = logRepository,
                cryptoGenerator = cryptoGenerator,
                base32Service = base32Service,
                base64Service = base64Service,
                fileService = fileService,
                getPasswordStrength = getPasswordStrength,
                gpgCertificateMaterialReconciler = gpgCertificateMaterialReconciler,
                gpgKeyMetadataResolver = gpgKeyMetadataResolver,
                json = json,
                db = db,
                pendingUploadCoordinator = pendingUploadCoordinator,
                stagingSpoolFactory = stagingSpoolFactory,
                webDavClientFactory = webDavClientFactory,
                s3ClientFactory = s3ClientFactory,
                googleDriveClientFactory = googleDriveClientFactory,
            )
            // A repair can replace credentials or the document grant while this run is queued.
            val current = db.mutate(TAG) { database ->
                database.accountQueries.getByAccountId(user.id).executeAsOneOrNull()?.data_ as? KeePassToken
            }.bind()
            if (current != null) coordinator.sync(current)
        }
        .measure { duration, _ ->
            val message = "Synced KeePass account in $duration."
            logRepository.post(TAG, message)
        }
}
