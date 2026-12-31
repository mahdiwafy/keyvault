package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import arrow.core.Either
import com.mahdiwafy.keyvault.common.exception.AuthRequestNotApprovableException
import com.mahdiwafy.keyvault.common.exception.HttpException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.runCatchingNonFatal
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DAuthRequest
import com.mahdiwafy.keyvault.common.service.authrequest.AuthRequestRemoteDataSource
import com.mahdiwafy.keyvault.common.service.authrequest.AuthRequestRepository
import com.mahdiwafy.keyvault.common.service.crypto.CipherEncryptor
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.service.wordlist.WordlistService
import com.mahdiwafy.keyvault.common.usecase.DeviceIdUseCase
import com.mahdiwafy.keyvault.common.usecase.GetAuthRequestById
import com.mahdiwafy.keyvault.common.usecase.GetAuthRequests
import com.mahdiwafy.keyvault.common.usecase.RefreshAuthRequests
import com.mahdiwafy.keyvault.common.usecase.RespondToAuthRequest
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenProfile
import com.mahdiwafy.keyvault.nativecrypto.NativeCryptoPrimitives
import com.mahdiwafy.keyvault.nativecrypto.NativeRsaOaepHash
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.ServerEnvApi
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.api
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.list
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.pending
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.respond
import com.mahdiwafy.keyvault.provider.bitwarden.entity.AuthRequestEntity
import com.mahdiwafy.keyvault.provider.bitwarden.entity.request.AuthRequestUpdateRequest
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenProfileRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientProvider
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.withRefreshableAccessToken
import io.ktor.client.HttpClient
import io.ktor.http.HttpStatusCode
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class GetAuthRequestsImpl internal constructor(
    private val authRequestRepository: AuthRequestRepository,
) : GetAuthRequests {
    override fun invoke(
        accountId: AccountId,
    ): Flow<Either<Throwable, List<DAuthRequest>>> = authRequestRepository
        .observe(accountId)
}

class GetAuthRequestByIdImpl internal constructor(
    private val authRequestRepository: AuthRequestRepository,
) : GetAuthRequestById {
    override fun invoke(
        accountId: AccountId,
        requestId: String,
    ): Flow<Either<Throwable, DAuthRequest?>> = authRequestRepository
        .observe(accountId)
        .map { result ->
            result.map { requests ->
                requests.firstOrNull { request -> request.id == requestId }
            }
        }
        .distinctUntilChanged()
}

class RefreshAuthRequestsImpl internal constructor(
    private val authRequestRepository: AuthRequestRepository,
) : RefreshAuthRequests {
    override fun invoke(
        accountId: AccountId,
    ): IO<Unit> = ioEffect {
        authRequestRepository.refresh(accountId)
    }
}

class RespondToAuthRequestImpl internal constructor(
    private val client: BitwardenAuthRequestClient,
    private val authRequestRepository: AuthRequestRepository,
) : RespondToAuthRequest {
    override fun invoke(
        request: DAuthRequest,
        approve: Boolean,
    ): IO<Unit> = ioEffect {
        val key = if (approve) {
            val pending = authRequestRepository.refresh(request.accountId)
            approvalKey(
                request = request,
                pending = pending,
                now = Clock.System.now(),
            ) { publicKey ->
                client.encryptUserKey(request.accountId, publicKey)
            }
        } else {
            // A denial carries no key. Vaultwarden still requires
            // the field, so send an empty one.
            ""
        }
        val result = runCatchingNonFatal {
            client.respond(
                accountId = request.accountId,
                requestId = request.id,
                key = key,
                approve = approve,
            )
        }
        // Load the requests again, so the screens let go
        // of the answered request.
        runCatchingNonFatal {
            authRequestRepository.refresh(request.accountId)
        }
        result.getOrThrow()
    }
}

/**
 * Returns the user key to approve the [request] with, encrypted to the
 * public key of the request as shown to the user. Throws if the [pending]
 * requests the server lists now do not hold the request with that key.
 */
internal suspend fun approvalKey(
    request: DAuthRequest,
    pending: List<DAuthRequest>,
    now: Instant,
    encryptUserKey: suspend (publicKey: String) -> String,
): String {
    val status = request.status(pending, now)
    if (status != DAuthRequest.Status.PENDING) {
        throw AuthRequestNotApprovableException(status)
    }
    // The user compared the fingerprint phrase of this key.
    return encryptUserKey(request.publicKey)
}

/**
 * Talks to the `auth-requests` endpoints of the server of a
 * Bitwarden account.
 */
