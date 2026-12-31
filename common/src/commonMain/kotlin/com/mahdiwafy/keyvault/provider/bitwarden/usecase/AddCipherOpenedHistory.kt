package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.AddCipherOpenedHistoryRequest
import com.mahdiwafy.keyvault.common.model.CipherHistoryType
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.usecase.AddCipherOpenedHistory

class AddCipherOpenedHistoryImpl(
    private val db: VaultDatabaseManager,
) : AddCipherOpenedHistory {
    companion object {
        private const val TAG = "AddCipherOpened"
    }

    override fun invoke(request: AddCipherOpenedHistoryRequest) = db
        .mutate(TAG) {
            it.cipherUsageHistoryQueries.insert(
                cipherId = request.cipherId,
                credentialId = null,
                type = CipherHistoryType.OPENED,
                createdAt = request.instant,
            )
            Unit
        }
}
