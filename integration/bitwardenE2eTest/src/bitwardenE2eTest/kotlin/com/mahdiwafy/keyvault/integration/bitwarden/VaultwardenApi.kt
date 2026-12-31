package com.mahdiwafy.keyvault.integration.bitwarden

import com.mahdiwafy.keyvault.common.service.serialization.createApplicationJson
import com.mahdiwafy.keyvault.common.service.totp.impl.TotpServiceImpl
import com.mahdiwafy.keyvault.common.usecase.DeviceIdUseCase
import com.mahdiwafy.keyvault.copy.Base32ServiceJvm
import com.mahdiwafy.keyvault.copy.Base64ServiceJvm
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.crypto.CipherEncryptorImpl
import com.mahdiwafy.keyvault.crypto.CryptoGeneratorJvm
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv
import com.mahdiwafy.keyvault.provider.bitwarden.ServerTwoFactorToken
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.api
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.sync
import com.mahdiwafy.keyvault.provider.bitwarden.api.login
import com.mahdiwafy.keyvault.nativecrypto.NativeBitwardenContentFormat
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.BitwardenAccountCrypto
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.BitwardenKeyring
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.BitwardenSymmetricKey
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.EncStringCodec
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.unwrap
import com.mahdiwafy.keyvault.provider.bitwarden.entity.SyncEntity
import com.mahdiwafy.keyvault.provider.bitwarden.model.Login
import com.mahdiwafy.keyvault.provider.bitwarden.model.PasswordResult
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.plugin
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.http.ContentType
import io.ktor.http.encodedPath
import io.ktor.serialization.kotlinx.KotlinxSerializationConverter
import java.util.Collections

/** An account logged in through KeyVault's own Bitwarden client. */
internal class KeyVaultSession(
    val account: TestAccount,
    val secrets: PasswordResult,
    val login: Login,
    /** Assembled like `AddAccountImpl` does, with a fresh id. */
    val token: BitwardenToken,
    val env: ServerEnv,
)

/**
 * KeyVault's HTTP client and crypto, and the seeding helpers, for the Bitwarden-compatible
 * server at [baseUrl]. [VaultwardenFixture] adds a server in Docker.
 */
