package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.AppVersionLog
import kotlinx.coroutines.flow.Flow

interface GetVersionLog : () -> Flow<List<AppVersionLog>>
