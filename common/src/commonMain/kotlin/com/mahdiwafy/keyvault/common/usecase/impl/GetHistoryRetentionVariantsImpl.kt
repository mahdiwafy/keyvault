package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.HistoryRetention
import com.mahdiwafy.keyvault.common.usecase.GetHistoryRetentionVariants
import kotlinx.coroutines.flow.flowOf

class GetHistoryRetentionVariantsImpl : GetHistoryRetentionVariants {
    private val sharedFlow = flowOf(HistoryRetention.variants)

    override fun invoke() = sharedFlow
}