internal open class VaultwardenApi(
    val baseUrl: String,
) : AutoCloseable {
    val env = ServerEnv(baseUrl = baseUrl)
    val json = createApplicationJson()
    val cryptoGenerator = CryptoGeneratorJvm()
    val base64Service = Base64ServiceJvm()
    val base32Service = Base32ServiceJvm()
    val cipherEncryptor = CipherEncryptorImpl(
        cryptoGenerator = cryptoGenerator,
        base64Service = base64Service,
    )
    val totpService = TotpServiceImpl(
        base32Service = base32Service,
        cryptoGenerator = cryptoGenerator,
    )

    /** Every request that [httpClient] sent, as `"METHOD /path"`, oldest first. */
    val recordedRequests: MutableList<String> = Collections.synchronizedList(mutableListOf())

    /** Configured like the app's client, so KeyVault's API calls can share it. */
    val httpClient = newHttpClient {
        install(WebSockets) {
            pingIntervalMillis = 20_000
        }
    }.apply {
        plugin(HttpSend).intercept { request ->
            recordedRequests += "${request.method.value} ${request.url.encodedPath}"
            execute(request)
        }
    }

    /** The device of every KeyVault login. */
    val deviceIdUseCase = DeviceIdUseCase(InMemoryIdRepository())

    val accounts = VaultwardenAccounts(
        baseUrl = baseUrl,
        httpClient = httpClient,
        cryptoGenerator = cryptoGenerator,
        cipherEncryptor = cipherEncryptor,
        base64Service = base64Service,
    )
    val twoFactor = VaultwardenTwoFactor(
        baseUrl = baseUrl,
        httpClient = httpClient,
        totpService = totpService,
    )
    val organizations = VaultwardenOrganizations(
        baseUrl = baseUrl,
        httpClient = httpClient,
        cryptoGenerator = cryptoGenerator,
        base64Service = base64Service,
        accounts = accounts,
    )
    val sends = VaultwardenSends(
        baseUrl = baseUrl,
        httpClient = httpClient,
    )

    fun clearRecordedRequests() = recordedRequests.clear()

    /** A client that decodes JSON like the app's, plus [configure]. */
    fun newHttpClient(configure: HttpClientConfig<*>.() -> Unit = {}): HttpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            register(ContentType.Application.Json, KotlinxSerializationConverter(json))
        }
        configure()
    }

    suspend fun deviceId(): String = deviceIdUseCase().invoke()

    /** KeyVault's `login`: the prelogin picks the KDF, which derives the master key, then the token request. */
    suspend fun keyvaultPasswordLogin(
        email: String,
        password: String,
        twoFactorToken: ServerTwoFactorToken? = null,
        httpClient: HttpClient = this.httpClient,
    ): Pair<PasswordResult, Login> = login(
        deviceIdUseCase = deviceIdUseCase,
        cryptoGenerator = cryptoGenerator,
        base64Service = base64Service,
        httpClient = httpClient,
        json = json,
        env = env,
        twoFactorToken = twoFactorToken,
        clientSecret = null,
        email = email,
        password = password,
    )

    /** Logs in with KeyVault's `login` and assembles the token the way `AddAccountImpl` does. */
    suspend fun keyvaultLogin(
        account: TestAccount,
        twoFactorToken: ServerTwoFactorToken? = null,
    ): KeyVaultSession {
        val (secrets, login) = keyvaultPasswordLogin(
            email = account.email,
            password = account.password,
            twoFactorToken = twoFactorToken,
        )
        val token = BitwardenToken(
            id = cryptoGenerator.uuid(),
            key = BitwardenToken.Key(
                masterKeyBase64 = base64Service.encodeToString(secrets.masterKey),
                passwordKeyBase64 = base64Service.encodeToString(secrets.passwordKey),
                encryptionKeyBase64 = base64Service.encodeToString(secrets.encryptionKey),
                macKeyBase64 = base64Service.encodeToString(secrets.macKey),
            ),
            token = BitwardenToken.Token(
                refreshToken = login.refreshToken,
                accessToken = login.accessToken,
                expirationDate = login.accessTokenExpiryDate,
            ),
            user = BitwardenToken.User(
                email = account.email,
            ),
            env = BitwardenToken.Environment.of(
                model = env,
            ),
        )
        return KeyVaultSession(account = account, secrets = secrets, login = login, token = token, env = env)
    }

    /** `GET /api/sync` through KeyVault's API client. */
    suspend fun keyvaultSync(session: KeyVaultSession): SyncEntity = session.env.api
        .sync(httpClient, session.env, session.login.accessToken)

    /** KeyVault's keys of the user, the profile and every organization of [sync]. */
    fun crypto(session: KeyVaultSession, sync: SyncEntity): BitwardenAccountCrypto {
        val codec = EncStringCodec(
            cipherEncryptor = cipherEncryptor,
            base64Service = base64Service,
        )
        val keyring = BitwardenKeyring.unwrap(
            codec = codec,
            masterKey = BitwardenSymmetricKey.of(session.secrets.encryptionKey + session.secrets.macKey),
            profile = sync.profile,
        )
        return BitwardenAccountCrypto(codec, keyring)
    }

    /** Decrypts the text [cipherText] with the key of [organizationId], or with the user key. */
    fun decryptWith(
        crypto: BitwardenAccountCrypto,
        organizationId: String?,
        cipherText: String,
    ): ByteArray = crypto.codec.open(
        cipherText = cipherText,
        key = crypto.keyring.keyFor(organizationId),
        contentFormat = NativeBitwardenContentFormat.UTF8,
    )

    override fun close() {
        httpClient.close()
    }
}
