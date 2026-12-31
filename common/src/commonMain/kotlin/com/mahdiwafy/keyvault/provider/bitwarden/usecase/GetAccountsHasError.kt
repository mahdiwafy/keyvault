package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DMeta
import com.mahdiwafy.keyvault.common.usecase.GetAccountsHasError
import com.mahdiwafy.keyvault.common.usecase.GetMetas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * @author Wafy
 */
class GetAccountsHasErrorImpl(
    private val getMetas: GetMetas,
) : GetAccountsHasError {
    companion object {
        private const val TAG = "GetAccountsHasError.bitwarden"
    }

    override fun invoke(): Flow<Boolean> = getMetas()
        .map { metas ->
            metas
                .any { it.lastSyncResult is DMeta.LastSyncResult.Failure }
        }
        .distinctUntilChanged()
}
