package com.mahdiwafy.keyvault.feature.home.vault.screen.content

import androidx.compose.ui.graphics.Color
import com.mahdiwafy.keyvault.AppMode
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DAccount
import com.mahdiwafy.keyvault.common.model.DCollection
import com.mahdiwafy.keyvault.common.model.DGpgKeyserverState
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.EquivalentDomainsBuilder
import com.mahdiwafy.keyvault.common.service.app.parser.AndroidAppFDroidParser
import com.mahdiwafy.keyvault.common.service.app.parser.AndroidAppGooglePlayParser
import com.mahdiwafy.keyvault.common.service.app.parser.IosAppAppStoreParser
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.crypto.GpgPublicKeyParser
import com.mahdiwafy.keyvault.common.service.crypto.GpgPublicKeyParserUnsupported
import com.mahdiwafy.keyvault.common.service.crypto.KeyPairGenerator
import com.mahdiwafy.keyvault.common.service.crypto.SshCertificateParser
import com.mahdiwafy.keyvault.common.service.execute.ExecuteCommand
import com.mahdiwafy.keyvault.common.service.placeholder.Placeholder
import com.mahdiwafy.keyvault.common.service.placeholder.PlaceholderFactoryRegistry
import com.mahdiwafy.keyvault.common.service.tld.TldService
import com.mahdiwafy.keyvault.common.usecase.CheckPasswordLeak
import com.mahdiwafy.keyvault.common.usecase.CipherFieldSwitchToggle
import com.mahdiwafy.keyvault.common.usecase.CipherUnsecureUrlAutoFix
import com.mahdiwafy.keyvault.common.usecase.CipherUnsecureUrlCheck
import com.mahdiwafy.keyvault.common.usecase.CopyText
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GetGravatarUrl
import com.mahdiwafy.keyvault.common.usecase.GetJustDeleteMeByUrl
import com.mahdiwafy.keyvault.common.usecase.GetJustGetMyDataByUrl
import com.mahdiwafy.keyvault.common.usecase.GetPasskeys
import com.mahdiwafy.keyvault.common.usecase.GetPasswordStrength
import com.mahdiwafy.keyvault.common.usecase.GetTotpCode
import com.mahdiwafy.keyvault.common.usecase.GetTwoFa
import com.mahdiwafy.keyvault.common.usecase.GpgKeyPrivateExport
import com.mahdiwafy.keyvault.common.usecase.GpgKeyPublicExport
import com.mahdiwafy.keyvault.common.usecase.KeyCertificateExport
import com.mahdiwafy.keyvault.common.usecase.KeyPrivateExport
import com.mahdiwafy.keyvault.common.usecase.KeyPublicExport
import com.mahdiwafy.keyvault.common.usecase.PasskeyTargetCheck
import com.mahdiwafy.keyvault.feature.home.vault.VaultRouteFactory
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultViewItem
import com.mahdiwafy.keyvault.feature.home.vault.model.Visibility
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewRouteFactory
import com.mahdiwafy.keyvault.feature.navigation.keyboard.KeyShortcut
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.feature.passkeys.PasskeysCredentialViewRouteFactory
import com.mahdiwafy.keyvault.ui.markdown.MarkdownParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import org.jetbrains.compose.resources.StringResource
import org.koin.core.scope.Scope
import kotlin.time.Instant

/**
 * What the content rows of an item need, see [cipherContentItems]: the
 * login, card, identity, bank account, driver's license, passport, SSH and
 * GPG keys, environment, websites, custom fields, linked items and notes. The vault shows the rows of its items with
 * everything on; a copy of an item that is not in the vault, such as the
 * one of an item send, has no [vault], so its rows can only be read.
 */
internal class CipherContentContext(
    val services: CipherContentServices,
    val copy: CopyText,
    val sharingScope: CoroutineScope,
    val now: Instant,
    val account: DAccount,
    /** The items of the account, which the item may link and refer to. */
    val ciphers: List<DSecret>,
    val allCollections: List<DCollection>,
    val cipherUris: List<Holder>,
    /** The SSH bookmarks that an app can open. */
    val sshBookmarkConnectableUrlsIo: IO<Set<String>>,
    val display: CipherContentDisplay,
    val secrecy: CipherContentSecrecy,
    /** What only an item of the vault has, or `null` for a copy of an item. */
    val vault: CipherContentVaultContext?,
)

/** The services the content rows of an item use. */
class CipherContentServices(
    val cryptoGenerator: CryptoGenerator,
    val dateFormatter: DateFormatter,
    val getTotpCode: GetTotpCode,
    val getPasswordStrength: GetPasswordStrength,
    val getGravatarUrl: GetGravatarUrl,
    val keyPairGenerator: KeyPairGenerator,
    val sshCertificateParser: SshCertificateParser,
    val gpgPublicKeyParser: GpgPublicKeyParser,
    val cipherUnsecureUrlCheck: CipherUnsecureUrlCheck,
    val cipherUnsecureUrlAutoFix: CipherUnsecureUrlAutoFix,
    val cipherFieldSwitchToggle: CipherFieldSwitchToggle,
    val getJustDeleteMeByUrl: GetJustDeleteMeByUrl,
    val getJustGetMyDataByUrl: GetJustGetMyDataByUrl,
    val iosAppAppStoreParser: IosAppAppStoreParser,
    val androidAppGooglePlayParser: AndroidAppGooglePlayParser,
    val androidAppFDroidParser: AndroidAppFDroidParser,
    val executeCommand: ExecuteCommand,
    val vaultViewRouteFactory: VaultViewRouteFactory,
    val vaultRouteFactory: VaultRouteFactory,
    val placeholderFactories: List<Placeholder.Factory>,
)

