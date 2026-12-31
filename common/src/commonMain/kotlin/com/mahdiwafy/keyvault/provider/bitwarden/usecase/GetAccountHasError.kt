package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DMeta
import com.mahdiwafy.keyvault.common.usecase.GetAccountHasError
import com.mahdiwafy.keyvault.common.usecase.GetMetas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * @author Wafy
 */
class GetAccountHasErrorImpl(
    private val getMetas: GetMetas,
) : GetAccountHasError {
    companion object {
        private const val TAG = "GetAccountHasError.bitwarden"
    }

    override fun invoke(accountId: AccountId): Flow<Boolean> = getMetas()
        .map { metas ->
            metas
                .any {
                    it.accountId == accountId &&
                            it.lastSyncResult is DMeta.LastSyncResult.Failure
                }
        }
        .distinctUntilChanged()
}
