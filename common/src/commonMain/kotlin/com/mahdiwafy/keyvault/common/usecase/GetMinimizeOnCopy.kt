package com.mahdiwafy.keyvault.common.usecase

import kotlinx.coroutines.flow.Flow

interface GetMinimizeOnCopy : () -> Flow<Boolean>
