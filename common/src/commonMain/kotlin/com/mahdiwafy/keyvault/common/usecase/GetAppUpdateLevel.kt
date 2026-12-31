package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.AppUpdateLevel
import kotlinx.coroutines.flow.Flow

interface GetAppUpdateLevel : () -> Flow<AppUpdateLevel>
