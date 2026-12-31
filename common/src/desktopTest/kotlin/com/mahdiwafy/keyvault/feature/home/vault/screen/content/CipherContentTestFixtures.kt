package com.mahdiwafy.keyvault.feature.home.vault.screen.content

import androidx.compose.ui.graphics.Color
import arrow.core.Either
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.PasswordStrength
import com.mahdiwafy.keyvault.common.model.TotpCode
import com.mahdiwafy.keyvault.common.model.TotpToken
import com.mahdiwafy.keyvault.common.service.app.parser.AndroidAppFDroidParser
import com.mahdiwafy.keyvault.common.service.app.parser.AndroidAppGooglePlayParser
import com.mahdiwafy.keyvault.common.service.app.parser.IosAppAppStoreParser
import com.mahdiwafy.keyvault.common.service.backup.FixedDateFormatter
import com.mahdiwafy.keyvault.common.service.crypto.GpgPublicKeyParserUnsupported
import com.mahdiwafy.keyvault.common.service.justdeleteme.JustDeleteMeServiceInfo
import com.mahdiwafy.keyvault.common.service.justgetmydata.JustGetMyDataServiceInfo
import com.mahdiwafy.keyvault.common.usecase.CipherUnsecureUrlCheck
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GetJustDeleteMeByUrl
import com.mahdiwafy.keyvault.common.usecase.GetJustGetMyDataByUrl
import com.mahdiwafy.keyvault.common.usecase.GetPasswordStrength
import com.mahdiwafy.keyvault.common.usecase.GetTotpCode
import com.mahdiwafy.keyvault.crypto.NativeCryptoGenerator
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AccountType
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.home.vault.apple.InMemoryScreenStateStore
import com.mahdiwafy.keyvault.feature.home.vault.apple.RecordingClipboardService
import com.mahdiwafy.keyvault.feature.home.vault.apple.RecordingNavigationController
import com.mahdiwafy.keyvault.feature.home.vault.apple.RecordingShowMessage
import com.mahdiwafy.keyvault.feature.home.vault.apple.newVaultListTestScope
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultViewItem
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.keyvault.test.createAccount
import com.mahdiwafy.keyvault.keyvault.test.testCopyText
import com.mahdiwafy.keyvault.ui.markdown.MarkdownParser
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.TestScope
import kotlinx.serialization.json.Json
import java.lang.reflect.Proxy

/**
 * The services of the content rows of an item, for tests: the services that
 * read an item work, the ones that reach out of it fail.
 */
internal fun testCipherContentServices(
    dateFormatter: DateFormatter = FixedDateFormatter,
) = CipherContentServices(
    cryptoGenerator = NativeCryptoGenerator(),
    dateFormatter = dateFormatter,
    getTotpCode = object : GetTotpCode {
        override fun invoke(token: TotpToken): Flow<Either<Throwable, TotpCode>> =
            flowOf(Either.Left(UnsupportedOperationException()))
    },
    getPasswordStrength = object : GetPasswordStrength {
        override fun invoke(password: String): IO<PasswordStrength> =
            ioRaise(UnsupportedOperationException())
    },
    getGravatarUrl = unusedService(),
    keyPairGenerator = unusedService(),
    sshCertificateParser = unusedService(),
    gpgPublicKeyParser = GpgPublicKeyParserUnsupported,
    cipherUnsecureUrlCheck = object : CipherUnsecureUrlCheck {
        override fun invoke(url: String): Boolean = false
    },
    cipherUnsecureUrlAutoFix = unusedService(),
    cipherFieldSwitchToggle = unusedService(),
    getJustDeleteMeByUrl = object : GetJustDeleteMeByUrl {
        override fun invoke(url: String): IO<JustDeleteMeServiceInfo?> = io(null)
    },
    getJustGetMyDataByUrl = object : GetJustGetMyDataByUrl {
        override fun invoke(url: String): IO<JustGetMyDataServiceInfo?> = io(null)
    },
    iosAppAppStoreParser = IosAppAppStoreParser(unusedHttpClient, Json),
    androidAppGooglePlayParser = AndroidAppGooglePlayParser(unusedHttpClient, Json),
    androidAppFDroidParser = AndroidAppFDroidParser(unusedHttpClient),
    executeCommand = unusedService(),
    vaultViewRouteFactory = VaultViewRouteFactoryDefault,
    vaultRouteFactory = VaultRouteFactoryDefault,
    placeholderFactories = emptyList(),
)

/**
 * The content rows that [items] makes of [cipher] on a vault screen, for
 * tests.
 */
internal suspend fun TestScope.testCipherContentItems(
    cipher: DSecret,
    secrecy: CipherContentSecrecy,
    clipboard: RecordingClipboardService = RecordingClipboardService(),
    dateFormatter: DateFormatter = FixedDateFormatter,
    items: RememberStateFlowScope.(CipherContentContext, DSecret) -> Flow<VaultViewItem>,
): List<VaultViewItem> {
    val scope = newVaultListTestScope(
        screenName = cipher.id,
        screenScope = backgroundScope,
        appScope = backgroundScope,
        screenStateStore = InMemoryScreenStateStore(),
        navigationController = RecordingNavigationController(backgroundScope),
        showMessage = RecordingShowMessage(),
        clipboardService = clipboard,
    )
    val context = CipherContentContext(
        services = testCipherContentServices(dateFormatter = dateFormatter),
        copy = testCopyText(clipboard),
        sharingScope = backgroundScope,
        now = Instant.parse("2024-01-01T00:00:00Z"),
        account = createAccount("account-id", AccountType.BITWARDEN),
        ciphers = emptyList(),
        allCollections = emptyList(),
        cipherUris = emptyList(),
        sshBookmarkConnectableUrlsIo = io(emptySet<String>()),
        display = CipherContentDisplay(
            markdownParser = MarkdownParser(),
            markdown = false,
            contentColor = Color.Unspecified,
            disabledContentColor = Color.Unspecified,
            appIcons = false,
            websiteIcons = false,
            keyShortcuts = true,
            idPrefix = "",
        ),
        secrecy = secrecy,
        vault = null,
    )
    return scope.items(context, cipher).toList()
}

/** The app stores are asked only about the apps of an item, which the tests have none of. */
private val unusedHttpClient = HttpClient(MockEngine { error("The test makes no requests") })

/** A service that the code under test never calls. */
internal inline fun <reified T : Any> unusedService(): T = Proxy.newProxyInstance(
    T::class.java.classLoader,
    arrayOf(T::class.java),
) { proxy, method, args ->
    when (method.name) {
        "toString" -> "unused ${T::class.simpleName}"
        "hashCode" -> System.identityHashCode(proxy)
        "equals" -> proxy === args?.firstOrNull()
        else -> error("${T::class.simpleName}.${method.name} is not used by this test")
    }
} as T
