package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.AppWorker
import com.mahdiwafy.keyvault.common.AppWorkerIm
import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.app.parser.AndroidAppFDroidParser
import com.mahdiwafy.keyvault.common.service.app.parser.AndroidAppGooglePlayParser
import com.mahdiwafy.keyvault.common.service.app.parser.IosAppAppStoreParser
import com.mahdiwafy.keyvault.common.service.credentialexchange.CxfImportService
import com.mahdiwafy.keyvault.common.service.credentialexchange.impl.CxfImportServiceImpl
import com.mahdiwafy.keyvault.common.service.deeplink.DeeplinkService
import com.mahdiwafy.keyvault.common.service.deeplink.impl.DeeplinkServiceImpl
import com.mahdiwafy.keyvault.common.service.extract.LinkInfoExtractorRegistry
import com.mahdiwafy.keyvault.common.service.extract.PlatformLinkInfoExtractorRegistry
import com.mahdiwafy.keyvault.common.service.extract.impl.LinkInfoExtractorExecute
import com.mahdiwafy.keyvault.common.service.extract.impl.LinkInfoPlatformExtractor
import com.mahdiwafy.keyvault.common.service.gpmprivapps.PrivilegedAppsService
import com.mahdiwafy.keyvault.common.service.gpmprivapps.impl.PrivilegedAppsServiceImpl
import com.mahdiwafy.keyvault.common.service.http.proxy.NetworkProxyDnsTxtResolver
import com.mahdiwafy.keyvault.common.service.http.proxy.NetworkProxyState
import com.mahdiwafy.keyvault.common.service.justdeleteme.JustDeleteMeService
import com.mahdiwafy.keyvault.common.service.justdeleteme.impl.JustDeleteMeServiceImpl
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.service.localizationcontributors.LocalizationContributorsService
import com.mahdiwafy.keyvault.common.service.localizationcontributors.impl.LocalizationContributorsServiceImpl
import com.mahdiwafy.keyvault.common.service.passkey.PassKeyService
import com.mahdiwafy.keyvault.common.service.passkey.impl.PassKeyServiceImpl
import com.mahdiwafy.keyvault.common.service.pendinghistory.PendingUsageHistoryQueue
import com.mahdiwafy.keyvault.common.service.pendinghistory.PendingUsageHistoryQueueImpl
import com.mahdiwafy.keyvault.common.service.release.AppReleaseRepository
import com.mahdiwafy.keyvault.common.service.release.AppUpdateWorker
import com.mahdiwafy.keyvault.common.service.release.impl.AppReleaseRepositoryImpl
import com.mahdiwafy.keyvault.common.service.release.impl.AppUpdateWorkerImpl
import com.mahdiwafy.keyvault.common.service.release.impl.createAppUpdateNotification
import com.mahdiwafy.keyvault.common.service.review.ReviewLog
import com.mahdiwafy.keyvault.common.service.review.impl.ReviewLogImpl
import com.mahdiwafy.keyvault.common.service.similarity.SimilarityService
import com.mahdiwafy.keyvault.common.service.similarity.impl.SimilarityServiceImpl
import com.mahdiwafy.keyvault.common.service.tld.TldService
import com.mahdiwafy.keyvault.common.service.tld.impl.TldServiceImpl
import com.mahdiwafy.keyvault.common.service.twofa.TwoFaService
import com.mahdiwafy.keyvault.common.service.twofa.impl.TwoFaServiceImpl
import com.mahdiwafy.keyvault.common.shouldLaunchPendingUsageHistoryFlush
import com.mahdiwafy.keyvault.common.usecase.BlockedUrlCheck
import com.mahdiwafy.keyvault.common.usecase.CipherUnsecureUrlCheck
import com.mahdiwafy.keyvault.common.usecase.CipherUrlBroadCheck
import com.mahdiwafy.keyvault.common.usecase.CipherUrlCheck
import com.mahdiwafy.keyvault.common.usecase.CipherUrlDuplicateCheck
import com.mahdiwafy.keyvault.common.usecase.DeviceEncryptionKeyUseCase
import com.mahdiwafy.keyvault.common.usecase.DeviceIdUseCase
import com.mahdiwafy.keyvault.common.usecase.DismissNotificationsByChannel
import com.mahdiwafy.keyvault.common.usecase.PasskeyTargetCheck
import com.mahdiwafy.keyvault.common.usecase.RequestAppReview
import com.mahdiwafy.keyvault.common.usecase.SearchGpgPublicKey
import com.mahdiwafy.keyvault.common.usecase.ShowNotification
import com.mahdiwafy.keyvault.common.usecase.UnlockUseCase
import com.mahdiwafy.keyvault.common.usecase.UpdateVersionLog
import com.mahdiwafy.keyvault.common.usecase.WatchtowerSyncer
import com.mahdiwafy.keyvault.common.usecase.impl.DismissNotificationsByChannelImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PasskeyTargetCheckImpl
import com.mahdiwafy.keyvault.common.usecase.impl.RequestAppReviewImpl
import com.mahdiwafy.keyvault.common.usecase.impl.SearchGpgPublicKeyImpl
import com.mahdiwafy.keyvault.common.usecase.impl.ShowNotificationImpl
import com.mahdiwafy.keyvault.common.usecase.impl.UnlockUseCaseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.UpdateVersionLogImpl
import com.mahdiwafy.keyvault.common.usecase.impl.WatchtowerSyncerImpl
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.BlockedUrlCheckImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherUnsecureUrlCheckImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherUrlBroadCheckImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherUrlCheckImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.CipherUrlDuplicateCheckImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.DiscoverBitwardenServer
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.DiscoverBitwardenServerImpl
import com.mahdiwafy.keyvault.util.dns.DnsTxtResolver
import com.mahdiwafy.keyvault.util.dns.createDnsTxtResolver
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single