class BitwardenAuthRequestClient(
    private val tokenRepository: BitwardenTokenRepository,
    private val profileRepository: BitwardenProfileRepository,
    private val deviceIdUseCase: DeviceIdUseCase,
    private val cryptoGenerator: CryptoGenerator,
    private val wordlistService: WordlistService,
    private val base64Service: Base64Service,
    private val json: Json,
    private val httpClientProvider: BitwardenHttpClientProvider,
    private val db: VaultDatabaseManager,
) : AuthRequestRemoteDataSource {
    private class Session(
        val api: ServerEnvApi.AuthRequests,
        val env: ServerEnv,
        val httpClient: HttpClient,
        val accessToken: String,
    )

    override suspend fun list(
        accountId: AccountId,
    ): List<DAuthRequest> {
        val entities = withSession(accountId) { session ->
            try {
                session.api.pending(
                    httpClient = session.httpClient,
                    env = session.env,
                    token = session.accessToken,
                )
            } catch (e: HttpException) {
                // A server without the `pending` endpoint answers 404, or
                // 400 if it reads `pending` as a request id. Its full list
                // also holds the answered requests, the caller drops them.
                if (e.statusCode != HttpStatusCode.NotFound &&
                    e.statusCode != HttpStatusCode.BadRequest
                ) {
                    throw e
                }
                session.api.list(
                    httpClient = session.httpClient,
                    env = session.env,
                    token = session.accessToken,
                )
            }.data
        }
        val profile = getProfile(accountId)
        val wordList = wordlistService.get().bind()
        // A request with an unreadable public key can not be
        // approved; leave it out instead of failing the list.
        return entities.mapNotNull { entity ->
            runCatchingNonFatal { entity.toDomain(accountId, profile, wordList) }
                .getOrNull()
        }
    }

    internal suspend fun respond(
        accountId: AccountId,
        requestId: String,
        key: String,
        approve: Boolean,
    ) {
        val model = AuthRequestUpdateRequest(
            key = key,
            deviceIdentifier = deviceIdUseCase().bind(),
            requestApproved = approve,
        )
        withSession(accountId) { session ->
            session.api.respond(
                httpClient = session.httpClient,
                env = session.env,
                token = session.accessToken,
                id = requestId,
                model = model,
            )
        }
    }

    /**
     * Encrypts the user key of the account to the public key of
     * a request, base64 encoded, in the format the server expects.
     */
    internal suspend fun encryptUserKey(
        accountId: AccountId,
        publicKeyBase64: String,
    ): String {
        val profile = getProfile(accountId)
        val userKey = base64Service.decode(profile.keyBase64)
        val encryptedKey = try {
            NativeCryptoPrimitives.rsaOaepEncrypt(
                publicKeySpki = base64Service.decode(publicKeyBase64),
                plaintext = userKey,
                hash = NativeRsaOaepHash.SHA_1,
            )
        } finally {
            userKey.fill(0)
        }
        val type = CipherEncryptor.Type.Rsa2048_OaepSha1_B64.type
        return type + "." + base64Service.encodeToString(encryptedKey)
    }

    private fun AuthRequestEntity.toDomain(
        accountId: AccountId,
        profile: BitwardenProfile,
        wordList: List<String>,
    ) = DAuthRequest(
        id = id,
        accountId = accountId,
        requestDeviceIdentifier = requestDeviceIdentifier,
        deviceType = requestDeviceType,
        ipAddress = requestIpAddress,
        creationDate = creationDate,
        responseDate = responseDate,
        approved = requestApproved == true,
        publicKey = publicKey,
        fingerprint = cryptoGenerator.fingerprintPhrase(
            publicKey = base64Service.decode(publicKey),
            // Use the email in lower case, so the case it was
            // stored or typed in does not change the phrase.
            info = profile.email.lowercase(),
            wordList = wordList,
        ),
    )

    private suspend fun getProfile(
        accountId: AccountId,
    ): BitwardenProfile = profileRepository
        .getById(accountId)
        .first()
        .let { requireNotNull(it) { "Profile not found." } }

    private suspend fun <T> withSession(
        accountId: AccountId,
        block: suspend (Session) -> T,
    ): T {
        val token = tokenRepository.getById(accountId).bind()
        requireNotNull(token) { "Account not found." }
        return withRefreshableAccessToken(
            base64Service = base64Service,
            httpClient = httpClientProvider.client(token.env.back()),
            json = json,
            db = db,
            user = token,
        ) { latestUser ->
            val env = latestUser.env.back()
            val session = Session(
                api = env.api.authRequests,
                env = env,
                httpClient = httpClientProvider.client(env),
                accessToken = requireNotNull(latestUser.token).accessToken,
            )
            block(session)
        }
    }
}
