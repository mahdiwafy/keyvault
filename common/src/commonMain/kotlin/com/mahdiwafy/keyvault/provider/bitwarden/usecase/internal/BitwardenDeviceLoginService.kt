package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.exception.Readable
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.crypto.CipherEncryptor
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.crypto.KeyPairGenerator
import com.mahdiwafy.keyvault.common.service.crypto.SshKeyPkcs8Exporter
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.service.text.url
import com.mahdiwafy.keyvault.common.service.wordlist.WordlistService
import com.mahdiwafy.keyvault.common.usecase.DeviceIdUseCase
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.nativecrypto.NativeCryptoPrimitives
import com.mahdiwafy.keyvault.nativecrypto.NativeRsaOaepHash
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv
import com.mahdiwafy.keyvault.provider.bitwarden.ServerTwoFactorToken
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.api
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.create
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.requestEmailCode
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.response
import com.mahdiwafy.keyvault.provider.bitwarden.api.postConnectToken
import com.mahdiwafy.keyvault.provider.bitwarden.crypto.BitwardenSymmetricKey
import com.mahdiwafy.keyvault.provider.bitwarden.entity.TwoFactorEmailRequestEntity
import com.mahdiwafy.keyvault.provider.bitwarden.entity.request.AuthRequestCreateRequest
import com.mahdiwafy.keyvault.provider.bitwarden.entity.toDomain
import com.mahdiwafy.keyvault.provider.bitwarden.model.PasswordResult
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientProvider
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.fingerprintPhrase
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import io.ktor.client.request.header
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json

/** The other device denied the login request. */
class DeviceLoginDeniedException :
    IllegalStateException("The login request was denied on the other device"),
    Readable {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.device_login_denied)
}

/** The login request expired before it was approved. */
class DeviceLoginExpiredException :
    IllegalStateException("The login request expired before it was approved"),
    Readable {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.device_login_expired)
}

/**
 * A pending login-with-device request created by this device.
 * Holds the ephemeral private key; never persisted.
 */
class DeviceLoginRequest internal constructor(
    val env: ServerEnv,
    val email: String,
    val requestId: String,
    /** Shown here and on the approving device; they must match. */
    val fingerprint: String,
    internal val accessCode: String,
    internal val privateKeyPkcs8: ByteArray,
) {
    override fun toString() = "DeviceLoginRequest(id=$requestId, [redacted])"
}

sealed interface DeviceLoginPoll {
    /** Not answered yet; keep polling. */
    data object Pending : DeviceLoginPoll

    /** Approved and signed in. */
    data class SignedIn(val accountId: AccountId) : DeviceLoginPoll
}

/**
 * Login with device (auth request), the requesting side. The
 * approving side is `RespondToAuthRequest`.
 *
 * Flow, as the official clients do it:
 * 1. `POST /api/auth-requests` with the email, an ephemeral RSA
 *    public key, this device's identifier and a one-time access
 *    code. The server only accepts a device identifier it already
 *    knows for the account, so this device must have signed in
 *    with the master password (or SSO) at least once before;
 *    Vaultwarden enforces the same check since 1.32.5.
 * 2. Poll `GET /api/auth-requests/{id}/response?accessCode=...`
 *    until the other device approves. The answer then holds the
 *    user key encrypted to the ephemeral public key.
 * 3. Exchange the access code at `POST /identity/connect/token`
 *    (`grant_type=password`, `password=<access code>`,
 *    `authRequest=<id>`); two-step login still applies.
 *
 * No master password is entered, so the account is saved with the
 * user key itself (see `BitwardenToken.Key.userKeyBase64`).
 */
