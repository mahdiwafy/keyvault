package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.SshAgentFilter
import kotlinx.coroutines.flow.Flow

interface GetSshAgentFilter : () -> Flow<SshAgentFilter>

