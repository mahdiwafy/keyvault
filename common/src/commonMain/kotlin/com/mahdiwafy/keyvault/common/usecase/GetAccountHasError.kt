package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.AccountId
import kotlinx.coroutines.flow.Flow

interface GetAccountHasError : (AccountId) -> Flow<Boolean>
