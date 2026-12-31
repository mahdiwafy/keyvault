package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DWatchtowerAlert
import kotlinx.coroutines.flow.Flow

interface GetWatchtowerAlerts : () -> Flow<List<DWatchtowerAlert>>
