package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DSshUsageHistory
import com.mahdiwafy.keyvault.common.model.SshUsageHistoryMode
import kotlinx.coroutines.flow.Flow

interface GetSshUsageHistory : (SshUsageHistoryMode) -> Flow<List<DSshUsageHistory>>
