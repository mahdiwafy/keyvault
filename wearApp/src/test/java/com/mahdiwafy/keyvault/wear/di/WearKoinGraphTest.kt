package com.mahdiwafy.keyvault.wear.di

import com.mahdiwafy.keyvault.android.CredentialProviderPlatformConfig
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationService
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationServiceNone
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionHost
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionService
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionStreams
import com.mahdiwafy.keyvault.common.service.browser.UnsupportedBrowserExtension
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.worker.WorkerRegistry
import com.mahdiwafy.keyvault.feature.attachmentpreview.AttachmentPreviewRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.permissions.PermissionsSettingsRouteFactory
import com.mahdiwafy.keyvault.feature.home.settings.permissions.PermissionsSettingsRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactory
import com.mahdiwafy.keyvault.wear.createWearKoinApplication
import com.mahdiwafy.keyvault.wear.credential.WearCredentialProviderPlatformConfig
import com.mahdiwafy.keyvault.wear.feature.navigation.AttachmentPreviewRouteFactoryWear
import com.mahdiwafy.keyvault.wear.feature.navigation.VaultRouteFactoryWear
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineDispatcher
import org.junit.Test
import org.koin.core.error.NoDefinitionFoundException
import org.koin.core.qualifier.named

class WearKoinGraphTest {
    @Test
    fun `wear graph selects wear routes and capabilities without overrides`() {
        val application = createWearKoinApplication(
            application = { error("Safe graph checks must not access Android services") },
            sdkInt = 34,
        )
        try {
            val koin = application.koin
            assertSame(WearCredentialProviderPlatformConfig, koin.get<CredentialProviderPlatformConfig>())
            assertSame(VaultRouteFactoryWear, koin.get<VaultRouteFactory>())
            assertSame(AttachmentPreviewRouteFactoryWear, koin.get<AttachmentPreviewRouteFactory>())
            assertSame(PermissionsSettingsRouteFactoryDefault, koin.get<PermissionsSettingsRouteFactory>())
            assertSame(AndroidIpcRegistrationServiceNone, koin.get<AndroidIpcRegistrationService>())
            assertNotNull(koin.get<CoroutineDispatcher>(named<DatabaseDispatcher>()))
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
    fun `older Wear graph omits credential capabilities and runs no Watchtower`() {
        val application = createWearKoinApplication(
            application = { error("Safe graph checks must not access Android services") },
            sdkInt = 33,
        )
        try {
            assertNull(application.koin.getOrNull<CredentialProviderPlatformConfig>())
            assertTrue(application.koin.get<WorkerRegistry>().values.isEmpty())
        } finally {
            application.close()
        }
    }
}
