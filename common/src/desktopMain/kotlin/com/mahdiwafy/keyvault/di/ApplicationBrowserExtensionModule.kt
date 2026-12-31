package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.browser.BrowserEmailAliases
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionHost
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionService
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionServiceImpl
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionStreams
import com.mahdiwafy.keyvault.common.service.browser.BrowserPairingStore
import com.mahdiwafy.keyvault.common.service.browser.BrowserPasskeyPickers
import com.mahdiwafy.keyvault.common.service.browser.BrowserPasskeys
import com.mahdiwafy.keyvault.common.service.browser.UnsupportedBrowserExtension
import com.mahdiwafy.keyvault.common.service.browser.browserAliasClient
import com.mahdiwafy.keyvault.common.service.browser.browserLoginMatcher
import com.mahdiwafy.keyvault.common.service.cli.agent.CliAgentUsageRecorder
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.service.relays.di.emailRelayRegistry
import com.mahdiwafy.keyvault.common.service.session.BrowserExtensionSessionAccess
import com.mahdiwafy.keyvault.common.service.session.BrowserExtensionSessionDependencies
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.service.tld.TldService
import com.mahdiwafy.keyvault.util.webauthn.WebAuthnRpIdValidator
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module
import org.koin.dsl.onClose

private class BrowserExtensionApplicationScope {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
}

/**
 * The browser extension integration. App-scoped: the extensions learn the
 * vault's state and ask to unlock it while it is locked. Only the desktop
 * app serves browser extensions; the others bind [UnsupportedBrowserExtension].
 */
class ApplicationBrowserExtensionModule {
    val module = module {
        single { BrowserExtensionApplicationScope() } onClose { it?.scope?.cancel() }
        single<HttpClient>(named("browserAliases")) {
            browserAliasClient(get(), get())
        } onClose { it?.close() }
        single(named("browserAliases")) {
            emailRelayRegistry(get(named("browserAliases")), get(), get())
        }
        single<BrowserExtensionSessionAccess> {
            BrowserExtensionSessionAccess { key ->
                key.session.resolve {
                    BrowserExtensionSessionDependencies(
                        emailAliases = BrowserEmailAliases(
                            getEmailRelays = get(),
                            registry = get(named("browserAliases")),
                            getPassword = get(),
                            addHistory = get(),
                        ),
                        getCiphers = get(),
                        getProfiles = get(),
                        loginMatcher = browserLoginMatcher(),
                        getAutofillCopyTotp = get(),
                        getTotpCode = get(),
                        addCipherUsedAutofillHistory = get(),
                        addUriCipher = get(),
                        addUrlBlock = get(),
                        getCanWrite = get(),
                        getCollections = get(),
                        getFolders = get(),
                        addCredentialCipher = get(),
                        addCipherUsedPasskeyHistory = get(),
                        vaultSettings = get(),
                    )
                }
            }
        }
        single {
            BrowserPairingStore(
                store = get<KeyValueStoreFactory>().get(Files.BROWSER_EXTENSION),
                json = get(),
                logRepository = get(),
            )
        }
        single {
            val tldService = get<TldService>()
            BrowserPasskeys(
                rpIdValidator = WebAuthnRpIdValidator(
                    domainLookup = { host -> tldService.getDomainName(host).bind() },
                    // Reads the related origins of a relying party.
                    httpClient = get(qualifier = named("curl")),
                ),
                authenticator = get(),
                vaultSessionLocker = get(),
            )
        } bind BrowserPasskeyPickers::class
        single {
            val settings = get<SettingsReadRepository>()
            BrowserExtensionServiceImpl(
                getVaultSession = get(),
                sessionAccess = get(),
                getBrowserExtensionEnabled = get(),
                putBrowserExtensionEnabled = get(),
                getBrowserExtensionWebSocket = get(),
                putBrowserExtensionWebSocket = get(),
                getBrowserExtensionRemovedConnectors = get(),
                putBrowserExtensionRemovedConnectors = get(),
                cryptoGenerator = get(),
                store = get(),
                tldService = get(),
                passwordGenerator = get(),
                passkeys = get(),
                logRepository = get(),
                scope = get<BrowserExtensionApplicationScope>().scope,
                recorder = get<CliAgentUsageRecorder>(),
                approvalCacheConfig = settings.getBrowserExtensionApprovalCacheConfig(),
                approvalTimeout = { settings.getBrowserExtensionApprovalTimeout().first() },
            )
        } binds arrayOf(
            BrowserExtensionService::class,
            BrowserExtensionHost::class,
            BrowserExtensionStreams::class,
        )
    }
}
