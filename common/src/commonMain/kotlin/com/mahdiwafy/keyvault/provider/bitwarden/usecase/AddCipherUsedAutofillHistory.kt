package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.AddCipherOpenedHistoryRequest
import com.mahdiwafy.keyvault.common.model.CipherHistoryType
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.usecase.AddCipherUsedAutofillHistory

class AddCipherUsedAutofillHistoryImpl(
    private val db: VaultDatabaseManager,
) : AddCipherUsedAutofillHistory {
    companion object {
        private const val TAG = "AddCipherUsedAutofill"
    }

    override fun invoke(request: AddCipherOpenedHistoryRequest) = db
        .mutate(TAG) {
            it.cipherUsageHistoryQueries.insert(
                cipherId = request.cipherId,
                credentialId = null,
                type = CipherHistoryType.USED_AUTOFILL,
                createdAt = request.instant,
            )
            Unit
        }
}
