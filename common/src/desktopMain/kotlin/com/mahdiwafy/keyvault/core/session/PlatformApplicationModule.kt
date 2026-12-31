package com.mahdiwafy.keyvault.core.session

import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentDirProvider
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentDirProviderDesktop
import com.mahdiwafy.keyvault.common.service.backup.GoogleDriveBackupObjectStoreFactory
import com.mahdiwafy.keyvault.platform.isPortable
import com.mahdiwafy.keyvault.util.fido2.NativeFido2Client

import com.mahdiwafy.keyvault.common.usecase.Fido2UnlockAvailability

import arrow.core.partially1
import com.mahdiwafy.keyvault.autotype.biometricsIsSupported
import com.mahdiwafy.keyvault.common.PlatformTemporaryArtifactRootRegistry
import com.mahdiwafy.keyvault.common.TemporaryArtifactRoot
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.io.parallel
import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.model.Premium
import com.mahdiwafy.keyvault.common.model.Product
import com.mahdiwafy.keyvault.common.model.RichResult
import com.mahdiwafy.keyvault.common.model.Subscription
import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationService
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationServiceNone
import com.mahdiwafy.keyvault.common.service.autofill.AutofillService
import com.mahdiwafy.keyvault.common.service.autofill.AutofillServiceStatus
import com.mahdiwafy.keyvault.common.service.backup.BackupLocalObjectStoreFactoryTag
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.BackupSchedulerWorker
import com.mahdiwafy.keyvault.common.service.backup.LocalFolderBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.SelectableBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.S3BackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.WebDavBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.biometrics.BiometricKeyRepository
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleTokenSource
import com.mahdiwafy.keyvault.common.service.googledrive.desktopGoogleTokenSource
import com.mahdiwafy.keyvault.common.service.http.StorageHttpClient
import com.mahdiwafy.keyvault.common.service.webdav.KtorWebDavClientFactory
import com.mahdiwafy.keyvault.common.service.webdav.WebDavClientFactory
import com.mahdiwafy.keyvault.common.service.secretscan.PlaintextSecretScanner
import com.mahdiwafy.keyvault.common.service.secretscan.impl.PlaintextSecretScannerImpl
import com.mahdiwafy.keyvault.common.service.sshagent.bookmarks.SshBookmarksConfigSyncer
import com.mahdiwafy.keyvault.common.service.sshagent.bookmarks.SshBookmarksConfigStore
import com.mahdiwafy.keyvault.common.service.sshagent.bookmarks.impl.SshBookmarksConfigStoreImpl
import com.mahdiwafy.keyvault.common.service.clipboard.ClipboardService
import com.mahdiwafy.keyvault.common.service.connectivity.ConnectivityService
import com.mahdiwafy.keyvault.common.service.database.exposed.ExposedDatabaseManager
import com.mahdiwafy.keyvault.common.service.database.exposed.ExposedDatabaseManagerImpl
import com.mahdiwafy.keyvault.common.service.directorywatcher.FileWatcherService
import com.mahdiwafy.keyvault.common.service.dirs.DirsService
import com.mahdiwafy.keyvault.common.service.download.CacheDirProvider
import com.mahdiwafy.keyvault.common.service.download.DownloadManager
import com.mahdiwafy.keyvault.common.service.download.DownloadManagerImpl
import com.mahdiwafy.keyvault.common.service.download.DownloadRepository
import com.mahdiwafy.keyvault.common.service.download.DownloadRepositoryInMemory
import com.mahdiwafy.keyvault.common.service.download.scheduler.DownloadBackgroundScheduler
import com.mahdiwafy.keyvault.common.service.download.scheduler.DownloadBackgroundSchedulerNoOp
import com.mahdiwafy.keyvault.common.service.download.store.DownloadFileStore
import com.mahdiwafy.keyvault.common.service.download.store.DownloadFileStoreDesktop
import com.mahdiwafy.keyvault.common.service.extract.PlatformLinkInfoExtractorRegistry
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.service.file.FileServiceImpl
import com.mahdiwafy.keyvault.common.service.flavor.AppDistribution
import com.mahdiwafy.keyvault.common.service.flavor.FlavorConfig
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgAgentStatusService
import com.mahdiwafy.keyvault.common.service.gpgagent.impl.GpgAgentStatusServiceImpl
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStore
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.service.keyvalue.impl.FileJsonKeyValueStoreStore
import com.mahdiwafy.keyvault.common.service.keyvalue.impl.JsonKeyValueStore
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.logging.PlatformLogSinkRegistry
import com.mahdiwafy.keyvault.common.service.logging.kotlin.LogRepositoryKotlin
import com.mahdiwafy.keyvault.common.service.passkey.WindowsPasskeyModule
import com.mahdiwafy.keyvault.common.service.passkey.WindowsPasskeyService
import com.mahdiwafy.keyvault.common.service.permission.PermissionService
import com.mahdiwafy.keyvault.common.service.power.PowerService
import com.mahdiwafy.keyvault.common.service.review.ReviewService
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentStatusService
import com.mahdiwafy.keyvault.common.service.sshagent.impl.SshAgentStatusServiceImpl
import com.mahdiwafy.keyvault.common.service.startup.LaunchAtLoginClearDataHook
import com.mahdiwafy.keyvault.common.service.startup.LaunchAtLoginService
import com.mahdiwafy.keyvault.common.service.subscription.SubscriptionService
import com.mahdiwafy.keyvault.common.service.text.TextService
import com.mahdiwafy.keyvault.common.service.text.impl.TextServiceImpl
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.CleanUpAttachment
import com.mahdiwafy.keyvault.common.usecase.ClearData
import com.mahdiwafy.keyvault.common.usecase.ClearDataHook
import com.mahdiwafy.keyvault.common.usecase.ClearDataHookRegistry
import com.mahdiwafy.keyvault.feature.barcodetype.GetBarcodeImage
import com.mahdiwafy.keyvault.common.usecase.GetLocale
import com.mahdiwafy.keyvault.common.usecase.GetPurchased
import com.mahdiwafy.keyvault.common.usecase.PutLocale
import com.mahdiwafy.keyvault.common.usecase.WatchtowerSyncer
import com.mahdiwafy.keyvault.util.yubikey.NativeYubiKeyClient
import com.mahdiwafy.keyvault.common.usecase.DesktopAutoUnlock
import com.mahdiwafy.keyvault.common.usecase.YubiKeyUnlockAvailability
import com.mahdiwafy.keyvault.common.usecase.impl.GetLocaleImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetPurchasedImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutLocaleImpl
import com.mahdiwafy.keyvault.common.worker.WorkerRegistry
import com.mahdiwafy.keyvault.common.worker.Wrker
import com.mahdiwafy.keyvault.copy.ClipboardServiceJvm
import com.mahdiwafy.keyvault.feature.browser.BrowserConnectorModule
import com.mahdiwafy.keyvault.copy.ConnectivityServiceJvm
import com.mahdiwafy.keyvault.copy.DataDirectory
import com.mahdiwafy.keyvault.copy.DesktopKeyValueStoreFactory
import com.mahdiwafy.keyvault.copy.FileWatcherServiceJvm
import com.mahdiwafy.keyvault.copy.GetBarcodeImageJvm
import com.mahdiwafy.keyvault.copy.PermissionServiceJvm
import com.mahdiwafy.keyvault.copy.PowerServiceJvm
import com.mahdiwafy.keyvault.copy.ReviewServiceJvm
import com.mahdiwafy.keyvault.copy.atomicDataDirectory
import com.mahdiwafy.keyvault.core.store.DatabaseSqlManagerInFileJvm
import com.mahdiwafy.keyvault.dataexposed.DatabaseExposed
import com.mahdiwafy.keyvault.di.ApplicationBrowserExtensionModule
import com.mahdiwafy.keyvault.di.GlobalModuleJvm
import com.mahdiwafy.keyvault.feature.biometric.BiometricKeyRepositoryDesktop
import com.mahdiwafy.keyvault.feature.biometric.BiometricPromptHost
import com.mahdiwafy.keyvault.feature.biometric.BiometricPromptHostKeychain
import com.mahdiwafy.keyvault.feature.biometric.BiometricPromptHostLinux
import com.mahdiwafy.keyvault.feature.biometric.BiometricPromptHostWindowsHello
import com.mahdiwafy.keyvault.feature.navigation.NavigationModule
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.LocalPath
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadDirProvider
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadDirProviderDesktop
import com.mahdiwafy.keyvault.util.io.atomic.AtomicPathComponent
import com.mahdiwafy.keyvault.util.io.resolve
import com.mahdiwafy.keyvault.util.networkcost.DesktopNetworkCostMonitor
import com.mahdiwafy.keyvault.util.networkcost.NetworkCostMonitor
import com.mahdiwafy.keyvault.util.traverse
import java.io.File
import java.nio.file.Path
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single

