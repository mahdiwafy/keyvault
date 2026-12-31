package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.build.BuildKonfig
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentFileStore
import com.mahdiwafy.keyvault.common.service.attachment.offline.impl.OfflineAttachmentFileStoreImpl
import com.mahdiwafy.keyvault.common.service.backup.BackupDiagnostics
import com.mahdiwafy.keyvault.common.service.backup.BackupEnrollment
import com.mahdiwafy.keyvault.common.service.backup.BackupRepository
import com.mahdiwafy.keyvault.common.service.backup.BackupRepositoryZipImpl
import com.mahdiwafy.keyvault.common.service.backup.BackupRunService
import com.mahdiwafy.keyvault.common.service.backup.GoogleDriveBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.S3BackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.credentialexchange.CxfExportService
import com.mahdiwafy.keyvault.common.service.credentialexchange.impl.CxfExportServiceImpl
import com.mahdiwafy.keyvault.common.service.crypto.SshKeyPkcs8Exporter
import com.mahdiwafy.keyvault.common.service.download.DownloadAttachmentSourceLoader
import com.mahdiwafy.keyvault.common.service.download.DownloadAttachmentSourceLoaderImpl
import com.mahdiwafy.keyvault.common.service.download.DownloadService
import com.mahdiwafy.keyvault.common.service.download.DownloadServiceImpl
import com.mahdiwafy.keyvault.common.service.download.DownloadTask
import com.mahdiwafy.keyvault.common.service.dragout.PreparedContentStore
import com.mahdiwafy.keyvault.common.service.download.DownloadTaskImpl
import com.mahdiwafy.keyvault.common.service.export.JsonExportService
import com.mahdiwafy.keyvault.common.service.export.impl.JsonExportServiceImpl
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDriveAuthService
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDriveAuthServiceImpl
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDriveClientFactory
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDrivePicker
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDrivePickerConfig
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleDrivePickerImpl
import com.mahdiwafy.keyvault.common.service.googledrive.KtorGoogleDriveClientFactory
import com.mahdiwafy.keyvault.common.service.googledrive.identifyGoogleDriveUser
import com.mahdiwafy.keyvault.common.service.http.StorageHttpClient
import com.mahdiwafy.keyvault.common.service.imports.BackupImportService
import com.mahdiwafy.keyvault.common.service.imports.ImportService
import com.mahdiwafy.keyvault.common.service.imports.impl.ImportServiceImpl
import com.mahdiwafy.keyvault.common.service.imports.impl.keyvaultbackup.BackupImportServiceImpl
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.s3.KtorS3ClientFactory
import com.mahdiwafy.keyvault.common.service.s3.S3ClientFactory
import com.mahdiwafy.keyvault.common.service.webdav.KtorWebDavClientFactory
import com.mahdiwafy.keyvault.common.service.webdav.WebDavClientFactory
import com.mahdiwafy.keyvault.common.usecase.CheckS3Connection
import com.mahdiwafy.keyvault.common.usecase.GpgKeyExport
import com.mahdiwafy.keyvault.common.usecase.GpgKeyPrivateExport
import com.mahdiwafy.keyvault.common.usecase.GpgKeyPublicExport
import com.mahdiwafy.keyvault.common.usecase.KeyCertificateExport
import com.mahdiwafy.keyvault.common.usecase.KeyPairExport
import com.mahdiwafy.keyvault.common.usecase.KeyPrivateExport
import com.mahdiwafy.keyvault.common.usecase.KeyPublicExport
import com.mahdiwafy.keyvault.common.usecase.ListGoogleDriveItems
import com.mahdiwafy.keyvault.common.usecase.ListS3Directory
import com.mahdiwafy.keyvault.common.usecase.PrepareGoogleDriveLocation
import com.mahdiwafy.keyvault.common.usecase.RemoveAttachment
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.usecase.impl.CheckS3ConnectionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GpgKeyExportImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GpgKeyPrivateExportImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GpgKeyPublicExportImpl
import com.mahdiwafy.keyvault.common.usecase.impl.KeyCertificateExportImpl
import com.mahdiwafy.keyvault.common.usecase.impl.KeyPairExportImpl
import com.mahdiwafy.keyvault.common.usecase.impl.KeyPrivateExportImpl
import com.mahdiwafy.keyvault.common.usecase.impl.KeyPublicExportImpl
import com.mahdiwafy.keyvault.common.usecase.impl.ListGoogleDriveItemsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.ListS3DirectoryImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PrepareGoogleDriveLocationImpl
import com.mahdiwafy.keyvault.common.usecase.impl.RemoveAttachmentImpl
import com.mahdiwafy.keyvault.crypto.NativeSshKeyPkcs8Exporter
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadCoordinator
import com.mahdiwafy.keyvault.provider.bitwarden.upload.impl.PendingUploadCoordinatorImpl
import com.mahdiwafy.keyvault.util.googledrive.KtorGoogleOAuthClient
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.onClose
import org.koin.plugin.module.dsl.single
import kotlin.time.Clock

