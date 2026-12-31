package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.CliAgentUsageHistoryMode
import com.mahdiwafy.keyvault.common.model.DCliAgentUsageHistory
import kotlinx.coroutines.flow.Flow

interface GetCliAgentUsageHistory : (CliAgentUsageHistoryMode) -> Flow<List<DCliAgentUsageHistory>>
