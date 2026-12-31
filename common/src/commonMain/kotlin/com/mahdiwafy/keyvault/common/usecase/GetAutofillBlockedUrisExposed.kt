package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DGlobalUrlBlock
import kotlinx.coroutines.flow.Flow

interface GetAutofillBlockedUrisExposed : () -> Flow<List<DGlobalUrlBlock>>
