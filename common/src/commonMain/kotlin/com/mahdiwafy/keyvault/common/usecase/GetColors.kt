package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.AppColors
import kotlinx.coroutines.flow.Flow

interface GetColors : () -> Flow<AppColors?>
