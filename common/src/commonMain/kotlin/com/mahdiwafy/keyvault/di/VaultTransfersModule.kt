package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentFetcher
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentNetworkGate
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentReader
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentReconciler
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentService
import com.mahdiwafy.keyvault.common.service.attachment.offline.impl.OfflineAttachmentFetcherImpl
import com.mahdiwafy.keyvault.common.service.attachment.offline.impl.OfflineAttachmentNetworkGateImpl
import com.mahdiwafy.keyvault.common.service.attachment.offline.impl.OfflineAttachmentReaderImpl
import com.mahdiwafy.keyvault.common.service.attachment.offline.impl.OfflineAttachmentReconcilerImpl
import com.mahdiwafy.keyvault.common.service.attachment.offline.impl.OfflineAttachmentServiceImpl
import com.mahdiwafy.keyvault.common.service.download.BitwardenAttachmentSourceLoader
import com.mahdiwafy.keyvault.common.service.download.BitwardenAttachmentHttpClientProvider
import com.mahdiwafy.keyvault.common.service.download.BitwardenAttachmentHttpClientProviderImpl
import com.mahdiwafy.keyvault.common.service.backup.BackupConfigRepository
import com.mahdiwafy.keyvault.common.service.backup.BackupConfigRepositoryImpl
import com.mahdiwafy.keyvault.common.service.backup.BackupDiagnostics
import com.mahdiwafy.keyvault.common.service.backup.BackupRunService
import com.mahdiwafy.keyvault.common.service.backup.BackupRunner
import com.mahdiwafy.keyvault.common.service.download.KeePassAttachmentSourceLoader
import com.mahdiwafy.keyvault.common.service.download.KeePassAttachmentSourceLoaderImpl
import com.mahdiwafy.keyvault.common.service.download.NativeAttachmentSourceLoader
import com.mahdiwafy.keyvault.common.service.download.NativeAttachmentSourceLoaderImpl
import com.mahdiwafy.keyvault.common.service.download.KeePassAttachmentSourceResolverImpl
import com.mahdiwafy.keyvault.common.service.export.ExportVaultDataService
import com.mahdiwafy.keyvault.common.service.export.ExportVaultDataServiceImpl
import com.mahdiwafy.keyvault.common.service.export.KdbxExportService
import com.mahdiwafy.keyvault.common.service.export.impl.KdbxExportServiceImpl
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.service.keepass.DefaultKeePassAttachmentStorageFactory
import com.mahdiwafy.keyvault.common.service.keepass.KeePassAttachmentReader
import com.mahdiwafy.keyvault.common.service.keyvalue.VaultSettingsKeyValueStore
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.staging.StagingSpoolFactory
import com.mahdiwafy.keyvault.common.service.text.Base32Service
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.BackupSettings
import com.mahdiwafy.keyvault.common.usecase.CanPreviewAttachment
import com.mahdiwafy.keyvault.common.usecase.DownloadAttachment
import com.mahdiwafy.keyvault.common.usecase.DownloadAttachmentMetadata
import com.mahdiwafy.keyvault.common.usecase.ExportLogs
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentOfflineStatus
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentPreview
import com.mahdiwafy.keyvault.common.usecase.PrepareAttachmentContent
import com.mahdiwafy.keyvault.common.usecase.impl.PrepareAttachmentContentImpl
import com.mahdiwafy.keyvault.common.usecase.MarkBackupAsDirty
import com.mahdiwafy.keyvault.common.usecase.PinAttachmentOffline
import com.mahdiwafy.keyvault.common.usecase.RetryAttachmentOffline
import com.mahdiwafy.keyvault.common.usecase.UnpinAttachmentOffline
import com.mahdiwafy.keyvault.common.usecase.UploadGpgPublicKey
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.usecase.impl.BackupSettingsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.CanPreviewAttachmentImpl
import com.mahdiwafy.keyvault.common.usecase.impl.DownloadAttachmentImpl2
import com.mahdiwafy.keyvault.common.usecase.impl.DownloadAttachmentMetadataImpl2
import com.mahdiwafy.keyvault.common.usecase.impl.GetAttachmentOfflineStatusImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAttachmentPreviewImpl
import com.mahdiwafy.keyvault.common.usecase.impl.MarkBackupAsDirtyImpl
import com.mahdiwafy.keyvault.common.usecase.impl.OfflineFirstDownloadAttachmentMetadata
import com.mahdiwafy.keyvault.common.usecase.impl.PinAttachmentOfflineImpl
import com.mahdiwafy.keyvault.common.usecase.impl.RetryAttachmentOfflineImpl
import com.mahdiwafy.keyvault.common.usecase.impl.UnpinAttachmentOfflineImpl
import com.mahdiwafy.keyvault.common.usecase.impl.UploadGpgPublicKeyImpl
import com.mahdiwafy.keyvault.platform.isPortable
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenCipherRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.sync.v2.keepass.codec.KeePassCipherCodec
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadGarbageCollector
import com.mahdiwafy.keyvault.provider.bitwarden.upload.impl.PendingUploadGarbageCollectorImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.ExportLogsImpl
import com.mahdiwafy.keyvault.provider.nativeaccount.blob.NativeAttachmentStore
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.scoped

