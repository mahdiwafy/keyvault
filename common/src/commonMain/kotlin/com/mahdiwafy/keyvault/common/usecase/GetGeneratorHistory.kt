package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DGeneratorHistory
import kotlinx.coroutines.flow.Flow

interface GetGeneratorHistory : () -> Flow<List<DGeneratorHistory>>
