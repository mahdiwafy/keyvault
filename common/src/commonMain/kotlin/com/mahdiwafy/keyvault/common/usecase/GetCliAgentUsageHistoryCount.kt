package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.CliAgentUsageHistoryClient
import kotlinx.coroutines.flow.Flow

interface GetCliAgentUsageHistoryCount : (CliAgentUsageHistoryClient) -> Flow<Long>
