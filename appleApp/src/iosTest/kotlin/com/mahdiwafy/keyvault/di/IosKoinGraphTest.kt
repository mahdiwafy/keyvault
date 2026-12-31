package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.usecase.GetIconImage
import com.mahdiwafy.keyvault.common.service.crypto.GpgUserIdUpdateService
import com.mahdiwafy.keyvault.common.model.MasterKdfVersion
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationService
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationServiceNone
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionService
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionStreams
import com.mahdiwafy.keyvault.common.service.browser.UnsupportedBrowserExtension
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.directorywatcher.FileWatcherService
import com.mahdiwafy.keyvault.common.service.cli.CliRuntimeHost
import com.mahdiwafy.keyvault.common.service.cli.CliService
import com.mahdiwafy.keyvault.common.service.cli.agent.CliAgentHost
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentAccess
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMcp
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMcpHost
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMounts
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMountsHost
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentRepository
import com.mahdiwafy.keyvault.common.service.extract.PlatformLinkInfoExtractorRegistry
import com.mahdiwafy.keyvault.common.service.logging.PlatformLogSinkRegistry
import com.mahdiwafy.keyvault.common.service.logging.kotlin.LogRepositoryKotlin
import com.mahdiwafy.keyvault.common.service.text.Base32Service
import com.mahdiwafy.keyvault.common.service.vault.VaultSessionFactory
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkState
import com.mahdiwafy.keyvault.common.usecase.GetAppLinkSyncCategories
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetPurchased
import com.mahdiwafy.keyvault.common.usecase.PutAppLinkSyncCategory
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.worker.WorkerRegistry
import com.mahdiwafy.keyvault.copy.FileWatcherServiceApple
import com.mahdiwafy.keyvault.createIosKoinApplication
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactoryDefault
import com.mahdiwafy.keyvault.platform.withTestAppleStorage
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.DiscoverBitwardenServer
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientProvider
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.PutAccountMutualTls
import com.mahdiwafy.keyvault.provider.bitwarden.transport.MutualTlsService
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.RequestEmailTfa
import com.mahdiwafy.keyvault.provider.keyvault.P2pMembershipStore
import com.mahdiwafy.keyvault.provider.keyvault.applink.AppLinkWorker
import com.mahdiwafy.keyvault.provider.keyvault.enroll.KeyVaultEnrollmentCoordinator
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultRoomConnector
import com.mahdiwafy.keyvault.provider.keyvault.session.KeyVaultSessionRegistry
import com.mahdiwafy.keyvault.provider.keyvault.sync.KeyVaultSyncExchange
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultTransportFactory
import com.mahdiwafy.keyvault.util.webauthn.WebAuthnAuthenticator
import com.mahdiwafy.keyvault.util.webauthn.crypto.NativePasskeyCrypto
import com.mahdiwafy.keyvault.util.webauthn.crypto.PasskeyCrypto
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import com.mahdiwafy.keyvault.common.usecase.PrepareAttachmentContent
import com.mahdiwafy.keyvault.common.service.dragout.PreparedContentStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.koin.core.error.NoDefinitionFoundException
import org.koin.core.qualifier.named

class IosKoinGraphTest {
    @Test
    fun `attachment export resolves inside the native vault scope`() = runTest {
        withTestAppleStorage { directories ->
            directories.withKoin { koin ->
                val key = MasterKey(MasterKdfVersion.V1, ByteArray(32))
                koin.withVaultSession(key) { session ->
                    assertNotNull(session.resolve { get<PrepareAttachmentContent>() })
                    assertNotNull(session.resolve { get<RequestEmailTfa>() })
                    assertNotNull(session.resolve { get<PutAccountMutualTls>() })
                    assertSame(
                        koin.get<PreparedContentStore>(),
                        session.resolve { get<PreparedContentStore>() },
                    )
                }
            }
        }
    }

    @Test
    fun `User ID management resolves the native mutation service`() {
        val application = createIosKoinApplication()
        try {
            assertTrue(application.koin.get<GpgUserIdUpdateService>().isSupported)
        } finally {
            application.close()
        }
    }

