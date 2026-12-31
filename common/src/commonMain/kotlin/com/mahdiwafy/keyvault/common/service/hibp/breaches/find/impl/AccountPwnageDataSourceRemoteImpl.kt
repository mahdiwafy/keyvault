package com.mahdiwafy.keyvault.common.service.hibp.breaches.find.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.mutex
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DHibp
import com.mahdiwafy.keyvault.common.model.DHibpC
import com.mahdiwafy.keyvault.common.model.UsernamePwnage
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.hibp.breaches.find.AccountPwnageDataSourceRemote
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.api
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.breach
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.withRefreshableAccessToken
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientProvider
import kotlinx.coroutines.sync.Mutex
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.serialization.json.Json

/**
 * @author Wafy
 */
class AccountPwnageDataSourceRemoteImpl(
    private val tokenRepository: BitwardenTokenRepository,
    private val base64Service: Base64Service,
    private val json: Json,
    private val httpClientProvider: BitwardenHttpClientProvider,
    private val db: VaultDatabaseManager,
) : AccountPwnageDataSourceRemote {
    companion object {
        private const val DEFAULT_RETRY_AFTER_MS = 1000L
    }

    private val mutex = Mutex()

    override fun check(
        accountId: AccountId,
        username: String,
    ): IO<UsernamePwnage> = ioEffect {
        val user = tokenRepository.getById(accountId)
            .bind()
        requireNotNull(user) {
            "Failed to find a token!"
        }

        val breaches = withRefreshableAccessToken(
            base64Service = base64Service,
            httpClient = httpClientProvider.client(user.env.back()),
            json = json,
            db = db,
            user = user,
        ) { latestUser ->
            val serverEnv = latestUser.env.back()
            val accessToken = requireNotNull(latestUser.token).accessToken
            serverEnv.api.hibp.breach(
                httpClient = httpClientProvider.client(serverEnv),
                env = serverEnv,
                token = accessToken,
                username = username,
            )
        }

        val f = breaches
            .map {
                DHibp(
                    title = it.title.orEmpty(),
                    name = it.name.orEmpty(),
                    description = it.description
                        .orEmpty()
                        .replace("^(<br/>|\\s)+".toRegex(), "")
                        .replace("(<br/>|\\s)+$".toRegex(), ""),
                    website = it.domain.orEmpty(),
                    icon = it.logoPath.orEmpty(),
                    count = it.pwnCount,
                    occurredAt = it.breachDate?.atStartOfDayIn(TimeZone.UTC),
                    reportedAt = it.addedDate?.atStartOfDayIn(TimeZone.UTC),
                    dataClasses = it.dataClasses,
                )
            }
        DHibpC(f)
    }.mutex(mutex)
}
