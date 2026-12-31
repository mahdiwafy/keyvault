package com.mahdiwafy.keyvault.core.session

import com.mahdiwafy.keyvault.android.webview.AndroidWebViewProxy
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentDirProvider
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentDirProviderAndroid
import com.mahdiwafy.keyvault.common.service.backup.GoogleDriveBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.usecase.Fido2UnlockAvailability

import android.app.Application
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.getSystemService
import com.mahdiwafy.keyvault.android.autofill.AutofillFillContextStore
import com.mahdiwafy.keyvault.android.autofill.AutofillIndex
import com.mahdiwafy.keyvault.android.autofill.AutofillUrlBlockCheck
import com.mahdiwafy.keyvault.android.companion.CompanionBitwardenLoginDependencies
import com.mahdiwafy.keyvault.android.credentialexchange.CredentialExchangeImportTransportAndroid
import com.mahdiwafy.keyvault.android.downloader.journal.DownloadRepositoryImpl
import com.mahdiwafy.keyvault.android.downloader.journal.database.DownloadDatabaseManager
import com.mahdiwafy.keyvault.android.notiifcation.NotificationRepositoryAndroid
import com.mahdiwafy.keyvault.billing.googlePlayPurchased
import com.mahdiwafy.keyvault.billing.hasGooglePlayServices
import com.mahdiwafy.keyvault.common.PlatformTemporaryArtifactRootRegistry
import com.mahdiwafy.keyvault.common.TemporaryArtifactRoot
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.model.Premium
import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationService
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationServiceNone
import com.mahdiwafy.keyvault.common.service.autofill.AutofillIndexRepository
import com.mahdiwafy.keyvault.common.service.autofill.AutofillService
import com.mahdiwafy.keyvault.common.service.backup.AndroidTreeBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.BackupLocalObjectStoreFactoryTag
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.SelectableBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.S3BackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.WebDavBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.biometrics.BiometricKeyRepository
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionHost
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionService
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionStreams
import com.mahdiwafy.keyvault.common.service.browser.UnsupportedBrowserExtension
import com.mahdiwafy.keyvault.common.service.clipboard.ClipboardService
import com.mahdiwafy.keyvault.common.service.connectivity.ConnectivityService
import com.mahdiwafy.keyvault.common.service.credentialexchange.CredentialExchangeImportTransport
import com.mahdiwafy.keyvault.common.service.database.exposed.ExposedDatabaseManager
import com.mahdiwafy.keyvault.common.service.database.exposed.ExposedDatabaseManagerImpl
import com.mahdiwafy.keyvault.common.service.directorywatcher.FileWatcherService
import com.mahdiwafy.keyvault.common.service.dirs.DirsService
import com.mahdiwafy.keyvault.common.service.download.CacheDirProvider
import com.mahdiwafy.keyvault.common.service.download.DownloadManager
import com.mahdiwafy.keyvault.common.service.download.DownloadManagerImpl
import com.mahdiwafy.keyvault.common.service.download.DownloadRepository
import com.mahdiwafy.keyvault.common.service.download.scheduler.DownloadBackgroundScheduler
import com.mahdiwafy.keyvault.common.service.download.scheduler.DownloadBackgroundSchedulerAndroid
import com.mahdiwafy.keyvault.common.service.download.store.DownloadFileStore
import com.mahdiwafy.keyvault.common.service.download.store.DownloadFileStoreAndroid
import com.mahdiwafy.keyvault.common.service.extract.PlatformLinkInfoExtractorRegistry
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgAgentStatusService
import com.mahdiwafy.keyvault.common.service.gpgagent.impl.GpgAgentStatusServiceStatelessProxy
import com.mahdiwafy.keyvault.common.service.keychain.KeychainRepository
import com.mahdiwafy.keyvault.common.service.keychain.impl.KeychainRepositoryNoOp
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStore
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.service.licensekey.LicenseClaimSource
import com.mahdiwafy.keyvault.common.service.logging.PlatformLogSinkRegistry
import com.mahdiwafy.keyvault.common.service.notification.NotificationRepository
import com.mahdiwafy.keyvault.common.service.permission.PermissionService
import com.mahdiwafy.keyvault.common.service.power.PowerService
import com.mahdiwafy.keyvault.common.service.review.ReviewService
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentStatusService
import com.mahdiwafy.keyvault.common.service.sshagent.impl.SshAgentStatusServiceStatelessProxy
import com.mahdiwafy.keyvault.common.service.subscription.SubscriptionService
import com.mahdiwafy.keyvault.common.service.text.TextService
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.CleanUpAttachment
import com.mahdiwafy.keyvault.common.usecase.ClearData
import com.mahdiwafy.keyvault.common.usecase.GetPurchased
import com.mahdiwafy.keyvault.common.usecase.YubiKeyUnlockAvailability
import com.mahdiwafy.keyvault.common.usecase.impl.CleanUpAttachmentImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetPurchasedImpl
import com.mahdiwafy.keyvault.common.worker.WorkerRegistry
import com.mahdiwafy.keyvault.copy.AndroidLinkInfoExtractorRegistry
import com.mahdiwafy.keyvault.copy.AutofillServiceAndroid
import com.mahdiwafy.keyvault.copy.ClearDataAndroid
import com.mahdiwafy.keyvault.copy.ClipboardServiceAndroid
import com.mahdiwafy.keyvault.copy.ConnectivityServiceAndroid
import com.mahdiwafy.keyvault.copy.DirsServiceAndroid
import com.mahdiwafy.keyvault.copy.FileServiceAndroid
import com.mahdiwafy.keyvault.copy.FileWatcherServiceAndroid
import com.mahdiwafy.keyvault.copy.GetBarcodeImageJvm
import com.mahdiwafy.keyvault.copy.LinkInfoExtractorAndroid
import com.mahdiwafy.keyvault.copy.LinkInfoExtractorLaunch
import com.mahdiwafy.keyvault.copy.LogRepositoryAndroid
import com.mahdiwafy.keyvault.copy.PermissionServiceAndroid
import com.mahdiwafy.keyvault.copy.PowerServiceAndroid
import com.mahdiwafy.keyvault.copy.ReviewServiceAndroid
import com.mahdiwafy.keyvault.copy.SharedPreferencesStoreFactory
import com.mahdiwafy.keyvault.copy.SharedPreferencesStoreFactoryV1
import com.mahdiwafy.keyvault.copy.SharedPreferencesStoreFactoryV2
import com.mahdiwafy.keyvault.copy.SubscriptionServiceAndroid
import com.mahdiwafy.keyvault.copy.TextServiceAndroid
import com.mahdiwafy.keyvault.core.session.usecase.BiometricKeyRepositoryAndroid
import com.mahdiwafy.keyvault.core.session.usecase.BiometricStatusUseCaseImpl
import com.mahdiwafy.keyvault.core.session.usecase.DatabaseSqlManagerInFileAndroid
import com.mahdiwafy.keyvault.dataexposed.DatabaseExposed
import com.mahdiwafy.keyvault.di.GlobalModuleJvm
import com.mahdiwafy.keyvault.feature.auth.companion.CompanionAuthBridgeAndroid
import com.mahdiwafy.keyvault.feature.auth.companion.CompanionAuthInitiatorAndroid
import com.mahdiwafy.keyvault.feature.auth.companion.CompanionAuthReceiverAndroid
import com.mahdiwafy.keyvault.feature.auth.companion.CompanionAuthSecurityAndroid
import com.mahdiwafy.keyvault.feature.auth.companion.CompanionAuthTransportAndroid
import com.mahdiwafy.keyvault.feature.barcodetype.GetBarcodeImage
import com.mahdiwafy.keyvault.feature.navigation.NavigationModule
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.LocalPath
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadDirProvider
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadDirProviderAndroid
import com.mahdiwafy.keyvault.util.io.toLocalPath
import com.mahdiwafy.keyvault.util.networkcost.AndroidNetworkCostMonitor
import com.mahdiwafy.keyvault.util.networkcost.NetworkCostMonitor
import db_key_value.datastore.DataStoreKeyValueStore
import db_key_value.datastore.encrypted.SecureDataStoreKeyValueStore
import db_key_value.datastore.encrypted.SecureStorageCoordinator
import db_key_value.shared_prefs.SharedPrefsKeyValueStore
import db_key_value.shared_prefs.encrypted.SecureSharedPrefsKeyValueStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.qualifier.named
import org.koin.dsl.binds
import org.koin.dsl.module
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single

