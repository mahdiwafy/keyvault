package com.mahdiwafy.keyvault.common.service.filter

import com.mahdiwafy.keyvault.common.model.DCipherFilter
import kotlinx.coroutines.flow.Flow

interface GetCipherFilters : () -> Flow<List<DCipherFilter>>