class BiometricStatusUseCaseImpl(
    private val promptHost: BiometricPromptHost,
) : BiometricStatusUseCase {

    override fun invoke(): Flow<BiometricStatus> = flow {
        // Only the platforms that have a biometric backend
        // get to probe the native library.
        val hasBiometrics = !isPortable && when (CurrentPlatform) {
            is Platform.Desktop.MacOS,
            is Platform.Desktop.Windows,
            is Platform.Desktop.Linux,
                -> biometricsIsSupported()

            else -> false
        }
        val event = if (hasBiometrics) {
            BiometricStatus.Available(
                createCipher = promptHost::createCipher,
            )
        } else {
            BiometricStatus.Unavailable
        }
        emit(event)
    }
}

class CleanUpAttachmentImpl : CleanUpAttachment {
    override fun invoke(): IO<Int> = kotlin.run {
        val msg = "Attachment cleanup is not supported on desktop."
        ioRaise(RuntimeException(msg))
    }
}

class AutofillServiceAndroid : AutofillService {
    override fun status(): Flow<AutofillServiceStatus> = emptyFlow()
}

class SubscriptionServiceAndroid : SubscriptionService {
    override fun purchased(): Flow<RichResult<Boolean>> = flowOf(RichResult.Success(true))

    override fun subscriptions(): Flow<List<Subscription>?> = flowOf(null)

