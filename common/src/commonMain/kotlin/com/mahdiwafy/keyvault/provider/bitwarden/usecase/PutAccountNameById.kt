package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.PutAccountNameById
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenProfile
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.api
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.profile
import com.mahdiwafy.keyvault.provider.bitwarden.entity.ProfileRequestEntity
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenProfileRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.withRefreshableAccessToken
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientProvider
import kotlinx.serialization.json.Json

class PutAccountNameByIdImpl internal constructor(
    db: VaultDatabaseManager,
    logRepository: LogRepository,
    tokenRepository: ServiceTokenRepository,
    profileRepository: BitwardenProfileRepository,
    putBitwardenAccountNameById: PutBitwardenAccountNameByIdImpl,
) : PutAccountNameById {
    companion object {
        private const val TAG = "PutAccountNameById"
    }

    private val putAccountNameById = PutAccountSettingById<String>(
        logRepository = logRepository,
        tokenRepository = tokenRepository,
        profileRepository = profileRepository,
        tag = TAG,
        changeLogSubject = "account name",
        putBitwarden = { accountName, token, profile ->
            putBitwardenAccountNameById(
                accountName = accountName,
                token = token,
                profile = profile,
            )
        },
        putNative = { accountName, _, profile ->
            // Local to the profile row: nothing is sent anywhere.
            ioEffect { db.updateProfileField(profile) { it.copy(name = accountName, useNativePersonName = false) } }
        },
    )

    override fun invoke(
        request: Map<AccountId, String>,
    ): IO<Unit> = putAccountNameById(request)
}

internal class PutBitwardenAccountNameByIdImpl(
    private val base64Service: Base64Service,
    private val json: Json,
    private val httpClientProvider: BitwardenHttpClientProvider,
    private val db: VaultDatabaseManager,
) {
    operator fun invoke(
        accountName: String,
        token: BitwardenToken,
        profile: BitwardenProfile,
    ) = ioEffect {
        val request = ProfileRequestEntity(
            culture = profile.culture.takeIf { it.isNotBlank() },
            name = accountName,
            masterPasswordHint = profile.masterPasswordHint?.takeIf { it.isNotBlank() },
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
        db.updateProfileField(profile) { BitwardenProfile.name.set(it, accountName) }
    }
}
