package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.CipherOpenedHistoryMode
import com.mahdiwafy.keyvault.common.model.DCipherOpenedHistory
import kotlinx.coroutines.flow.Flow

interface GetCipherOpenedHistory : (CipherOpenedHistoryMode) -> Flow<List<DCipherOpenedHistory>>
