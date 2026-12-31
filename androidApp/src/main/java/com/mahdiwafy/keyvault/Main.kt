package com.mahdiwafy.keyvault

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import coil3.SingletonImageLoader
import com.mahdiwafy.keyvault.android.util.bindBlock
import com.mahdiwafy.keyvault.android.AndroidCapabilityWorkers
import com.mahdiwafy.keyvault.android.AndroidCredentialCapabilitiesModule
import com.mahdiwafy.keyvault.android.BaseApp
import com.mahdiwafy.keyvault.android.CredentialProviderPlatformConfig
import com.mahdiwafy.keyvault.android.LegacyAndroidCapabilitiesModule
import com.mahdiwafy.keyvault.android.PasskeysModule
import com.mahdiwafy.keyvault.android.PhoneCredentialProviderPlatformConfig
import com.mahdiwafy.keyvault.android.autofill.AutofillIndex
import com.mahdiwafy.keyvault.android.autofillkeyboard.AutofillKeyboardModule
import com.mahdiwafy.keyvault.android.downloader.worker.AttachmentDownloadAllWorker
import com.mahdiwafy.keyvault.android.installVaultKeepAlive
import com.mahdiwafy.keyvault.android.installVaultLock
import com.mahdiwafy.keyvault.android.installVaultPersistedSession
import com.mahdiwafy.keyvault.android.installWorkers
import com.mahdiwafy.keyvault.android.ipc.AndroidIpcModule
import com.mahdiwafy.keyvault.android.ipc.installAndroidIpcProviders
import com.mahdiwafy.keyvault.android.sharing.AndroidVaultShareModule
import com.mahdiwafy.keyvault.android.util.ShortcutIds
import com.mahdiwafy.keyvault.android.util.ShortcutInfo
import com.mahdiwafy.keyvault.android.worker.BackupWorker
import com.mahdiwafy.keyvault.billing.BillingManager
import com.mahdiwafy.keyvault.billing.BillingManagerImpl
import com.mahdiwafy.keyvault.common.di.ImageLoadingModule
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleTokenSource
import com.mahdiwafy.keyvault.feature.p2pwebrtc.WebRtcTransportFactory
import com.mahdiwafy.keyvault.provider.bitwarden.transport.MutualTlsSystemIdentities
import com.mahdiwafy.keyvault.provider.bitwarden.transport.MutualTlsSystemStore
import com.mahdiwafy.keyvault.provider.bitwarden.transport.MutualTlsSystemStoreAndroid
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultTransportFactory
import com.mahdiwafy.keyvault.common.di.setFromKoin
import com.mahdiwafy.keyvault.common.io.*
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationService
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationServiceNone
import com.mahdiwafy.keyvault.common.service.backup.AutomaticBackupPolicy
import com.mahdiwafy.keyvault.common.service.backup.automaticBackupScheduleStateFlow
import com.mahdiwafy.keyvault.common.service.download.DownloadRepository
import com.mahdiwafy.keyvault.common.service.filter.GetCipherFilters
import com.mahdiwafy.keyvault.common.service.flavor.AppDistribution
import com.mahdiwafy.keyvault.common.service.flavor.FlavorConfig
import com.mahdiwafy.keyvault.common.service.vault.SessionReadRepository
import com.mahdiwafy.keyvault.common.usecase.*
import com.mahdiwafy.keyvault.common.usecase.impl.CleanUpAttachmentImpl
import com.mahdiwafy.keyvault.common.worker.WorkerRegistry
import com.mahdiwafy.keyvault.core.session.AndroidLocaleModule
import com.mahdiwafy.keyvault.core.session.PlatformApplicationModule
import com.mahdiwafy.keyvault.core.session.usecase.PlatformVaultModule
import com.mahdiwafy.keyvault.di.GlobalModuleCommon
import com.mahdiwafy.keyvault.di.VaultModuleCommon
import com.mahdiwafy.keyvault.di.resolve
import com.mahdiwafy.keyvault.feature.auth.companion.CompanionAuthBridgeAndroid
import com.mahdiwafy.keyvault.feature.navigation.NavigationModule
import com.mahdiwafy.keyvault.feature.qr.ScanQrRouteFactory
import com.mahdiwafy.keyvault.feature.qr.ScanQrRouteFactoryAndroid
import com.mahdiwafy.keyvault.feature.passkeys.PasskeyHybridRouteFactory
import com.mahdiwafy.keyvault.feature.passkeyhybrid.AndroidPasskeyHybridRouteFactory
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import java.util.*
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.koin.dsl.binds
import org.koin.dsl.koinApplication
import org.koin.dsl.module

