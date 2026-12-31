package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DGpgUsageHistory
import com.mahdiwafy.keyvault.common.model.GpgUsageHistoryMode
import kotlinx.coroutines.flow.Flow

interface GetGpgUsageHistory : (GpgUsageHistoryMode) -> Flow<List<DGpgUsageHistory>>
