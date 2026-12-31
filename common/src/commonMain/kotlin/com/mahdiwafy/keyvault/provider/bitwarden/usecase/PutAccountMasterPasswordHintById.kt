package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.PutAccountMasterPasswordHintById
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenProfile
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.core.store.bitwarden.KeePassToken
import com.mahdiwafy.keyvault.core.store.bitwarden.masterPasswordHint
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.api
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.profile
import com.mahdiwafy.keyvault.provider.bitwarden.entity.ProfileRequestEntity
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenProfileRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.withRefreshableAccessToken
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientProvider
import kotlinx.serialization.json.Json

/**
 * @author Wafy
 */
class PutAccountMasterPasswordHintByIdImpl internal constructor(
    logRepository: LogRepository,
    tokenRepository: ServiceTokenRepository,
    profileRepository: BitwardenProfileRepository,
    putBitwardenAccountMasterPasswordHintById: PutBitwardenAccountMasterPasswordHintByIdImpl,
    putKeePassAccountMasterPasswordHintById: PutKeePassAccountMasterPasswordHintById,
) : PutAccountMasterPasswordHintById {
    companion object {
        private const val TAG = "PutAccountMasterPasswordHintById"
    }

    private val putAccountMasterPasswordHintById = PutAccountSettingById<String?>(
        logRepository = logRepository,
        tokenRepository = tokenRepository,
        profileRepository = profileRepository,
        tag = TAG,
        changeLogSubject = "account master password hint",
        putBitwarden = { passwordHint, token, profile ->
            putBitwardenAccountMasterPasswordHintById(
                passwordHint = passwordHint,
                token = token,
                profile = profile,
            )
        },
        putKeePass = { passwordHint, token, profile ->
            putKeePassAccountMasterPasswordHintById(
                passwordHint = passwordHint,
                token = token,
                profile = profile,
            )
        },
        putNative = { _, _, _ ->
            ioEffect {
                // A native account has no master password of its own,
                // so it has no hint either, as a KeePass account.
                val msg = "Setting master password hint is not supported on the " +
                        "native account!"
                throw UnsupportedOperationException(msg)
            }
        },
    )

    override fun invoke(
        request: Map<AccountId, String?>,
    ): IO<Unit> = putAccountMasterPasswordHintById(request)
}

internal class PutBitwardenAccountMasterPasswordHintByIdImpl(
    private val base64Service: Base64Service,
    private val json: Json,
    private val httpClientProvider: BitwardenHttpClientProvider,
    private val db: VaultDatabaseManager,
) {
    operator fun invoke(
        passwordHint: String?,
        token: BitwardenToken,
        profile: BitwardenProfile,
    ) = ioEffect {
        val request = ProfileRequestEntity(
            culture = profile.culture.takeIf { it.isNotBlank() },
            name = profile.name.takeIf { it.isNotBlank() },
            masterPasswordHint = passwordHint,
        )
        withRefreshableAccessToken(
            base64Service = base64Service,
            httpClient = httpClientProvider.client(token.env.back()),
            json = json,
            db = db,
            user = token,
        ) { latestUser ->
            val serverEnv = latestUser.env.back()
            val accessToken = requireNotNull(latestUser.token).accessToken
            serverEnv.api.accounts.profile(
                httpClient = httpClientProvider.client(serverEnv),
                env = serverEnv,
                token = accessToken,
                model = request,
            )
        }

        // TODO: Instead of using cached profile model, use the one returned
        //  from the avatar update call.
        db.updateProfileField(profile) { BitwardenProfile.masterPasswordHint.set(it, passwordHint) }
    }
}

internal interface PutKeePassAccountMasterPasswordHintById {
    operator fun invoke(
        passwordHint: String?,
        token: KeePassToken,
        profile: BitwardenProfile,
    ): IO<Unit>
}

internal class PutKeePassAccountMasterPasswordHintByIdImpl :
    PutKeePassAccountMasterPasswordHintById {
    override operator fun invoke(
        passwordHint: String?,
        token: KeePassToken,
        profile: BitwardenProfile,
    ) = ioEffect {
        val msg = "Setting master password hint is not supported on the " +
                "KeePass database!"
        throw UnsupportedOperationException(msg)
    }
}
