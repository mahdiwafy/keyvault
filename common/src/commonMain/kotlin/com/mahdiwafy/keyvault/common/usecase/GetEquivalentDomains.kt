package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DEquivalentDomains
import kotlinx.coroutines.flow.Flow

interface GetEquivalentDomains : () -> Flow<List<DEquivalentDomains>>
