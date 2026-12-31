package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.GpgKeyserverConfig
import kotlinx.coroutines.flow.Flow

interface GetGpgKeyserverConfig : () -> Flow<GpgKeyserverConfig>
