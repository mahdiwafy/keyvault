package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.feature.home.vault.search.query.VaultSearchQualifierCatalog
import kotlinx.coroutines.flow.Flow

interface GetVaultSearchQualifierCatalog : () -> Flow<VaultSearchQualifierCatalog>
