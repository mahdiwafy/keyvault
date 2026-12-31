package com.mahdiwafy.keyvault.common.usecase

import kotlinx.coroutines.flow.Flow

interface GetLocaleVariants : () -> Flow<List<String?>>
