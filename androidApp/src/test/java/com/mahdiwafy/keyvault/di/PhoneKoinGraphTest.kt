package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.android.CredentialProviderPlatformConfig
import com.mahdiwafy.keyvault.android.PhoneCredentialProviderPlatformConfig
import com.mahdiwafy.keyvault.android.autofill.AutofillFillContextStore
import com.mahdiwafy.keyvault.android.autofillkeyboard.AutofillKeyboardCarriedContextStore
import com.mahdiwafy.keyvault.android.autofillkeyboard.AutofillKeyboardSelectionStore
import com.mahdiwafy.keyvault.common.model.MasterKdfVersion
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionHost
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionService
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionStreams
import com.mahdiwafy.keyvault.common.service.browser.UnsupportedBrowserExtension
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.logging.PlatformLogSinkRegistry
import com.mahdiwafy.keyvault.common.service.vault.VaultSessionFactory
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.WatchtowerSyncer
import com.mahdiwafy.keyvault.common.worker.WorkerRegistry
import com.mahdiwafy.keyvault.common.worker.Wrker
import com.mahdiwafy.keyvault.copy.LogRepositoryAndroid
import com.mahdiwafy.keyvault.createPhoneKoinApplication
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.qr.ScanQrRouteFactory
import com.mahdiwafy.keyvault.feature.qr.ScanQrRouteFactoryAndroid
import com.mahdiwafy.keyvault.platform.lifecycle.LeLifecycleState
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import org.junit.Test
import org.koin.core.error.NoDefinitionFoundException
import org.koin.core.qualifier.named
import org.koin.dsl.module

class PhoneKoinGraphTest {
    @Test
    fun `phone graph assembles without overrides and keeps vault services scoped`() {
        val application = createPhoneKoinApplication(
            application = { error("Safe graph checks must not access Android services") },
            sdkInt = 34,
        )
        try {
            val koin = application.koin
            assertSame(PhoneCredentialProviderPlatformConfig, koin.get<CredentialProviderPlatformConfig>())
            assertSame(VaultRouteFactoryDefault, koin.get<VaultRouteFactory>())
            assertSame(ScanQrRouteFactoryAndroid, koin.get<ScanQrRouteFactory>())
            assertSame(koin.get<LogRepositoryAndroid>(), koin.get<PlatformLogSinkRegistry>().values.single())
            assertNotNull(koin.get<CoroutineDispatcher>(named<DatabaseDispatcher>()))
            // The autofill service and the fill keyboard share one store.
            assertSame(koin.get<AutofillFillContextStore>(), koin.get<AutofillFillContextStore>())
            // The fill keyboard and its activity share one store of the fields' contexts.
            assertSame(koin.get<AutofillKeyboardCarriedContextStore>(), koin.get<AutofillKeyboardCarriedContextStore>())
            // Their picks and grants live in the vault session.
            assertFailsWith<NoDefinitionFoundException> { koin.get<AutofillKeyboardSelectionStore>() }
            // Only the desktop app serves browser extensions.
            assertSame(UnsupportedBrowserExtension, koin.get<BrowserExtensionHost>())
            assertSame(UnsupportedBrowserExtension, koin.get<BrowserExtensionService>())
            assertSame(UnsupportedBrowserExtension, koin.get<BrowserExtensionStreams>())
            assertFailsWith<NoDefinitionFoundException> { koin.get<GetCiphers>() }
        } finally {
            application.close()
        }
    }

    @Test
    fun `fill keyboard picks and grants are one store per vault session`() {
        val application = createPhoneKoinApplication(
            application = { error("Safe graph checks must not access Android services") },
            sdkInt = 34,
        )
        try {
            val factory = application.koin.get<VaultSessionFactory>()
            val session = factory.create(MasterKey(MasterKdfVersion.V1, byteArrayOf(1)))
            val store = assertNotNull(session.resolve { get<AutofillKeyboardSelectionStore>() })
            assertSame(store, session.resolve { get<AutofillKeyboardSelectionStore>() })
            session.close()
            assertNull(session.resolve { get<AutofillKeyboardSelectionStore>() })
        } finally {
            application.close()
        }
    }

    @Test
    fun `older Android graph has no credential capabilities and runs the Watchtower`() {
        val application = createPhoneKoinApplication(
            application = { error("Safe graph checks must not access Android services") },
            sdkInt = 33,
        )
        try {
            val koin = application.koin
            assertNull(koin.getOrNull<CredentialProviderPlatformConfig>())
            // The real syncer's graph reaches SharedPreferences, which this safe graph forbids.
            val watchtower = object : WatchtowerSyncer {
                override fun start(scope: CoroutineScope, flow: Flow<LeLifecycleState>) = Unit
            }
            koin.loadModules(listOf(module { single<WatchtowerSyncer> { watchtower } }), allowOverride = true)
            assertEquals(listOf<Wrker>(watchtower), koin.get<WorkerRegistry>().values)
        } finally {
            application.close()
        }
    }
}
