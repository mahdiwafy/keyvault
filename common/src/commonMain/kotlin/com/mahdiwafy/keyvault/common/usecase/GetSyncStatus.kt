package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DSyncStatus
import kotlinx.coroutines.flow.Flow

interface GetSyncStatus : () -> Flow<DSyncStatus>