    @Test
    fun `native vault scopes preserve runtime keys and retire independently`() {
        val application = createIosKoinApplication()
        try {
            val factory = application.koin.get<VaultSessionFactory>()
            val key = MasterKey(MasterKdfVersion.V1, byteArrayOf(1))
            val first = factory.create(key)
            val second = factory.create(key)
            val rootWindow = application.koin.get<WindowCoroutineScope>()
            val firstWindow = assertNotNull(first.resolve { get<WindowCoroutineScope>() })
            val secondWindow = assertNotNull(second.resolve { get<WindowCoroutineScope>() })
            val firstTransport = assertNotNull(first.resolve { get<BitwardenHttpClientProvider>() })
            val secondTransport = assertNotNull(second.resolve { get<BitwardenHttpClientProvider>() })
            assertNotSame(firstTransport, secondTransport)
            assertNotNull(first.resolve { get<MutualTlsService>() })

            assertSame(key, first.resolve { get<MasterKey>() })
            assertSame(key, second.resolve { get<MasterKey>() })
            assertNotEquals(first.id, second.id)
            assertNotSame(firstWindow, secondWindow)
            assertNotSame(rootWindow, firstWindow)
            assertIs<FileWatcherServiceApple>(first.resolve { get<FileWatcherService>() })

            first.retire()
            assertNull(first.resolve { get<MasterKey>() })
            first.close()
            first.close()
            assertFailsWith<IllegalStateException> { firstTransport.client(ServerEnv()) }
            assertNotNull(secondTransport.client(ServerEnv()))
            assertFalse(firstWindow.coroutineContext[Job]!!.isActive)
            assertTrue(secondWindow.coroutineContext[Job]!!.isActive)
            assertTrue(rootWindow.coroutineContext[Job]!!.isActive)

            application.close()
            assertFalse(second.active.value)
            assertFalse(secondWindow.coroutineContext[Job]!!.isActive)
        } finally {
            application.close()
        }
    }

    @Test
    fun `Linked devices and P2P sync services resolve in a vault scope`() = runTest {
        withTestAppleStorage { directories ->
            directories.withKoin { koin ->
                val masterKey = MasterKey(MasterKdfVersion.V1, byteArrayOf(1))
                koin.withVaultSession(masterKey) { session ->
                    assertNotNull(session.resolve { get<KeyVaultSessionRegistry>() })
                    assertNotNull(session.resolve { get<KeyVaultSyncExchange>() })
                    assertNotNull(session.resolve { get<AppLinkWorker>() })
                    assertNotNull(session.resolve { get<KeyVaultEnrollmentCoordinator>() })
                    assertNotNull(session.resolve { get<P2pMembershipStore>() })
                    // The linked devices settings.
                    assertNotNull(session.resolve { get<GetAppLinkState>() })
                    assertNotNull(session.resolve { get<GetAppLinkSyncCategories>() })
                    assertNotNull(session.resolve { get<PutAppLinkSyncCategory>() })
                    assertNotNull(session.resolve { get<GetPurchased>() })
                    // The app prefers WebRTC; only the AutoFill extension relays only.
                    assertNotSame(KeyVaultTransportFactory.RelayOnly, koin.get<KeyVaultTransportFactory>())
                    assertNotNull(koin.get<KeyVaultRoomConnector>())
                }
            }
        }
    }

    @Test
    fun `iOS graph assembles without overrides or eager unsupported services`() {
        val application = createIosKoinApplication()
        try {
            val koin = application.koin
            assertSame(AndroidIpcRegistrationServiceNone, koin.get<AndroidIpcRegistrationService>())
            assertSame(koin.get<LogRepositoryKotlin>(), koin.get<PlatformLogSinkRegistry>().values.single())
            assertSame(VaultRouteFactoryDefault, koin.get<VaultRouteFactory>())
            assertSame(NativePasskeyCrypto, koin.get<PasskeyCrypto>())
            assertNotNull(koin.get<WebAuthnAuthenticator>())
            assertNotNull(koin.get<DiscoverBitwardenServer>())
            assertNotNull(koin.get<Json>())
            assertNotNull(koin.get<Base32Service>())
            assertTrue(koin.get<PlatformLinkInfoExtractorRegistry>().values.isEmpty())
            assertTrue(koin.get<WorkerRegistry>().values.isEmpty())
            assertNotNull(koin.get<CoroutineDispatcher>(named<DatabaseDispatcher>()))
            assertFailsWith<NoDefinitionFoundException> { koin.get<GetCiphers>() }
        } finally {
            application.close()
        }
    }

    @Test
    fun `environment and CLI services resolve with the real Apple store in an isolated test directory`() = runTest {
        withTestAppleStorage { directories ->
            directories.withKoin { koin ->
                assertNotNull(koin.get<EnvironmentRepository>())
                assertNotNull(koin.get<EnvironmentAccess>())
                assertSame(koin.get<EnvironmentMountsHost>(), koin.get<EnvironmentMounts>())
                assertSame(koin.get<EnvironmentMcpHost>(), koin.get<EnvironmentMcp>())
                assertSame(koin.get<CliRuntimeHost>(), koin.get<CliService>())
                val host = koin.get<CliAgentHost>()
                assertSame(koin.get<CliService>(), host.cli)
                assertSame(koin.get<EnvironmentMounts>(), host.mounts)
                assertSame(koin.get<EnvironmentMcp>(), host.mcp)
                // Only the desktop app serves browser extensions.
                assertSame(UnsupportedBrowserExtension, host.browser)
                assertSame(UnsupportedBrowserExtension, koin.get<BrowserExtensionService>())
                assertSame(UnsupportedBrowserExtension, koin.get<BrowserExtensionStreams>())
                // The icon loader reads the icon settings from the store.
                assertNotNull(koin.get<GetIconImage>())
            }
        }
    }
}