class BitwardenDeviceLoginService(
    private val deviceIdUseCase: DeviceIdUseCase,
    private val cryptoGenerator: CryptoGenerator,
    private val base64Service: Base64Service,
    private val keyPairGenerator: KeyPairGenerator,
    private val pkcs8Exporter: SshKeyPkcs8Exporter,
    private val wordlistService: WordlistService,
    private val httpClientProvider: BitwardenHttpClientProvider,
    private val json: Json,
    private val tokenRepository: BitwardenTokenRepository,
    private val saveAccount: SaveBitwardenAccount,
) {
    fun start(
        env: ServerEnv,
        email: String,
    ): IO<DeviceLoginRequest> = ioEffect(Dispatchers.Default) {
        val normalizedEmail = email.trim().lowercase()
        // Ephemeral RSA-2048 key pair for this request only. The
        // approving device encrypts the user key to its public key
        // (RSA-OAEP-SHA1, EncString type 4).
        val keyPair = keyPairGenerator.populate(
            keyPairGenerator.rsa(KeyPairGenerator.RsaLength.B2048),
        )
        val privateKeyPkcs8 = pkcs8Exporter
            .exportPkcs8(keyPair.privateKey.ssh, keyPair.publicKey.ssh)
            ?.der
            ?: throw IllegalStateException("Could not create a login request key")
        val publicKeySpki = NativeCryptoPrimitives
            .rsaPublicKeySpkiFromPkcs8(privateKeyPkcs8)
        val accessCode = base64Service
            .encodeToString(cryptoGenerator.seed(ACCESS_CODE_BYTES))
            .let(base64Service::url)
        val created = env.api.authRequests.create(
            httpClient = httpClientProvider.client(env),
            env = env,
            model = AuthRequestCreateRequest(
                email = normalizedEmail,
                publicKey = base64Service.encodeToString(publicKeySpki),
                deviceIdentifier = deviceIdUseCase().bind(),
                accessCode = accessCode,
            ),
        )
        val wordList = wordlistService.get().bind()
        DeviceLoginRequest(
            env = env,
            email = normalizedEmail,
            requestId = created.id,
            // Same phrase the approving side computes for this
            // request: the email is the fingerprint info.
            fingerprint = cryptoGenerator.fingerprintPhrase(
                publicKey = publicKeySpki,
                info = normalizedEmail,
                wordList = wordList,
            ),
            accessCode = accessCode,
            privateKeyPkcs8 = privateKeyPkcs8,
        )
    }

    /**
     * One poll of [request]. On approval, signs in (with
     * [twoFactorToken] when two-step login already challenged) and
     * saves the account. Throws [DeviceLoginDeniedException] on
     * denial and the server error on expiry/unknown request.
     */
    fun poll(
        accountId: String?,
        request: DeviceLoginRequest,
        twoFactorToken: ServerTwoFactorToken? = null,
    ): IO<DeviceLoginPoll> = ioEffect(Dispatchers.Default) {
        val answer = request.env.api.authRequests.response(
            httpClient = httpClientProvider.client(request.env),
            env = request.env,
            id = request.requestId,
            accessCode = request.accessCode,
        )
        when {
            answer.requestApproved == false && answer.responseDate != null ->
                throw DeviceLoginDeniedException()

            answer.requestApproved != true || answer.key.isNullOrBlank() ->
                DeviceLoginPoll.Pending

            else -> DeviceLoginPoll.SignedIn(
                complete(accountId, request, answer.key, twoFactorToken),
            )
        }
    }

    /** Resends the email two-step code; no master password is known here. */
    fun resendEmail(request: DeviceLoginRequest): IO<Unit> = ioEffect {
        request.env.api.twoFactor.requestEmailCode(
            httpClient = httpClientProvider.client(request.env),
            env = request.env,
            model = TwoFactorEmailRequestEntity(
                email = request.email,
                deviceIdentifier = deviceIdUseCase().bind(),
            ),
        )
    }

    private suspend fun complete(
        accountId: String?,
        request: DeviceLoginRequest,
        encryptedUserKey: String,
        twoFactorToken: ServerTwoFactorToken?,
    ): AccountId {
        if (accountId == null) {
            tokenRepository.requireNewAccount(request.email, request.env)
        }
        val userKey = decryptDeviceLoginUserKey(base64Service, request.privateKeyPkcs8, encryptedUserKey)
        try {
            val login = httpClientProvider.client(request.env)
                .postConnectToken(
                    json = json,
                    env = request.env,
                    deviceId = deviceIdUseCase().bind(),
                    twoFactorToken = twoFactorToken,
                    route = "get-token-auth-request",
                    configure = {
                        val emailBase64 = base64Service
                            .encodeToString(request.email)
                            .let(base64Service::url)
                        header("Auth-Email", emailBase64)
                    },
                ) { persona ->
                    append("grant_type", "password")
                    append("username", request.email)
                    // The access code stands in for the password hash.
                    append("password", request.accessCode)
                    append("authRequest", request.requestId)
                    append("client_id", persona.clientId)
                }
                .toDomain()
            val token = base64Service.bitwardenToken(
                id = accountId ?: cryptoGenerator.uuid(),
                // No master password: empty placeholders, the user
                // key itself is what unlocks this account.
                secrets = PasswordResult(
                    masterKey = ByteArray(0),
                    passwordKey = ByteArray(0),
                    encryptionKey = ByteArray(0),
                    macKey = ByteArray(0),
                ),
                login = login,
                email = request.email,
                env = request.env,
                userKey = userKey,
            )
            return saveAccount({ token }, existingAccountId = accountId).bind()
        } finally {
            userKey.fill(0)
        }
    }

    private companion object {
        const val ACCESS_CODE_BYTES = 32
    }
}

/**
 * Decrypts the user key an approving device encrypted to the
 * ephemeral public key of a login-with-device request.
 * EncString form: "<type>.<base64>". Approving clients use
 * RSA-OAEP-SHA1 (type 4); SHA256 (type 3) is accepted too.
 */
internal fun decryptDeviceLoginUserKey(
    base64Service: Base64Service,
    privateKeyPkcs8: ByteArray,
    encryptedUserKey: String,
): ByteArray {
    val type = encryptedUserKey.substringBefore('.')
    val hash = when (type) {
        CipherEncryptor.Type.Rsa2048_OaepSha1_B64.type -> NativeRsaOaepHash.SHA_1
        CipherEncryptor.Type.Rsa2048_OaepSha256_B64.type -> NativeRsaOaepHash.SHA_256
        else -> throw IllegalStateException(
            "Unsupported login request key type: $type",
        )
    }
    val ciphertext = base64Service.decode(
        encryptedUserKey.substringAfter('.', missingDelimiterValue = ""),
    )
    val userKey = NativeCryptoPrimitives.rsaOaepDecrypt(
        privateKeyPkcs8 = privateKeyPkcs8,
        ciphertext = ciphertext,
        hash = hash,
    )
    if (!BitwardenSymmetricKey.isUserKey(userKey)) {
        userKey.fill(0)
        throw IllegalStateException("The approved key is not a user key")
    }
    return userKey
}
