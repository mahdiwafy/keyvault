package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.AppUpdateDelay
import com.mahdiwafy.keyvault.common.usecase.GetAppUpdateDelayVariants
import kotlinx.coroutines.flow.flowOf

class GetAppUpdateDelayVariantsImpl : GetAppUpdateDelayVariants {
    private val sharedFlow = flowOf(AppUpdateDelay.variants)

    override fun invoke() = sharedFlow
}
