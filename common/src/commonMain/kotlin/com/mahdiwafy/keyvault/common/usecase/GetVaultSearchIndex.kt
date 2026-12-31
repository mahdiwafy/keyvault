package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.feature.home.vault.search.engine.VaultSearchIndex
import kotlinx.coroutines.flow.Flow

interface GetVaultSearchIndex {
    operator fun invoke(
        surface: String? = null,
    ): Flow<VaultSearchIndex>
}
