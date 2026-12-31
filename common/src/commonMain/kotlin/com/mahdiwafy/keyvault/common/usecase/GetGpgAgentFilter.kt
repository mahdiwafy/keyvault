package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.GpgAgentFilter
import kotlinx.coroutines.flow.Flow

interface GetGpgAgentFilter : () -> Flow<GpgAgentFilter>