internal fun createPhoneKoinApplication(
    application: () -> android.app.Application,
    sdkInt: Int = Build.VERSION.SDK_INT,
): org.koin.core.KoinApplication {
    val applicationModule = PhoneApplicationModule(application)
    val images = ImageLoadingModule()
    // Both branches spell out the full module list on purpose. The Koin compiler
    // validates only literal modules(...) calls, so a shared list, spread, or helper
    // would drop this graph from compile-time checking.
    return if (sdkInt >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        @SuppressLint("NewApi")
        koinApplication {
            allowOverride(false)
            modules(
                GlobalModuleCommon().module,
                VaultModuleCommon().module,
                PlatformVaultModule().module,
                PlatformApplicationModule().module,
                AndroidLocaleModule().module,
                NavigationModule().module,
                AndroidIpcModule().module,
                AutofillKeyboardModule().module,
                applicationModule.module,
                images.module,
                PasskeysModule().module,
                AndroidCredentialCapabilitiesModule(PhoneCredentialProviderPlatformConfig).module,
            )
        }
    } else {
        koinApplication {
            allowOverride(false)
            modules(
                GlobalModuleCommon().module,
                VaultModuleCommon().module,
                PlatformVaultModule().module,
                PlatformApplicationModule().module,
                AndroidLocaleModule().module,
                NavigationModule().module,
                AndroidIpcModule().module,
                AutofillKeyboardModule().module,
                applicationModule.module,
                images.module,
                LegacyAndroidCapabilitiesModule().module,
            )
        }
    }
}

private class PhoneApplicationModule(
    application: () -> android.app.Application,
) {
    val module = module {
        includes(AndroidVaultShareModule().module)
        single<android.app.Application> { application() }
        single<android.content.Context> { get<android.app.Application>() }
        single<BillingManager> { BillingManagerImpl(application()) }
        single { FlavorConfig(isFreeAsBeer = BuildConfig.FLAVOR == "none") }
        // Google Play services on the playStore flavor, the browser on none.
        single<GoogleTokenSource> { createGoogleTokenSource(get<android.content.Context>()) }
        single { AppDistribution(isStore = BuildConfig.FLAVOR == "playStore", storeUrl = URL_PLAY_STORE) }
        factory<ScanQrRouteFactory> { ScanQrRouteFactoryAndroid }
        factory<PasskeyHybridRouteFactory> { AndroidPasskeyHybridRouteFactory }
        single { WorkerRegistry(get<AndroidCapabilityWorkers>().values + get<WatchtowerSyncer>()) }
        // Linked devices sync over WebRTC, falling back to the relay.
        single<KeyVaultTransportFactory> { KeyVaultTransportFactory.preferring(WebRtcTransportFactory()) }
        // A watch has no certificate chooser, so only the phone binds the store.
        single { MutualTlsSystemStoreAndroid(context = application()) } binds
            arrayOf(MutualTlsSystemStore::class, MutualTlsSystemIdentities::class)
    }
}

class Main : BaseApp() {
    override val koinApplication by lazy {
        createPhoneKoinApplication(application = { this })
    }

