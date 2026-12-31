package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.Log
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

interface GetInMemoryLogs : () -> Flow<ImmutableList<Log>>
