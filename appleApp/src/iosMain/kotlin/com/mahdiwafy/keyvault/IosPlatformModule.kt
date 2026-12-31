package com.mahdiwafy.keyvault

import com.mahdiwafy.keyvault.common.usecase.Fido2UnlockAvailability

import com.mahdiwafy.keyvault.apple.billing.SubscriptionServiceApple
import com.mahdiwafy.keyvault.apple.billing.appleIsFreeDistribution
import com.mahdiwafy.keyvault.apple.billing.appleStorePurchased
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationService
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationServiceNone
import com.mahdiwafy.keyvault.common.service.autofill.AutofillService
import com.mahdiwafy.keyvault.common.service.backup.BackupSchedulerWorker
import com.mahdiwafy.keyvault.common.service.biometrics.BiometricKeyRepository
import com.mahdiwafy.keyvault.common.service.clipboard.ClipboardService
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyExpirationService
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyGenerator
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyImportService
import com.mahdiwafy.keyvault.common.service.crypto.GpgOpenPgpVerifier
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.database.exposed.ExposedDatabaseManager
import com.mahdiwafy.keyvault.common.service.database.exposed.ExposedDatabaseManagerImpl
import com.mahdiwafy.keyvault.common.service.dirs.DirsService
import com.mahdiwafy.keyvault.common.service.download.CacheDirProvider
import com.mahdiwafy.keyvault.common.service.download.CacheDirProviderApple
import com.mahdiwafy.keyvault.common.service.download.DownloadManager
import com.mahdiwafy.keyvault.common.service.download.DownloadManagerImpl
import com.mahdiwafy.keyvault.common.service.download.DownloadRepository
import com.mahdiwafy.keyvault.common.service.download.DownloadRepositoryInMemory
import com.mahdiwafy.keyvault.common.service.download.scheduler.DownloadBackgroundScheduler
import com.mahdiwafy.keyvault.common.service.download.scheduler.DownloadBackgroundSchedulerNoOp
import com.mahdiwafy.keyvault.common.service.download.store.DownloadFileStore
import com.mahdiwafy.keyvault.common.service.download.store.DownloadFileStoreApple
import com.mahdiwafy.keyvault.common.service.execute.ExecuteCommand
import com.mahdiwafy.keyvault.common.service.execute.impl.ExecuteCommandImpl
import com.mahdiwafy.keyvault.common.service.extract.PlatformLinkInfoExtractorRegistry
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.service.flavor.AppDistribution
import com.mahdiwafy.keyvault.common.service.flavor.FlavorConfig
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleTokenSource
import com.mahdiwafy.keyvault.common.service.googledrive.appleGoogleTokenSource
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgAgentStatusService
import com.mahdiwafy.keyvault.common.service.gpgagent.impl.GpgAgentStatusServiceImpl
import com.mahdiwafy.keyvault.common.service.http.KeyVaultHttpUserAgent
import com.mahdiwafy.keyvault.common.service.keychain.KeychainRepository
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.service.licensekey.EcdsaP256LicenseSignatureVerifier
import com.mahdiwafy.keyvault.common.service.licensekey.LicenseClaimSource
import com.mahdiwafy.keyvault.common.service.licensekey.LicenseSignatureVerifier
import com.mahdiwafy.keyvault.common.service.logging.PlatformLogSinkRegistry
import com.mahdiwafy.keyvault.common.service.logging.kotlin.LogRepositoryKotlin
import com.mahdiwafy.keyvault.common.service.power.PowerService
import com.mahdiwafy.keyvault.common.service.review.ReviewService
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentStatusService
import com.mahdiwafy.keyvault.common.service.sshagent.impl.SshAgentStatusServiceImpl
import com.mahdiwafy.keyvault.common.service.subscription.SubscriptionService
import com.mahdiwafy.keyvault.common.service.text.Base32Service
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.service.text.TextService
import com.mahdiwafy.keyvault.common.service.text.impl.Base32ServiceImpl
import com.mahdiwafy.keyvault.common.service.text.impl.Base64ServiceImpl
import com.mahdiwafy.keyvault.common.service.text.impl.TextServiceImpl
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.CheckWebDavConnection
import com.mahdiwafy.keyvault.common.usecase.CleanUpAttachment
import com.mahdiwafy.keyvault.common.usecase.ClearData
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GetAppBuildDate
import com.mahdiwafy.keyvault.common.usecase.GetAppBuildRef
import com.mahdiwafy.keyvault.common.usecase.GetLocale
import com.mahdiwafy.keyvault.common.usecase.GetPurchased
import com.mahdiwafy.keyvault.common.usecase.NumberFormatter
import com.mahdiwafy.keyvault.common.usecase.PutLocale
import com.mahdiwafy.keyvault.common.usecase.UpgradeBackupEncryption
import com.mahdiwafy.keyvault.common.usecase.RunBackupNow
import com.mahdiwafy.keyvault.common.usecase.TestBackupLocation
import com.mahdiwafy.keyvault.common.usecase.YubiKeyUnlockAvailability
import com.mahdiwafy.keyvault.common.usecase.impl.UpgradeBackupEncryptionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.RunBackupNowImpl
import com.mahdiwafy.keyvault.common.usecase.impl.TestBackupLocationImpl
import com.mahdiwafy.keyvault.common.usecase.impl.CheckWebDavConnectionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetLocaleImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutLocaleImpl
import com.mahdiwafy.keyvault.common.worker.WorkerRegistry
import com.mahdiwafy.keyvault.copy.AutofillServiceIos
import com.mahdiwafy.keyvault.copy.CleanUpAttachmentIos
import com.mahdiwafy.keyvault.copy.ClearDataApple
import com.mahdiwafy.keyvault.copy.ClipboardServiceIos
import com.mahdiwafy.keyvault.copy.CopyEventsSource
import com.mahdiwafy.keyvault.copy.DateFormatterApple
import com.mahdiwafy.keyvault.copy.DirsServiceIos
import com.mahdiwafy.keyvault.copy.FileServiceApple
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppBuildDateImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppBuildRefImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetPurchasedImpl
import com.mahdiwafy.keyvault.copy.GetBarcodeImageIos
import com.mahdiwafy.keyvault.copy.NumberFormatterApple
import com.mahdiwafy.keyvault.copy.PowerServiceIos
import com.mahdiwafy.keyvault.copy.ReviewServiceIos
import com.mahdiwafy.keyvault.core.session.usecase.BiometricKeyRepositoryApple
import com.mahdiwafy.keyvault.core.session.usecase.BiometricStatusUseCaseApple
import com.mahdiwafy.keyvault.core.session.usecase.DatabaseSqlManagerInFileApple
import com.mahdiwafy.keyvault.crypto.NativeGpgKeyExpirationService
import com.mahdiwafy.keyvault.crypto.NativeGpgKeyGenerator
import com.mahdiwafy.keyvault.crypto.NativeGpgKeyImportService
import com.mahdiwafy.keyvault.crypto.NativeGpgOpenPgpVerifier
import com.mahdiwafy.keyvault.dataexposed.DatabaseExposed
import com.mahdiwafy.keyvault.di.ApplePlatformServicesModule
import com.mahdiwafy.keyvault.di.NativeCryptoServicesModule
import com.mahdiwafy.keyvault.feature.barcodetype.GetBarcodeImage
import com.mahdiwafy.keyvault.platform.AppleBiometricKeychain
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.AppleStorageDirectories
import com.mahdiwafy.keyvault.util.io.resolve
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientFactory
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientFactoryApple
import io.ktor.client.HttpClient
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.koin.core.qualifier.named
import org.koin.dsl.module