    // See:
    // https://issuetracker.google.com/issues/243457462
    override fun attachBaseContext(base: Context) {
        val updatedContext = ContextCompat.getContextForLanguage(base)

        // Update locale only if needed.
        val updatedLocale: Locale =
            updatedContext.resources.configuration.locale
        if (!Locale.getDefault().equals(updatedLocale)) {
            Locale.setDefault(updatedLocale)
        }
        super.attachBaseContext(updatedContext)
    }

    @OptIn(ExperimentalTime::class)
    override fun onCreate() {
        // Construct the image loader singleton to match what
        // we have set in the application's DI.
        SingletonImageLoader.setFromKoin(koin)

        super.onCreate()
        installAndroidIpcProviders()

        val getVaultSession: GetVaultSession by lazy { koin.get() }
        val downloadRepository: DownloadRepository by lazy { koin.get() }
        val cleanUpAttachment: CleanUpAttachment by lazy { koin.get() }
        val sessionReadRepository: SessionReadRepository by lazy { koin.get() }
        val companionAuthBridge: CompanionAuthBridgeAndroid = koin.get()

        installWorkers()
        installVaultPersistedSession()
        installVaultKeepAlive()
        installVaultLock()

        val processLifecycleOwner = ProcessLifecycleOwner.get()
        koin.get<AutofillIndex>().launch(processLifecycleOwner.lifecycleScope)
        processLifecycleOwner.lifecycleScope.launch(Dispatchers.Default) {
            companionAuthBridge.sweepExpiredArtifacts()
        }

        AttachmentDownloadAllWorker.enqueue(this)
        processLifecycleOwner.lifecycleScope.launch {
            automaticBackupScheduleStateFlow(sessionReadRepository, koin.get())
                .collectLatest { state ->
                    if (!state.shouldRun) {
                        BackupWorker.cancel(this@Main)
                        return@collectLatest
                    }

                    delay(AutomaticBackupPolicy.DEBOUNCE_DELAY_MS)
                    BackupWorker.enqueueOnce(
                        context = this@Main,
                        config = state.config,
                    )
                }
        }

        // attachment clean-up
        ProcessLifecycleOwner.get().bindBlock {
            coroutineScope {
                CleanUpAttachmentImpl.zzz(
                    scope = this,
                    downloadRepository = downloadRepository,
                    cleanUpAttachment = cleanUpAttachment,
                )
            }
        }

        // shortcuts
        ProcessLifecycleOwner.get().lifecycleScope.launch {
            getVaultSession()
                .flatMapLatest { session ->
                    when (session) {
                        is MasterSession.Key -> {
                            val getCipherFilters = session.session.resolve { get<GetCipherFilters>() }
                                ?: return@flatMapLatest emptyFlow()
                            getCipherFilters()
                        }

                        is MasterSession.Empty -> emptyFlow()
                    }
                }
                .onEach { filters ->
                    val dynamicShortcutsIdsToRemove = kotlin.run {
                        val oldDynamicShortcutsIds =
                            ShortcutManagerCompat.getDynamicShortcuts(this@Main)
                                .map { it.id }
                                .toSet()
                        val newDynamicShortcutsIds = filters
                            .map { ShortcutIds.forFilter(it.id) }
                            .toSet()
                        oldDynamicShortcutsIds - newDynamicShortcutsIds
                    }
                    if (dynamicShortcutsIdsToRemove.isNotEmpty()) {
                        val ids = dynamicShortcutsIdsToRemove.toList()
                        ShortcutManagerCompat.removeDynamicShortcuts(this@Main, ids)
                    }

                    val shortcuts = filters
                        .map { filter ->
                            ShortcutInfo.forFilter(
                                context = this@Main,
                                filter = filter,
                            )
                        }
                        .take(ShortcutManagerCompat.getMaxShortcutCountPerActivity(this@Main))
                    // The shortcut activation is reported from MainActivity in :common;
                    // app-module lint cannot correlate that cross-module call site.
                    @Suppress("ReportShortcutUsage")
                    ShortcutManagerCompat.addDynamicShortcuts(this@Main, shortcuts)
                }
                .launchIn(this)
        }
    }
}
