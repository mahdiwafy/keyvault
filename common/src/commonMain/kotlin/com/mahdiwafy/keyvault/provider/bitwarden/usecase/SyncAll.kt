package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.io.parallel
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.usecase.SyncAll
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.SyncByToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/**
 * @author Wafy
 */
class SyncAllImpl(
    private val logRepository: LogRepository,
    private val tokenRepository: ServiceTokenRepository,
    private val syncByToken: SyncByToken,
) : SyncAll {
    companion object {
        private const val TAG = "SyncAll"
    }

    override fun invoke() = tokenRepository.getSnapshot()
        .flatMap { tokens ->
            logRepository.post(
                tag = TAG,
                message = "Loaded ${tokens.size} accounts from the store.",
            )

            // Sync all of the accounts simultaneously, on errors do not
            // interrupt other io-es.
            tokens
                .map { token ->
                    syncByToken(token)
                        .attempt()
                        .map { either ->
                            val accountId = AccountId(token.id)
                            accountId to either
                        }
                }
                .parallel(Dispatchers.IO)
                .map { list ->
                    list.toMap()
                }
        }
}
