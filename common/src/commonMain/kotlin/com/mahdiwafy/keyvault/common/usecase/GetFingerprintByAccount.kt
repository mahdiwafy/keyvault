package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.AccountId
import kotlinx.coroutines.flow.Flow

interface  GetFingerprintByAccount : (AccountId) -> Flow<String>