class CacheDirProviderAndroid(
    private val context: Context,
) : CacheDirProvider {

    override suspend fun get(): LocalPath = withContext(Dispatchers.IO) {
        getBlocking()
    }

    override fun getBlocking(): LocalPath = context.cacheDir.toLocalPath()
}

class PlatformApplicationModule {
    val module = module {
        includes(GlobalModuleJvm().module)
        single {
            PlatformLinkInfoExtractorRegistry(
                listOf(
                    get<LinkInfoExtractorAndroid>(),
                    get<LinkInfoExtractorLaunch>(),
                ),
            )
        }
        single { PlatformLogSinkRegistry(listOf(get<LogRepositoryAndroid>())) }
        single { AndroidLinkInfoExtractorRegistry(listOf(get<LinkInfoExtractorAndroid>())) }
        single {
            val context: Context = get()
            PlatformTemporaryArtifactRootRegistry(
                listOf(
                    TemporaryArtifactRoot(
                        label = "android-files",
                        provideDirectory = {
                            context.filesDir.toLocalPath()
                        },
                    ),
                    TemporaryArtifactRoot(
                        label = "android-downloads",
                        provideDirectory = {
                            DownloadFileStoreAndroid.getDir(context).toLocalPath()
                        },
                    ),
                ),
            )
        }

        factory<LeContext>() {
            val context: Context = get()
            LeContext(context)
        }
        single<BackupObjectStoreFactory>(qualifier = named(BackupLocalObjectStoreFactoryTag)) {
            AndroidTreeBackupObjectStoreFactory(
                context = get(),
            )
        }
        single<BackupObjectStoreFactory> {
            SelectableBackupObjectStoreFactory(
                localFactory = get(qualifier = named(BackupLocalObjectStoreFactoryTag)),
                webDavFactory = WebDavBackupObjectStoreFactory(
                    webDavClientFactory = get(),
                ),
                s3Factory = get<S3BackupObjectStoreFactory>(),
                googleDriveFactory = get<GoogleDriveBackupObjectStoreFactory>(),
            )
        }
        single<BiometricStatusUseCase> {
            BiometricStatusUseCaseImpl(
                application = get(),
                logRepository = get(),
            )
        }
        single<BiometricKeyRepository> {
            BiometricKeyRepositoryAndroid()
        }
        single<Fido2UnlockAvailability> {
            Fido2UnlockAvailability { true }
        }
        single<YubiKeyUnlockAvailability> {
            YubiKeyUnlockAvailability { true }
        }
        single<KeychainRepository> {
            KeychainRepositoryNoOp()
        }
        single<AndroidWebViewProxy> {
            AndroidWebViewProxy(
                state = get(),
            )
        }
        // Only the desktop app serves browser extensions.
        single { UnsupportedBrowserExtension } binds arrayOf(
            BrowserExtensionService::class,
            BrowserExtensionHost::class,
            BrowserExtensionStreams::class,
        )
        single<NotificationRepository> {
            NotificationRepositoryAndroid(
                context = get(),
            )
        }
        single<GetBarcodeImage> {
            GetBarcodeImageJvm()
        }

        single<CacheDirProvider> {
            CacheDirProviderAndroid(
                context = get(),
            )
        }
        single<PendingUploadDirProvider> {
            PendingUploadDirProviderAndroid(
                context = get(),
            )
        }
        single<OfflineAttachmentDirProvider> {
            OfflineAttachmentDirProviderAndroid(
                context = get(),
            )
        }
        single<GetPurchased> {
            GetPurchasedImpl(
                config = get(),
                storePurchased = get<SubscriptionService>().googlePlayPurchased(
                    hasGooglePlayServices = get<Context>().hasGooglePlayServices(),
                ),
                getLicensePremium = get(),
                getDebugPremium = get(),
                getCachePremium = get(),
                putCachePremium = get(),
                windowCoroutineScope = get(),
                // KeyVault Unlocked: grant Premium when nothing is purchased.
                withoutPurchase = Premium.PURCHASED,
            )
        }

        single<CleanUpAttachment> {
            CleanUpAttachmentImpl(
                context = get<Application>(),
                logRepository = get(),
                downloadRepository = get(),
            )
        }
        single<ClipboardService> {
            ClipboardServiceAndroid(
                application = get<Application>(),
                clipboardManager = get<Application>().getSystemService<ClipboardManager>()!!,
                windowCoroutineScope = get(),
                getClipboardAutoClear = get(),
            )
        }
        single<CompanionAuthTransportAndroid> {
            CompanionAuthTransportAndroid(
                application = get(),
                fileService = get(),
            )
        }
        single<CompanionAuthSecurityAndroid> {
            CompanionAuthSecurityAndroid(
                application = get(),
                json = get(),
                cryptoGenerator = get(),
                cipherEncryptor = get(),
                base64Service = get(),
            )
        }
        single<CompanionAuthInitiatorAndroid> {
            CompanionAuthInitiatorAndroid(
                application = get(),
                json = get(),
                transport = get(),
                security = get(),
                getVaultSession = get(),
            )
        }
        single<CompanionAuthReceiverAndroid> {
            CompanionAuthReceiverAndroid(
                json = get(),
                transport = get(),
                security = get(),
            )
        }
        single<CompanionAuthBridgeAndroid> {
            CompanionAuthBridgeAndroid(
                json = get(),
                initiator = get(),
                receiver = get(),
                security = get(),
            )
        }
        factory<CompanionBitwardenLoginDependencies>()
        single<ConnectivityService> {
            ConnectivityServiceAndroid(
                context = get<Application>(),
            )
        }
        single<NetworkCostMonitor> {
            AndroidNetworkCostMonitor(
                context = get<Application>(),
            )
        }
        single<CredentialExchangeImportTransport> {
            CredentialExchangeImportTransportAndroid(
                logRepository = get(),
            )
        }
        single<DirsService> {
            DirsServiceAndroid(
                context = get<Application>(),
            )
        }
        single<FileWatcherService> {
            FileWatcherServiceAndroid(
                context = get<Application>(),
            )
        }
        single<PowerService> {
            PowerServiceAndroid(
                application = get<Application>(),
            )
        }
        single {
            PermissionServiceAndroid(
                context = get<Application>(),
            )
        }
        factory<PermissionService> {
            get<PermissionServiceAndroid>()
        }
        single<LinkInfoExtractorAndroid> {
            LinkInfoExtractorAndroid(
                packageManager = get(),
            )
        }
        single<LinkInfoExtractorLaunch> {
            LinkInfoExtractorLaunch(
                packageManager = get(),
            )
        }
        single<TextService> {
            TextServiceAndroid(
                fileService = get(),
            )
        }
        single<FileService> {
            FileServiceAndroid(
                context = get<Application>(),
            )
        }
        single<SshAgentStatusService> {
            SshAgentStatusServiceStatelessProxy(
                getSshAgent = get(),
            )
        }
        single<GpgAgentStatusService> {
            GpgAgentStatusServiceStatelessProxy(
                getGpgAgent = get(),
            )
        }
        single<ReviewService> {
            ReviewServiceAndroid(
                context = get<Application>(),
            )
        }
        factory<PackageManager> {
            get<Application>().packageManager
        }
        single<DownloadFileStore> {
            DownloadFileStoreAndroid(
                context = get<Application>(),
            )
        }
        single<DownloadBackgroundScheduler> {
            DownloadBackgroundSchedulerAndroid(
                context = get<Application>(),
            )
        }
        single<DownloadManager> {
            DownloadManagerImpl(
                windowCoroutineScope = get(),
                downloadRepository = get(),
                sourceLoader = get(),
                downloadFileStore = get(),
                downloadBackgroundScheduler = get(),
                base64Service = get(),
                cryptoGenerator = get(),
            )
        }
        single<DownloadRepository> {
            DownloadRepositoryImpl(
                databaseManager = get(),
            )
        }
        single<AutofillService> {
            AutofillServiceAndroid(
                application = get(),
                showMessage = get(),
            )
        }
        // The autofill service writes it and the fill keyboard reads it.
        single<AutofillFillContextStore>()
        factory<AutofillUrlBlockCheck>()
        single<AutofillIndexRepository>()
        single<AutofillIndex>()
        single<SubscriptionServiceAndroid> {
            SubscriptionServiceAndroid(
                context = get(),
                billingManager = get(),
                cryptoGenerator = get(),
            )
        }
        factory<SubscriptionService> {
            get<SubscriptionServiceAndroid>()
        }
        factory<LicenseClaimSource> {
            get<SubscriptionServiceAndroid>()
        }
        single<ClearData> {
            ClearDataAndroid(get())
        }
        single { SharedPreferencesStoreFactoryV1(context = get(), logRepository = get()) }
        single { SharedPreferencesStoreFactoryV2(get(), get(), get(), get()) }
        single<KeyValueStoreFactory> { get<SharedPreferencesStoreFactoryV2>() }
        single<SecureStorageCoordinator> {
            SecureStorageCoordinator.create(
                context = get<Application>(),
                logRepository = get(),
            )
        }
        single<DownloadDatabaseManager> {
            DownloadDatabaseManager(
                applicationContext = get<Application>(),
                name = "download",
                deviceEncryptionKeyUseCase = get(),
            )
        }
        single<ExposedDatabaseManager> {
            val sqlManager = DatabaseSqlManagerInFileAndroid<DatabaseExposed>(
                context = get<Application>(),
                fileName = "database_exposed",
                onCreate = { database ->
                    ioUnit()
                },
            )
            ExposedDatabaseManagerImpl(
                logRepository = get(),
                cryptoGenerator = get(),
                settingsRepository = get(),
                generateMasterKeyUseCase = get(),
                generateMasterHashUseCase = get(),
                generateMasterSaltUseCase = get(),
                json = get(),
                sqlManager = sqlManager,
            )
        }
        single<LogRepositoryAndroid> {
            LogRepositoryAndroid()
        }
    }
}
