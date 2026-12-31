package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.flatTap
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.io.measure
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetPurchased
import com.mahdiwafy.keyvault.common.usecase.MarkBackupAsDirty
import com.mahdiwafy.keyvault.common.usecase.SyncById
import com.mahdiwafy.keyvault.common.usecase.premium
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.feature.auth.companion.CompanionBitwardenPayload
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.Dispatchers

class ImportCompanionBitwardenAccountImpl(
    private val getPurchased: GetPurchased,
    private val getAccounts: GetAccounts,
    private val syncById: SyncById,
    private val logRepository: LogRepository,
    private val db: VaultDatabaseManager,
    private val markBackupAsDirty: MarkBackupAsDirty,
) : ImportCompanionBitwardenAccount {
    companion object {
        private const val TAG = "AddAccount.bitwarden.companion"
    }

    override fun invoke(
        payload: CompanionBitwardenPayload,
    ): IO<AccountId> = ioEffect(Dispatchers.Default) {
        val token = BitwardenToken(
            id = Uuid.random().toString(),
            key = BitwardenToken.Key(
                masterKeyBase64 = payload.masterKeyBase64,
                passwordKeyBase64 = payload.passwordKeyBase64,
                encryptionKeyBase64 = payload.encryptionKeyBase64,
                macKeyBase64 = payload.macKeyBase64,
            ),
            token = BitwardenToken.Token(
                refreshToken = payload.refreshToken,
                accessToken = payload.accessToken,
                expirationDate = Instant.parse(payload.accessTokenExpirationDate),
            ),
            user = BitwardenToken.User(
                email = payload.email,
            ),
            env = BitwardenToken.Environment.of(
                payload.env.toServerEnv(),
            ),
        )

        db.mutate(TAG) { database ->
            database.accountQueries.insert(
                accountId = token.id,
                data = token,
            )
        }.bind()
        markBackupAsDirty()
            .bind()

        AccountId(token.id)
    }
        .premium(
            getPurchased = getPurchased,
            predicate = AddAccountUtils.getPremiumAddAccountPredicateIo(
                getAccounts = getAccounts,
            ),
        )
        .flatTap { accountId ->
            syncById(accountId)
                .map { Unit }
        }
        .measure { duration, _ ->
            logRepository.post(TAG, "Imported a companion Bitwarden account in $duration.")
        }
}