    override fun products(): Flow<List<Product>?> = flowOf(null)
}

class ClearDataAndroid(
    private val logRepository: LogRepository,
    private val dataDirectory: DataDirectory,
    private val hooks: ClearDataHookRegistry,
) : ClearData {
    companion object {
        private const val TAG = "ClearData"
    }

    override fun invoke(): IO<Unit> = ioEffect {
        hooks.values.forEach { it.beforeClearData() }
        val ios = listOf(
            dataDirectory.data().flatMap(::delete.partially1("data")),
            dataDirectory.cache().flatMap(::delete.partially1("cache")),
            dataDirectory.config().flatMap(::delete.partially1("config")),
        )
        ios
            .parallel()
            .bind()
    }

    private fun delete(
        tag: String,
        path: String,
    ): IO<Unit> = ioEffect(Dispatchers.IO) {
        val filesToDelete = File(path)
            .traverse()
            .map { file ->
                val deleted = file.delete()
                if (!deleted) {
                    file.deleteOnExit()
                }
                file to deleted
            }
            .toList()

        val allCount = filesToDelete.size
        val deletedCount = filesToDelete.count { it.second }
        if (allCount == deletedCount) {
            // Also delete directories.
            File(path).deleteRecursively()
        }

        logRepository.post(
            tag = TAG,
            message = "Deleted '$tag' directory: $deletedCount deleted files, " +
                "${allCount - deletedCount} to delete on exit.",
            level = com.mahdiwafy.keyvault.common.service.logging.LogLevel.INFO,
        )
    }
}

class CacheDirProviderJvm(
    private val dataDirectory: DataDirectory,
) : CacheDirProvider {

    override suspend fun get(): LocalPath {
        val path = dataDirectory.cache().bind()
        return LocalPath(path)
    }

    override fun getBlocking(): LocalPath {
        val path = dataDirectory.cacheBlocking()
        return LocalPath(path)
    }
}

