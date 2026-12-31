package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.AllowScreenshots
import kotlinx.coroutines.flow.Flow

interface GetAllowScreenshotsVariants : () -> Flow<List<AllowScreenshots>>