internal class ApplicationTransfersModule {
    val module = module {
        single<PreparedContentStore> {
            PreparedContentStore(
                scope = getKoin().get<WindowCoroutineScope>(),
                logRepository = get(),
            )
        } onClose { it?.close() }

        single<DownloadTask> {
            DownloadTaskImpl(
                httpClient = get(),
                fileEncryptionCodec = get(),
                stagingSpoolFactory = get(),
            )
        }

        single<DownloadAttachmentSourceLoaderImpl>() bind DownloadAttachmentSourceLoader::class

        single<KtorWebDavClientFactory>() bind WebDavClientFactory::class

        single<StorageHttpClient>()

        single<KtorS3ClientFactory>() bind S3ClientFactory::class

        single<GoogleDriveAuthService> {
            val httpClient = get<StorageHttpClient>()
            GoogleDriveAuthServiceImpl(
                tokenSource = get(),
                oauthClient = lazy { KtorGoogleOAuthClient(httpClient.client) },
                identify = { accessToken -> identifyGoogleDriveUser(httpClient.client, accessToken) },
                cryptoGenerator = get(),
                base64Service = get(),
                clock = Clock.System,
            )
        }

        single<KtorGoogleDriveClientFactory>() bind GoogleDriveClientFactory::class

        single<GoogleDrivePicker> {
            GoogleDrivePickerImpl(
                authService = get(),
                clientFactory = get(),
                cryptoGenerator = get(),
                config = GoogleDrivePickerConfig.of(
                    apiKey = BuildKonfig.googleDrivePickerApiKey,
                    appId = BuildKonfig.googleDrivePickerAppId,
                ),
            )
        }

        single<ListGoogleDriveItemsImpl>() bind ListGoogleDriveItems::class

        single<PrepareGoogleDriveLocationImpl>() bind PrepareGoogleDriveLocation::class

        single<S3BackupObjectStoreFactory>()

        single<GoogleDriveBackupObjectStoreFactory>()

        single<CheckS3ConnectionImpl>() bind CheckS3Connection::class

        single<ListS3DirectoryImpl>() bind ListS3Directory::class

        single<SshKeyPkcs8Exporter> {
            NativeSshKeyPkcs8Exporter
        }

        single<DownloadServiceImpl>() bind DownloadService::class

        single<RemoveAttachmentImpl>() bind RemoveAttachment::class

        single<PendingUploadCoordinatorImpl>() bind PendingUploadCoordinator::class

        single<OfflineAttachmentFileStoreImpl>() bind OfflineAttachmentFileStore::class

        single<ImportServiceImpl>() bind ImportService::class

        single<BackupImportServiceImpl>() bind BackupImportService::class

        single<JsonExportServiceImpl>() bind JsonExportService::class

        single<CxfExportService> {
            CxfExportServiceImpl(
                passkeyCrypto = get(),
                sshKeyPkcs8Exporter = get(),
            )
        }

        single<KeyPairExportImpl>() bind KeyPairExport::class

        single<KeyPublicExportImpl>() bind KeyPublicExport::class

        single<KeyPrivateExportImpl>() bind KeyPrivateExport::class

        single<KeyCertificateExportImpl>() bind KeyCertificateExport::class

        single<GpgKeyExportImpl>() bind GpgKeyExport::class

        single<GpgKeyPublicExportImpl>() bind GpgKeyPublicExport::class

        single<GpgKeyPrivateExportImpl>() bind GpgKeyPrivateExport::class

        single<BackupRepositoryZipImpl>() bind BackupRepository::class
        single<BackupEnrollment>()

        single<BackupRunService> {
            BackupRunService(
                getVaultSession = get(),
                backupConfigSessionAccess = get(),
                backupRunnerSessionAccess = get(),
                sessionReadRepository = get(),
                vaultSessionLocker = get(),
                diagnostics = BackupDiagnostics(logRepository = get<LogRepository>()),
            )
        }
    }
}
