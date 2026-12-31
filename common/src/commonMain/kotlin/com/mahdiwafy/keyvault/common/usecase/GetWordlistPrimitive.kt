package com.mahdiwafy.keyvault.common.usecase

import kotlinx.coroutines.flow.Flow

interface GetWordlistPrimitive : (Long) -> Flow<List<String>>