internal class IosPlatformModule {
    val module = module {
        includes(NativeCryptoServicesModule().module)
        includes(AppleBackupModule().module)
        includes(ApplePlatformServicesModule().module)
        single { PlatformLinkInfoExtractorRegistry(emptyList()) }
        single { PlatformLogSinkRegistry(listOf(get<LogRepositoryKotlin>())) }
        single { WorkerRegistry(emptyList()) }

        single<ClipboardService> {
            ClipboardServiceIos(
                getClipboardAutoClear = get(),
                windowCoroutineScope = get(),
            )
        }
        single<CopyEventsSource> {
            IosNoOpCopyEventsSource
        }
        single<GetLocale> {
            GetLocaleImpl(
                settingsReadRepository = get(),
            )
        }
        single<PutLocale> {
            PutLocaleImpl(
                settingsReadWriteRepository = get(),
            )
        }
        factory<CoroutineDispatcher>(qualifier = named<DatabaseDispatcher>()) {
            Dispatchers.IO
        }
        factory<CoroutineContext>(qualifier = named<DatabaseDispatcher>()) {
            Dispatchers.IO
        }
        single<ClearData> {
            val directories = get<AppleStorageDirectories>()
            ClearDataApple(
                directories = { listOf(directories.data.path, directories.cache) },
                fingerprintRepository = get(),
                getStore = get<AppleKeyValueStoreFactory>()::getJson,
            )
        }
        single<BitwardenHttpClientFactory> { BitwardenHttpClientFactoryApple(get()) }
        single<HttpClient> {
            appleHttpClient(
                json = get(),
                userAgent = KeyVaultHttpUserAgent.Bitwarden,
            )
        }
        single<HttpClient>(qualifier = named("curl")) {
            appleHttpClient(
                json = get(),
                userAgent = KeyVaultHttpUserAgent.Curl,
            )
        }
        single {
            // Only direct distribution grants premium without a purchase.
            FlavorConfig(isFreeAsBeer = appleIsFreeDistribution())
        }
        single {
            // iOS apps install only through a store.
            AppDistribution(isStore = true)
        }
        single<LeContext> {
            LeContext()
        }
        single<FileService> {
            FileServiceApple()
        }
        single<DirsService> {
            DirsServiceIos
        }
        single<TextService> {
            TextServiceImpl(
                fileService = get(),
            )
        }
        single { KeychainRepositoryApple() }
        single<KeychainRepository> { get<KeychainRepositoryApple>() }
        single<AppleBiometricKeychain> { get<KeychainRepositoryApple>() }
        single<CacheDirProvider> {
            CacheDirProviderApple(directories = get())
        }
        single<DownloadRepository> {
            DownloadRepositoryInMemory()
        }
        single<DownloadFileStore> {
            DownloadFileStoreApple(directories = get())
        }
        single<DownloadBackgroundScheduler> {
            DownloadBackgroundSchedulerNoOp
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
        single<AutofillService> {
            AutofillServiceIos
        }
        single<PowerService> {
            PowerServiceIos
        }
        single<ReviewService> {
            ReviewServiceIos
        }
        single<GetBarcodeImage> {
            GetBarcodeImageIos
        }
        single<CleanUpAttachment> {
            CleanUpAttachmentIos
        }
        single<GoogleTokenSource> { appleGoogleTokenSource() }
        single<CheckWebDavConnection> {
            CheckWebDavConnectionImpl(
                clientFactory = get(),
            )
        }
        single<LogRepositoryKotlin> {
            LogRepositoryKotlin()
        }
        single<Base64Service> {
            Base64ServiceImpl()
        }
        single<Base32Service> {
            Base32ServiceImpl()
        }
        single<SubscriptionService> {
            SubscriptionServiceApple(
                context = get(),
                windowCoroutineScope = get(),
                cryptoGenerator = get(),
            )
        }
        factory<LicenseClaimSource> {
            get<SubscriptionService>() as SubscriptionServiceApple
        }
        single<LicenseSignatureVerifier> {
            EcdsaP256LicenseSignatureVerifier()
        }
        single<GpgKeyGenerator> {
            NativeGpgKeyGenerator
        }
        single<GpgKeyExpirationService> {
            NativeGpgKeyExpirationService
        }
        single<GpgKeyImportService> {
            NativeGpgKeyImportService
        }
        single<GpgOpenPgpVerifier> {
            NativeGpgOpenPgpVerifier
        }
        single<ExecuteCommand> {
            ExecuteCommandImpl()
        }
        single<GetPurchased> {
            GetPurchasedImpl(
                config = get(),
                storePurchased = get<SubscriptionService>().appleStorePurchased(),
                getLicensePremium = get(),
                getDebugPremium = get(),
                getCachePremium = get(),
                putCachePremium = get(),
                windowCoroutineScope = get(),
            )
        }
        single<NumberFormatter> {
            NumberFormatterApple()
        }
        single<DateFormatter> {
            DateFormatterApple(
                context = get(),
            )
        }
        single<BiometricStatusUseCase> {
            BiometricStatusUseCaseApple(
                base64Service = get(),
                cryptoGenerator = get(),
                biometricKeychain = get(),
            )
        }
        single<BiometricKeyRepository> {
            BiometricKeyRepositoryApple(
                keychainRepository = get(),
            )
        }
        single<Fido2UnlockAvailability> {
            Fido2UnlockAvailability { false }
        }
        single<YubiKeyUnlockAvailability> {
            YubiKeyUnlockAvailability { false }
        }

        single<RunBackupNow> {
            RunBackupNowImpl(
                backupRunService = get(),
            )
        }

        single<UpgradeBackupEncryption> {
            UpgradeBackupEncryptionImpl(
                backupRunService = get(),
            )
        }
        single<TestBackupLocation> {
            TestBackupLocationImpl(
                backupObjectStoreFactory = get(),
            )
        }
        single<BackupSchedulerWorker> {
            BackupSchedulerWorker(
                sessionReadRepository = get(),
                backupRunService = get(),
                getBackupConfigRepository = get(),
            )
        }
        single<SshAgentStatusService> {
            SshAgentStatusServiceImpl()
        }
        single<GpgAgentStatusService> {
            GpgAgentStatusServiceImpl()
        }

        single<GetAppBuildDate> {
            GetAppBuildDateImpl(
                formatter = get(),
            )
        }
        single<GetAppBuildRef> {
            GetAppBuildRefImpl()
        }

        // One live store per file, shared by the repositories and by erasure so a
        // ClearData run resets the preferences already held in memory.
        single { AppleKeyValueStoreFactory(get(), get<AppleStorageDirectories>().data) }
        single<KeyValueStoreFactory> { get<AppleKeyValueStoreFactory>() }
        single<AndroidIpcRegistrationService> { AndroidIpcRegistrationServiceNone }
        single<ExposedDatabaseManager> {
            val sqlManager = DatabaseSqlManagerInFileApple<DatabaseExposed>(
                directory = get<AppleStorageDirectories>().data.path.resolve("exposed"),
                fileName = "database_exposed.sqlite",
                onCreate = { _: DatabaseExposed ->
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
    }
}

private object IosNoOpCopyEventsSource : CopyEventsSource {
    override val copyEvents: Flow<Unit> = emptyFlow()
}
