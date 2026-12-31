package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.VaultState
import kotlinx.coroutines.flow.Flow

interface UnlockUseCase : () -> Flow<VaultState>
