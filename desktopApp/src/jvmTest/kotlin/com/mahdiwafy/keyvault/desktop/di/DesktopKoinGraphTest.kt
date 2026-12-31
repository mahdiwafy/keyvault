package com.mahdiwafy.keyvault.desktop.di

import com.mahdiwafy.keyvault.common.NotificationsWorker
import com.mahdiwafy.keyvault.common.model.MasterKdfVersion
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationService
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationServiceNone
import com.mahdiwafy.keyvault.common.service.browser.BrowserConnectorClient
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionHost
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionService
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionServiceImpl
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionStreams
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.dirs.DirsService
import com.mahdiwafy.keyvault.common.service.extract.PlatformLinkInfoExtractorRegistry
import com.mahdiwafy.keyvault.common.service.logging.PlatformLogSinkRegistry
import com.mahdiwafy.keyvault.common.service.logging.kotlin.LogRepositoryKotlin
import com.mahdiwafy.keyvault.common.service.session.BrowserExtensionSessionAccess
import com.mahdiwafy.keyvault.common.service.shortcut.DesktopGlobalShortcutController
import com.mahdiwafy.keyvault.common.service.shortcut.GlobalShortcutController
import com.mahdiwafy.keyvault.common.service.vault.VaultSessionFactory
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkState
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetSuggestions
import com.mahdiwafy.keyvault.common.usecase.impl.GetSuggestionsImpl
import com.mahdiwafy.keyvault.copy.DataDirectory
import com.mahdiwafy.keyvault.createDesktopKoinApplication
import com.mahdiwafy.keyvault.di.ApplicationCoroutineScope
import com.mahdiwafy.keyvault.di.resolve
import com.mahdiwafy.keyvault.feature.browser.BundledBrowserConnectorClient
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactoryDefault
import com.mahdiwafy.keyvault.provider.keyvault.P2pMembershipStore
import com.mahdiwafy.keyvault.provider.keyvault.applink.AppLinkService
import com.mahdiwafy.keyvault.provider.keyvault.applink.AppLinkSync
import com.mahdiwafy.keyvault.provider.keyvault.applink.AppLinkWorker
import com.mahdiwafy.keyvault.provider.keyvault.enroll.KeyVaultEnrollmentCoordinator
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultRoomConnector
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionRegistry
import com.mahdiwafy.keyvault.provider.keyvault.sync.KeyVaultSyncExchange
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultTransportFactory
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.isActive
import org.koin.core.error.NoDefinitionFoundException
import org.koin.core.qualifier.named

class DesktopKoinGraphTest {
    @Test
    fun `desktop graph assembles without overrides and preserves aliases and qualifiers`() {
        val application = createDesktopKoinApplication()
        try {
            val koin = application.koin
            assertSame(koin.get<DataDirectory>(), koin.get<DirsService>())
            assertSame(koin.get<LogRepositoryKotlin>(), koin.get<PlatformLogSinkRegistry>().values.single())
            assertSame(AndroidIpcRegistrationServiceNone, koin.get<AndroidIpcRegistrationService>())
            assertSame(VaultRouteFactoryDefault, koin.get<VaultRouteFactory>())
            assertSame(koin.get<DesktopGlobalShortcutController>(), koin.get<GlobalShortcutController>())
            assertTrue(koin.get<PlatformLinkInfoExtractorRegistry>().values.isEmpty())
            assertNotNull(koin.get<CoroutineDispatcher>(named<DatabaseDispatcher>()))
            assertFailsWith<NoDefinitionFoundException> { koin.get<GetCiphers>() }
            assertIs<BundledBrowserConnectorClient>(koin.get<BrowserConnectorClient>())
            val browser = assertIs<BrowserExtensionServiceImpl>(koin.get<BrowserExtensionHost>())
            assertSame(browser, koin.get<BrowserExtensionService>())
            assertSame(browser, koin.get<BrowserExtensionStreams>())
        } finally {
            application.close()
        }
    }

    @Test
    fun `Linked devices services resolve in a vault scope`() {
        val application = createDesktopKoinApplication()
        try {
            val factory = application.koin.get<VaultSessionFactory>()
            val session = factory.create(MasterKey(MasterKdfVersion.V1, byteArrayOf(1)))
            assertNotNull(session.resolve { get<KeyVaultSessionRegistry>() })
            assertNotNull(session.resolve { get<KeyVaultSyncExchange>() })
            assertNotNull(session.resolve { get<KeyVaultEnrollmentCoordinator>() })
            assertNotNull(session.resolve { get<P2pMembershipStore>() })
            assertNotNull(session.resolve { get<AppLinkSync>() })
            assertNotNull(session.resolve { get<AppLinkWorker>() })
            assertNotNull(session.resolve { get<AppLinkService>() })
            assertNotNull(session.resolve { get<GetAppLinkState>() })
            assertNotNull(session.resolve { get<NotificationsWorker>() })
            // The desktop prefers WebRTC: its factory lists more than relay forwarding.
            assertNotSame(KeyVaultTransportFactory.RelayOnly, application.koin.get<KeyVaultTransportFactory>())
            assertNotNull(application.koin.get<KeyVaultRoomConnector>())
            session.close()
        } finally {
            application.close()
        }
    }

    @Test
    fun `the browser extension reaches the vault through the shared login matcher`() {
        val application = createDesktopKoinApplication()
        try {
            val masterKey = MasterKey(MasterKdfVersion.V1, byteArrayOf(1))
            val session = application.koin.get<VaultSessionFactory>().create(masterKey)
            assertIs<GetSuggestionsImpl>(session.resolve { get<GetSuggestions<Any?>>() })
            val key = MasterSession.Key(
                masterKey,
                session,
                MasterSession.Key.Authenticated,
                Instant.fromEpochSeconds(0),
            )
            assertNotNull(application.koin.get<BrowserExtensionSessionAccess>()(key))
            session.close()
        } finally {
            application.close()
        }
    }

    @Test
    fun `closing the application cancels the application coroutine scope`() {
        val application = createDesktopKoinApplication()
        val scope = try {
            application.koin.get<CoroutineScope>(named<ApplicationCoroutineScope>())
                .also { assertTrue(it.isActive) }
        } finally {
            application.close()
        }
        assertFalse(scope.isActive)
    }
}
