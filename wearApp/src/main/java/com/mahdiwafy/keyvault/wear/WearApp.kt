package com.mahdiwafy.keyvault.wear

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.os.Build
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import coil3.SingletonImageLoader
import com.mahdiwafy.keyvault.BuildConfig
import com.mahdiwafy.keyvault.URL_PLAY_STORE
import com.mahdiwafy.keyvault.common.service.googledrive.GoogleTokenSource
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultTransportFactory
import com.mahdiwafy.keyvault.android.AndroidCapabilityWorkers
import com.mahdiwafy.keyvault.android.AndroidCredentialCapabilitiesModule
import com.mahdiwafy.keyvault.android.BaseApp
import com.mahdiwafy.keyvault.android.CredentialProviderPlatformConfig
import com.mahdiwafy.keyvault.android.LegacyAndroidCapabilitiesModule
import com.mahdiwafy.keyvault.android.PasskeysModule
import com.mahdiwafy.keyvault.android.installVaultKeepAlive
import com.mahdiwafy.keyvault.android.installVaultLock
import com.mahdiwafy.keyvault.android.installWorkers
import com.mahdiwafy.keyvault.billing.BillingManager
import com.mahdiwafy.keyvault.billing.BillingManagerImpl
import com.mahdiwafy.keyvault.common.di.ImageLoadingModule
import com.mahdiwafy.keyvault.common.di.setFromKoin
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationService
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationServiceNone
import com.mahdiwafy.keyvault.common.service.flavor.AppDistribution
import com.mahdiwafy.keyvault.common.service.flavor.FlavorConfig
import com.mahdiwafy.keyvault.common.worker.WorkerRegistry
import com.mahdiwafy.keyvault.core.session.PlatformApplicationModule
import com.mahdiwafy.keyvault.core.session.usecase.PlatformVaultModule
import com.mahdiwafy.keyvault.di.GlobalModuleCommon
import com.mahdiwafy.keyvault.di.VaultModuleCommon
import com.mahdiwafy.keyvault.feature.auth.companion.CompanionAuthBridgeAndroid
import com.mahdiwafy.keyvault.feature.navigation.NavigationModule
import com.mahdiwafy.keyvault.platform.recordException
import com.mahdiwafy.keyvault.wear.locale.WearLocaleController
import com.mahdiwafy.keyvault.wear.locale.WearLocaleModule
import com.mahdiwafy.keyvault.wear.credential.WearCredentialProviderPlatformConfig
import com.mahdiwafy.keyvault.wear.feature.navigation.WearNavigationModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.dsl.koinApplication
import org.koin.dsl.module

internal fun createWearKoinApplication(
    application: () -> android.app.Application,
    sdkInt: Int = Build.VERSION.SDK_INT,
): org.koin.core.KoinApplication {
    val applicationModule = WearApplicationModule(application)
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
                WearLocaleModule().module,
                WearNavigationModule().module,
                applicationModule.module,
                images.module,
                PasskeysModule().module,
                AndroidCredentialCapabilitiesModule(WearCredentialProviderPlatformConfig).module,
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
                WearLocaleModule().module,
                WearNavigationModule().module,
                applicationModule.module,
                images.module,
                LegacyAndroidCapabilitiesModule().module,
            )
        }
    }
}

private class WearApplicationModule(
    application: () -> android.app.Application,
) {
    val module = module {
        single<android.app.Application> { application() }
        single<android.content.Context> { get<android.app.Application>() }
        single<BillingManager> { BillingManagerImpl(application()) }
        single { FlavorConfig(isFreeAsBeer = true) }
        single { AppDistribution(isStore = BuildConfig.FLAVOR == "playStore", storeUrl = URL_PLAY_STORE) }
        single<AndroidIpcRegistrationService> { AndroidIpcRegistrationServiceNone }
        // The watch has no storage locations to sign in to.
        single<GoogleTokenSource> { GoogleTokenSource.Unavailable }
        // The watch has no Watchtower screen, so it does not run the Watchtower.
        single { WorkerRegistry(get<AndroidCapabilityWorkers>().values) }
        // The watch never links WebRTC: it only talks to the relay.
        single<KeyVaultTransportFactory> { KeyVaultTransportFactory.RelayOnly }
    }
}

class WearApp : BaseApp() {
    override val koinApplication by lazy {
        createWearKoinApplication(application = { this })
    }

    private val localeController: WearLocaleController by lazy { koin.get() }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        localeController.refresh()
    }

    override fun onCreate() {
        super.onCreate()
        // Also runs for service-only starts. A failed migration remains pending for the next start.
        runCatching { localeController.initialize() }.onFailure(::recordException)
        SingletonImageLoader.setFromKoin(koin)
        val companionAuthBridge: CompanionAuthBridgeAndroid by lazy { koin.get() }
        ProcessLifecycleOwner.get().lifecycleScope.launch(Dispatchers.Default) {
            companionAuthBridge.sweepExpiredArtifacts()
        }
        installWorkers()
        installVaultKeepAlive()
        installVaultLock()
    }
}