class PlatformApplicationModule {
    val module = module {
        includes(GlobalModuleJvm().module)
        includes(WindowsPasskeyModule().module)
        includes(BrowserConnectorModule().module)
        includes(ApplicationBrowserExtensionModule().module)
        single { PlatformLinkInfoExtractorRegistry(emptyList()) }
        single { PlatformLogSinkRegistry(listOf(get<LogRepositoryKotlin>())) }
        single {
            WorkerRegistry(
                buildList {
                    add(get<BackupSchedulerWorker>())
                    add(get<WatchtowerSyncer>())
                    // Even a disabled agent clears generated files under the user's home.
                    if (!isPortable) add(get<SshBookmarksConfigSyncer>())
                },
            )
        }
        single<SshBookmarksConfigSyncer>()
        single {
            ClearDataHookRegistry(
                buildList<ClearDataHook> {
                    if (!isPortable) {
                        // A refused removal aborts the erase before anything is torn down.
                        add(LaunchAtLoginClearDataHook(get<LaunchAtLoginService>()))
                        if (CurrentPlatform is Platform.Desktop.Windows) add(get<WindowsPasskeyService>())
                        add(get<SshBookmarksConfigStoreImpl>())
                    }
                },
            )
        }
        single<SshBookmarksConfigStoreImpl> {
            SshBookmarksConfigStoreImpl.ofPlatform(CurrentPlatform)
        } bind SshBookmarksConfigStore::class
        single<PlaintextSecretScanner> {
            PlaintextSecretScannerImpl(
                sshKeyImportService = get(),
                environmentMounts = get(),
                cryptoGenerator = get(),
                platform = CurrentPlatform,
                homeDir = Path.of(System.getProperty("user.home")),
            )
        }
        single {
            val dataDirectory: DataDirectory = get()
            PlatformTemporaryArtifactRootRegistry(
                listOf(
                    TemporaryArtifactRoot(
                        label = "desktop-data",
                        provideDirectory = {
                            LocalPath(dataDirectory.dataBlocking())
                        },
                    ),
                    TemporaryArtifactRoot(
                        label = "desktop-downloads",
                        provideDirectory = {
                            LocalPath(dataDirectory.downloadsBlocking())
                        },
                    ),
                ),
            )
        }

        factory<LeContext> {
            LeContext()
        }
        single<AndroidIpcRegistrationService> {
            AndroidIpcRegistrationServiceNone
        }
        single<GoogleTokenSource> {
            desktopGoogleTokenSource()
        }
        single<BackupObjectStoreFactory>(qualifier = named(BackupLocalObjectStoreFactoryTag)) {
            LocalFolderBackupObjectStoreFactory()
        }
        single<BackupObjectStoreFactory> {
            SelectableBackupObjectStoreFactory(
                localFactory = get(qualifier = named(BackupLocalObjectStoreFactoryTag)),
                webDavFactory = WebDavBackupObjectStoreFactory(
                    // Repository identity checks must bypass HTTP caches and redirects.
                    webDavClientFactory = if (isPortable) {
                        KtorWebDavClientFactory(get<StorageHttpClient>().client, get())
                    } else {
                        get<WebDavClientFactory>()
                    },
                ),
                s3Factory = get<S3BackupObjectStoreFactory>(),
                googleDriveFactory = get<GoogleDriveBackupObjectStoreFactory>(),
            )
        }
        single {
            FlavorConfig(
                isFreeAsBeer = false,
            )
        }
        single {
            // The Microsoft Store package sets the property,
            // see the MSIX tasks of the desktop app.
            AppDistribution(
                isStore = System.getProperty("keyvault.distribution") == "msix-store",
            )
        }
        single<BiometricStatusUseCase> {
            BiometricStatusUseCaseImpl(
                promptHost = get(),
            )
        }
        single<BiometricKeyRepository> {
            BiometricKeyRepositoryDesktop(
                keychainRepository = get(),
            )
        }
        single<BiometricPromptHost> {
            when (CurrentPlatform) {
                is Platform.Desktop.Windows -> BiometricPromptHostWindowsHello(
                    cryptoGenerator = get(),
                )
                is Platform.Desktop.Linux -> BiometricPromptHostLinux()
                else -> BiometricPromptHostKeychain(
                    base64Service = get(),
                    cryptoGenerator = get(),
                    keychainRepository = get(),
                )
            }
        }
        single<Fido2UnlockAvailability> {
            Fido2UnlockAvailability { NativeFido2Client().isSupported }
        }
        single<YubiKeyUnlockAvailability> {
            YubiKeyUnlockAvailability { NativeYubiKeyClient().isSupported }
        }
        single<DesktopAutoUnlock> {
            DesktopAutoUnlock(get(), NativeYubiKeyClient(), NativeFido2Client()::hasSingleUsbKey)
        }
        single<GetBarcodeImage> {
            GetBarcodeImageJvm()
        }
        single<PermissionService> {
            PermissionServiceJvm()
        }
        single<CacheDirProvider> {
            CacheDirProviderJvm(
                dataDirectory = get(),
            )
        }
        single<PendingUploadDirProvider> {
            PendingUploadDirProviderDesktop(
                dataDirectory = get(),
            )
        }
        single<OfflineAttachmentDirProvider> {
            OfflineAttachmentDirProviderDesktop(
                dataDirectory = get(),
            )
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
        single<GetPurchased> {
            GetPurchasedImpl(
                config = get(),
                // Desktop has no store; licenses are bought on the website.
                storePurchased = emptyFlow(),
                getLicensePremium = get(),
                getDebugPremium = get(),
                getCachePremium = get(),
                putCachePremium = get(),
                windowCoroutineScope = get(),
                // Desktop builds unlock premium features without a license.
                // KeyVault Unlocked: report PURCHASED, not INCLUDED, so the
                // gates that match PURCHASED exactly (relay pairing) open too.
                withoutPurchase = Premium.PURCHASED,
            )
        }

        single<CleanUpAttachment> {
            CleanUpAttachmentImpl()
        }

        single<DataDirectory> {
            DataDirectory()
        }
        single<DirsService> { get<DataDirectory>() }
        single<ClipboardService> {
            ClipboardServiceJvm(
                getClipboardAutoClear = get(),
                windowCoroutineScope = get(),
            )
        }
        single<ConnectivityService> {
            ConnectivityServiceJvm()
        }
        single<NetworkCostMonitor> {
            DesktopNetworkCostMonitor()
        }
        single<FileWatcherService> {
            FileWatcherServiceJvm()
        }
        single<PowerService> {
            PowerServiceJvm()
        }
        single<TextService> {
            TextServiceImpl(
                fileService = get(),
            )
        }
        single<FileService> {
            FileServiceImpl()
        }
        single<SshAgentStatusService> {
            SshAgentStatusServiceImpl()
        }
        single<GpgAgentStatusService> {
            GpgAgentStatusServiceImpl()
        }
        single<ReviewService> {
            ReviewServiceJvm()
        }
        single<BackupSchedulerWorker> {
            BackupSchedulerWorker(
                sessionReadRepository = get(),
                backupRunService = get(),
                getBackupConfigRepository = get(),
            )
        }
        single<DownloadFileStore> {
            DownloadFileStoreDesktop(
                dataDirectory = get(),
            )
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
        single<DownloadRepository> {
            DownloadRepositoryInMemory()
        }
        single<AutofillService> {
            AutofillServiceAndroid()
        }
        single<SubscriptionService> {
            SubscriptionServiceAndroid()
        }
        single<ClearData> {
            ClearDataAndroid(
                logRepository = get(),
                dataDirectory = get(),
                hooks = get(),
            )
        }
        single<KeyValueStoreFactory> { DesktopKeyValueStoreFactory(get(), get()) }
        single<ExposedDatabaseManager> {
            val dataDirectory: DataDirectory = get()
            val sqlManager = DatabaseSqlManagerInFileJvm<DatabaseExposed>(
                fileIo = dataDirectory
                    .data()
                    .effectMap {
                        File(it, "database_exposed.sqlite")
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
        single<LogRepositoryKotlin> {
            LogRepositoryKotlin()
        }
    }
}
