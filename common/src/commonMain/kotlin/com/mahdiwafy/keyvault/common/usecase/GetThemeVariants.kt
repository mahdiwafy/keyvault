package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.AppTheme
import kotlinx.coroutines.flow.Flow

interface GetThemeVariants : () -> Flow<List<AppTheme?>>
