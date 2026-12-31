package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.AllowScreenshots
import com.mahdiwafy.keyvault.common.usecase.GetAllowScreenshotsVariants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class GetAllowScreenshotsVariantsImpl : GetAllowScreenshotsVariants {
    override fun invoke(): Flow<List<AllowScreenshots>> = flowOf(AllowScreenshots.entries)
}