fun Scope.cipherContentServices() = CipherContentServices(
    cryptoGenerator = get(),
    dateFormatter = get(),
    getTotpCode = get(),
    getPasswordStrength = get(),
    getGravatarUrl = get(),
    keyPairGenerator = get(),
    sshCertificateParser = get(),
    gpgPublicKeyParser = getOrNull<GpgPublicKeyParser>()
        ?: GpgPublicKeyParserUnsupported,
    cipherUnsecureUrlCheck = get(),
    cipherUnsecureUrlAutoFix = get(),
    cipherFieldSwitchToggle = get(),
    getJustDeleteMeByUrl = get(),
    getJustGetMyDataByUrl = get(),
    iosAppAppStoreParser = get(),
    androidAppGooglePlayParser = get(),
    androidAppFDroidParser = get(),
    executeCommand = get(),
    vaultViewRouteFactory = get(),
    vaultRouteFactory = get(),
    placeholderFactories = get<PlaceholderFactoryRegistry>().values,
)

/** How the content rows of an item look. */
internal class CipherContentDisplay(
    val markdownParser: MarkdownParser,
    val markdown: Boolean,
    val contentColor: Color,
    val disabledContentColor: Color,
    val appIcons: Boolean,
    val websiteIcons: Boolean,
    /** Whether the rows show the keyboard shortcuts that the screen binds. */
    val keyShortcuts: Boolean,
    /** Put before the IDs of the rows, so they do not clash with the rows around them. */
    val idPrefix: String,
) {
    fun id(id: String) = idPrefix + id

    fun shortcut(shortcut: KeyShortcut) = shortcut.takeIf { keyShortcuts }
}

/** A section titled [one] for a single item and [many] for more. */
internal suspend fun TranslatorScope.createSection(
    id: String,
    count: Int,
    one: StringResource,
    many: StringResource,
) = VaultViewItem.Section(
    id = id,
    text = translate(if (count > 1) many else one),
)

/**
 * How the content rows of an item hide its secrets. The defaults are those
 * of a copy of an item: no access to confirm, no global reveal.
 */
internal class CipherContentSecrecy(
    val concealFields: Boolean,
    /** Whether the user may not see the password and other secrets. */
    val hasCanNotSeePassword: Boolean = false,
    /** Asks the user to confirm the access before an action that reveals a secret. */
    val verify: ((() -> Unit) -> Unit)? = null,
    val globalConfig: Visibility.Global? = null,
    val transformUserEvent: (Boolean, (Boolean) -> Unit) -> Unit = Visibility().transformUserEvent,
) {
    /** A secret: concealed, and hidden from a user who may not see it. */
    fun secretVisibility(
        concealed: Boolean = concealFields,
    ) = Visibility(
        concealed = concealed,
        hidden = hasCanNotSeePassword,
        transformUserEvent = transformUserEvent,
        globalConfig = globalConfig,
    )

    /** A sensitive value that the user may still see: concealed only. */
    fun concealedVisibility(
        concealed: Boolean = concealFields,
    ) = Visibility(
        concealed = concealed,
        transformUserEvent = transformUserEvent,
        globalConfig = globalConfig,
    )

    /** A note: concealed while the item asks to confirm the access. */
    fun noteVisibility() = concealedVisibility(
        concealed = verify != null,
    )

    /** The [verify] of the actions of a secret, if the secrets are concealed. */
    fun secretVerify(
        concealed: Boolean = concealFields,
    ) = verify.takeIf { concealed }
}

/**
 * What only an item of the vault has: the actions that change the item or
 * save its keys, Watchtower alerts, the reused password count, the passkey
 * actions, the keyserver status and the local .env files.
 */
internal class CipherContentVaultContext(
    val mode: AppMode,
    val checkPasswordLeak: CheckPasswordLeak,
    /** `false` to skip the strength and leak checks of a PIN password. */
    val checkPinPasswords: Boolean,
    val getTwoFa: GetTwoFa,
    val getPasskeys: GetPasskeys,
    val tldService: TldService,
    val equivalentDomainsBuilder: EquivalentDomainsBuilder,
    val passkeyTargetCheck: PasskeyTargetCheck,
    val passkeysCredentialViewRouteFactory: PasskeysCredentialViewRouteFactory,
    val elevatedAccessGranted: MutableStateFlow<Boolean>,
    /** Whether the user may change the item: toggle its fields, fix its websites. */
    val canEdit: Boolean,
    val keyPublicExport: KeyPublicExport,
    val keyPrivateExport: KeyPrivateExport,
    val keyCertificateExport: KeyCertificateExport,
    val gpgPublicKeyExport: GpgKeyPublicExport,
    val gpgPrivateKeyExport: GpgKeyPrivateExport,
    val gpgKeyserverState: DGpgKeyserverState?,
    val mountsSection: EnvironmentMountsSection,
)
