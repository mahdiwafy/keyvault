package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.PutAccountColorById
import com.mahdiwafy.keyvault.common.model.ArgbColor
import com.mahdiwafy.keyvault.common.util.toHex
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenProfile
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.api
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.avatar
import com.mahdiwafy.keyvault.provider.bitwarden.entity.AvatarRequestEntity
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenProfileRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.withRefreshableAccessToken
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientProvider
import kotlinx.serialization.json.Json

class PutAccountColorByIdImpl internal constructor(
    db: VaultDatabaseManager,
    logRepository: LogRepository,
    tokenRepository: ServiceTokenRepository,
    profileRepository: BitwardenProfileRepository,
    putBitwardenAccountColorById: PutBitwardenAccountColorByIdImpl,
) : PutAccountColorById {
    companion object {
        private const val TAG = "PutAccountColor"
    }

    private val putAccountColorById = PutAccountSettingById<ArgbColor>(
        logRepository = logRepository,
        tokenRepository = tokenRepository,
        profileRepository = profileRepository,
        tag = TAG,
        changeLogSubject = "account color",
        putBitwarden = { color, token, profile ->
            putBitwardenAccountColorById(
                color = color,
                token = token,
                profile = profile,
            )
        },
        putNative = { color, _, profile ->
            // Local to the profile row: nothing is sent anywhere.
            ioEffect { db.updateProfileField(profile) { BitwardenProfile.avatarColor.set(it, color.toHex()) } }
        },
    )

    override fun invoke(
        request: Map<AccountId, ArgbColor>,
    ): IO<Unit> = putAccountColorById(request)
}

internal class PutBitwardenAccountColorByIdImpl(
    private val base64Service: Base64Service,
    private val json: Json,
    private val httpClientProvider: BitwardenHttpClientProvider,
    private val db: VaultDatabaseManager,
) {
    operator fun invoke(
        color: ArgbColor,
        token: BitwardenToken,
        profile: BitwardenProfile,
    ) = ioEffect {
        val colorHexString = color.toHex()

        val request = AvatarRequestEntity(
            avatarColor = colorHexString,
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
            serverEnv.api.accounts.avatar(
                httpClient = httpClientProvider.client(serverEnv),
                env = serverEnv,
                token = accessToken,
                model = request,
            )
        }

        // TODO: Instead of using cached profile model, use the one returned
        //  from the avatar update call.
        db.updateProfileField(profile) { BitwardenProfile.avatarColor.set(it, colorHexString) }
    }
}
