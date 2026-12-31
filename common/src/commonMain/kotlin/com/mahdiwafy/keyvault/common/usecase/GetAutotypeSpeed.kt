package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.AutotypeSpeed
import kotlinx.coroutines.flow.Flow

interface GetAutotypeSpeed : () -> Flow<AutotypeSpeed>
