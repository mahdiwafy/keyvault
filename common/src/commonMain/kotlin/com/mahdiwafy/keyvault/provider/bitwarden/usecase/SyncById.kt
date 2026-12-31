package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.usecase.SyncById
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.SyncByToken

/**
 * @author Wafy
 */
class SyncByIdImpl(
    private val tokenRepository: ServiceTokenRepository,
    private val syncByToken: SyncByToken,
) : SyncById {
    companion object {
        private const val TAG = "SyncById"
    }

    // Queued work must see newly added, updated, or removed accounts even if
    // the repository's shared list still has a cached snapshot.
    override fun invoke(accountId: AccountId): IO<Boolean> = tokenRepository.getById(accountId)
        .flatMap { token ->
            if (token == null) {
                // We could not find the tokens
                // for this account.
                return@flatMap io(false)
            }

            syncByToken(token)
                .map {
                    // Handled successfully.
                    true
                }
        }
}
