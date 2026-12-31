package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.keyboard.KeyboardShortcutsService
import com.mahdiwafy.keyvault.common.service.keyboard.KeyboardShortcutsServiceHost
import com.mahdiwafy.keyvault.common.service.keyboard.KeyboardShortcutsServiceImpl
import com.mahdiwafy.keyvault.common.service.relays.EmailRelayRegistry
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.service.text.impl.Base64ServiceImpl
import com.mahdiwafy.keyvault.common.service.vault.SessionReadRepository
import com.mahdiwafy.keyvault.common.service.vault.SessionReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.impl.SessionRepositoryImpl
import com.mahdiwafy.keyvault.common.usecase.MessageHub
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.common.usecase.impl.MessageHubImpl
import com.mahdiwafy.keyvault.provider.nativeaccount.link.NativeLinks
import com.mahdiwafy.keyvault.keyvault.test.TestCryptoGenerator
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue
import org.koin.core.Koin
import org.koin.core.annotation.KoinInternalApi
import org.koin.core.module.Module
import org.koin.dsl.module

/** Runtime contracts for selected services; application roots validate the complete platform graphs. */
class ApplicationModuleContractsTest {
    @Test
    fun `repository and UI interfaces share their implementation instance`() {
        val koin = Koin()
        koin.loadModules(
            listOf(
                ApplicationAuthenticationModule().module,
                ApplicationUiModule().module,
                module { single<CryptoGenerator> { TestCryptoGenerator() } },
            ),
        )
        try {
            val sessionRepository = koin.get<SessionRepositoryImpl>()
            assertSame(sessionRepository, koin.get<SessionReadRepository>())
            assertSame(sessionRepository, koin.get<SessionReadWriteRepository>())
            assertSame(sessionRepository, koin.get<SessionReadRepository>())

            val messageHub = koin.get<MessageHubImpl>()
            assertSame(messageHub, koin.get<MessageHub>())
            assertSame(messageHub, koin.get<ShowMessage>())

            val keyboardShortcuts = koin.get<KeyboardShortcutsServiceImpl>()
            assertSame(keyboardShortcuts, koin.get<KeyboardShortcutsService>())
            assertSame(keyboardShortcuts, koin.get<KeyboardShortcutsServiceHost>())
        } finally {
            koin.close()
        }
    }

    @Test
    fun `relay types stay the ones that saved relays are found by`() {
        val httpClient = HttpClient(MockEngine { error("Resolving relay providers must not make requests") })
        val koin = Koin()
        koin.loadModules(
            listOf(
                ApplicationGeneratorsModule().module,
                module {
                    single { httpClient }
                    single<Base64Service> { Base64ServiceImpl() }
                    single<CryptoGenerator> { TestCryptoGenerator() }
                },
            ),
        )
        try {
            val relays = koin.get<EmailRelayRegistry>()
            assertEquals(EXPECTED_RELAY_TYPES, relays.values.map { it.type })
            assertSame(relays, koin.get<EmailRelayRegistry>())
        } finally {
            koin.close()
            httpClient.close()
        }
    }

    /**
     * The container outlives the lock while the UI leaves it: only `onSessionClose` is in time.
     * Covers the common modules; the vault modules of the platforms are not visible here.
     */
    @OptIn(KoinInternalApi::class)
    @Test
    fun `no common vault service waits for its container to stop`() {
        fun Module.withIncluded(): List<Module> = listOf(this) + includedModules.flatMap { it.withIncluded() }
        val definitions = VaultModuleCommon().module
            .withIncluded()
            .flatMap { it.mappings.values }
            .map { it.beanDefinition }

        assertTrue(definitions.any { it.primaryType == NativeLinks::class })
        assertEquals(
            emptyList(),
            definitions.filter { it.callbacks.onClose != null }.map { it.primaryType.simpleName },
        )
    }

    private companion object {
        val EXPECTED_RELAY_TYPES = listOf(
            "AnonAddy",
            "CloudflareEmailRouting",
            "DuckDuckGo",
            "Fastmail",
            "FirefoxRelay",
            "ForwardEmail",
            "ImprovMX",
            "Mailcow",
            "Migadu",
            "SimpleLogin",
            "Stalwart",
        )
    }
}