internal class ApplicationIntegrationsModule {
    val module = module {
        includes(ApplicationTemporaryStorageModule().module)

        single {
            UnlockUseCaseImpl(
                sessionFactory = get(),
                vaultDatabaseSessionAccess = get(),
                biometricStatusUseCase = get(),
                biometricKeyRepository = get(),
                getVaultSession = get(),
                putVaultSession = get(),
                disableBiometric = get(),
                logRepository = get(),
                keyReadWriteRepository = get(),
                sessionMetadataReadWriteRepository = get(),
                getBiometricRequireConfirmation = get(),
                getBiometricRemainingDuration = get(),
                biometricKeyEncryptUseCase = get(),
                decryptBiometricKeyUseCase = get(),
                authConfirmMasterKeyUseCase = get(),
                generateMasterHashUseCase = get(),
                authGenerateMasterKeyUseCase = get(),
                rewrapMasterKeyUseCase = get(),
                cryptoGenerator = get(),
                cipherEncryptor = get(),
                desktopAutoUnlock = getOrNull(),
                yubiKeyUnlockAvailability = get(),
                fido2UnlockAvailability = get(),
                fido2UnlockService = get(),
                base64Service = get(),
                pinUnlockService = get(),
            )
        } bind UnlockUseCase::class

        single<SearchGpgPublicKeyImpl>() bind SearchGpgPublicKey::class

        single<PasskeyTargetCheckImpl>() bind PasskeyTargetCheck::class

        single<BlockedUrlCheckImpl>() bind BlockedUrlCheck::class

        single<CipherUrlCheckImpl>() bind CipherUrlCheck::class

        single<CipherUrlDuplicateCheckImpl>() bind CipherUrlDuplicateCheck::class

        single<CipherUrlBroadCheckImpl>() bind CipherUrlBroadCheck::class

        single<UpdateVersionLogImpl>() bind UpdateVersionLog::class

        single<ShowNotificationImpl>() bind ShowNotification::class

        single<DismissNotificationsByChannelImpl>() bind DismissNotificationsByChannel::class

        single<AppWorker>(qualifier = named(AppWorker.Feature.SYNC)) {
            AppWorkerIm(
                getVaultSession = get(),
                appWorkerSessionAccess = get(),
                pendingUsageHistorySessionAccess = get(),
                updateVersionLog = get(),
                temporaryArtifactMaintenance = get(),
                appUpdateWorker = get(),
                pendingUsageHistoryEnabled = shouldLaunchPendingUsageHistoryFlush(CurrentPlatform),
            )
        }

        single<AppReleaseRepository> {
            AppReleaseRepositoryImpl(
                httpClient = get(qualifier = named("curl")),
                json = get(),
            )
        }

        single<AppUpdateWorker> {
            val context = get<LeContext>()
            AppUpdateWorkerImpl(
                getAppUpdateLevel = get(),
                getAppUpdate = get(),
                settingsReadWriteRepository = get(),
                appReleaseRepository = get(),
                showNotification = get(),
                logRepository = get(),
                notificationFactory = { update ->
                    createAppUpdateNotification(update, context)
                },
            )
        }

        single<WatchtowerSyncerImpl>() bind WatchtowerSyncer::class

        single<RequestAppReviewImpl>() bind RequestAppReview::class

        single<ReviewLog> {
            ReviewLogImpl(
                store = get<KeyValueStoreFactory>().get(Files.REVIEW),
            )
        }

        single<DeeplinkServiceImpl>() bind DeeplinkService::class

        single<CipherUnsecureUrlCheckImpl>() bind CipherUnsecureUrlCheck::class

        single<AndroidAppGooglePlayParser> {
            AndroidAppGooglePlayParser(
                httpClient = get(qualifier = named("curl")),
                json = get(),
            )
        }

        single<AndroidAppFDroidParser> {
            AndroidAppFDroidParser(
                httpClient = get(qualifier = named("curl")),
            )
        }

        single<IosAppAppStoreParser> {
            IosAppAppStoreParser(
                httpClient = get(qualifier = named("curl")),
                json = get(),
            )
        }

        single<CxfImportService> {
            CxfImportServiceImpl(
                passkeyCrypto = get(),
                sshKeyImportService = get(),
            )
        }

        single<TwoFaServiceImpl>() bind TwoFaService::class

        single<PassKeyServiceImpl>() bind PassKeyService::class

        single<JustDeleteMeServiceImpl>() bind JustDeleteMeService::class

        single<LocalizationContributorsServiceImpl>() bind LocalizationContributorsService::class

        single<PrivilegedAppsServiceImpl>() bind PrivilegedAppsService::class

        single<TldServiceImpl>() bind TldService::class

        single<DnsTxtResolver> {
            val resolver = createDnsTxtResolver()
            // Only the platforms that apply the network proxy setting bind its state.
            getOrNull<NetworkProxyState>()
                ?.let { state -> NetworkProxyDnsTxtResolver(resolver, state) }
                ?: resolver
        }

        single<DiscoverBitwardenServerImpl>() bind DiscoverBitwardenServer::class

        single<LinkInfoPlatformExtractor>()

        single<LinkInfoExtractorExecute>()

        single<LinkInfoExtractorRegistry> {
            LinkInfoExtractorRegistry(
                listOf(get<LinkInfoPlatformExtractor>(), get<LinkInfoExtractorExecute>()) +
                get<PlatformLinkInfoExtractorRegistry>().values,
            )
        }

        single<SimilarityServiceImpl>() bind SimilarityService::class

        single<DeviceIdUseCase>()

        single<DeviceEncryptionKeyUseCase>()

        single<PendingUsageHistoryQueue> {
            PendingUsageHistoryQueueImpl(
                databaseManager = get(),
                settingsRepository = get(),
                json = get(),
                dispatcher = databaseDispatcher(),
                logRepository = get(),
            )
        }
    }
}