internal class VaultTransfersModule {
    val module = module {
        scope<VaultSessionScope> {
            scoped<BitwardenAttachmentSourceLoader>()
            scoped<BitwardenAttachmentHttpClientProviderImpl>() bind BitwardenAttachmentHttpClientProvider::class
            scoped<BackupConfigRepository> {
                BackupConfigRepositoryImpl(
                    store = get<VaultSettingsKeyValueStore>(),
                    runMutex = if (isPortable) get<BackupRunService>().runMutex else null,
                    json = get(),
                )
            }

            scoped<MarkBackupAsDirtyImpl>() bind MarkBackupAsDirty::class

            scoped<NativeAttachmentSourceLoaderImpl>() bind NativeAttachmentSourceLoader::class

            scoped<KeePassAttachmentSourceLoader> {
                KeePassAttachmentSourceLoaderImpl(
                    keePassSourceResolver = KeePassAttachmentSourceResolverImpl(
                        tokenRepository = get<ServiceTokenRepository>(),
                        cipherRepository = get<BitwardenCipherRepository>(),
                        base32Service = get<Base32Service>(),
                    ),
                    keePassAttachmentReader = KeePassAttachmentReader(
                        base64Service = get<Base64Service>(),
                        storageFactory = DefaultKeePassAttachmentStorageFactory(
                            fileService = get<FileService>(),
                            webDavClientFactory = get(),
                            s3ClientFactory = get(),
                            googleDriveClientFactory = get(),
                        ),
                        stagingSpoolFactory = get<StagingSpoolFactory>(),
                    ),
                )
            }

            scoped<ExportVaultDataServiceImpl>() bind ExportVaultDataService::class

            scoped<KdbxExportService> {
                KdbxExportServiceImpl(
                    vault = get(),
                    cipherRepository = get(),
                    getFolderTreeById = get(),
                    cipherCodec = KeePassCipherCodec(
                        cryptoGenerator = get(),
                        base32Service = get(),
                        base64Service = get(),
                        fileService = get(),
                        pendingUploadCoordinator = get(),
                        getPasswordStrength = get(),
                        json = get(),
                        gpgKeyMetadataResolver = getOrNull(),
                    ),
                    stagingSpoolFactory = get(),
                )
            }

            scoped<BackupRunner> {
                BackupRunner(
                    requireEnrollment = isPortable,
                    exportVaultDataService = get(),
                    backupRepository = get(),
                    backupObjectStoreFactory = get(),
                    cryptoGenerator = get(),
                    base64Service = get(),
                    dateFormatter = get(),
                    downloadSourceLoader = get(),
                    downloadAttachmentMetadata = get(),
                    diagnostics = BackupDiagnostics(logRepository = get<LogRepository>()),
                )
            }

            scoped<DownloadAttachmentImpl2>() bind DownloadAttachment::class

            // Resolvable by itself for the readers that must reach the real source.
            scoped<DownloadAttachmentMetadataImpl2>()

            scoped<DownloadAttachmentMetadata> {
                OfflineFirstDownloadAttachmentMetadata(
                    delegate = get<DownloadAttachmentMetadataImpl2>(),
                    repository = get(),
                    cipherRepository = get(),
                    fileStore = get(),
                    logRepository = get(),
                )
            }

            scoped<PrepareAttachmentContentImpl>() bind PrepareAttachmentContent::class

            scoped<GetAttachmentPreviewImpl>() bind GetAttachmentPreview::class

            scoped<CanPreviewAttachmentImpl>() bind CanPreviewAttachment::class

            scoped<OfflineAttachmentNetworkGate> {
                OfflineAttachmentNetworkGateImpl(
                    scope = get<WindowCoroutineScope>(),
                    getAttachmentsOfflineAll = get(),
                    getAttachmentsOfflineNetwork = get(),
                    networkCostMonitor = get(),
                )
            }

            scoped<NativeAttachmentStore>()
            scoped<OfflineAttachmentFetcher> {
                OfflineAttachmentFetcherImpl(
                    scope = get<WindowCoroutineScope>(),
                    repository = get(),
                    cipherRepository = get(),
                    // The real source, never the offline-first decorator:
                    // a fetch must not read back the copy it replaces.
                    downloadAttachmentMetadata = get<DownloadAttachmentMetadataImpl2>(),
                    native = get(),
                    sourceLoader = get(),
                    fileStore = get(),
                    base64Service = get(),
                    networkGate = get(),
                    logRepository = get(),
                )
            }

            scoped<OfflineAttachmentReader> {
                OfflineAttachmentReaderImpl(
                    repository = get(),
                    cipherRepository = get(),
                    fileStore = get(),
                    fetcher = get(),
                    // The fallback reaches the real source, never the copy.
                    downloadAttachmentMetadata = get<DownloadAttachmentMetadataImpl2>(),
                    sourceLoader = get(),
                    base64Service = get(),
                    logRepository = get(),
                )
            }

            scoped<OfflineAttachmentService> {
                OfflineAttachmentServiceImpl(
                    scope = get<WindowCoroutineScope>(),
                    repository = get(),
                    cipherRepository = get(),
                    fileStore = get(),
                    fetcher = get(),
                    networkGate = get(),
                    cryptoGenerator = get(),
                )
            }

            scoped<OfflineAttachmentReconcilerImpl>() bind OfflineAttachmentReconciler::class

            scoped<PinAttachmentOfflineImpl>() bind PinAttachmentOffline::class

            scoped<UnpinAttachmentOfflineImpl>() bind UnpinAttachmentOffline::class

            scoped<RetryAttachmentOfflineImpl>() bind RetryAttachmentOffline::class

            scoped<GetAttachmentOfflineStatusImpl>() bind GetAttachmentOfflineStatus::class

            scoped<BackupSettingsImpl>() bind BackupSettings::class

            scoped<UploadGpgPublicKeyImpl>() bind UploadGpgPublicKey::class

            scoped<ExportLogsImpl>() bind ExportLogs::class

            scoped<PendingUploadGarbageCollectorImpl> {
                PendingUploadGarbageCollectorImpl(
                    db = get(),
                    pendingUploadCoordinator = get(),
                    logRepository = get(),
                )
            } bind PendingUploadGarbageCollector::class
        }
    }
}
