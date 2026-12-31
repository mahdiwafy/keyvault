package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.AttachmentsOfflineMaxSize
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineMaxSizeVariants
import kotlinx.coroutines.flow.flowOf

class GetAttachmentsOfflineMaxSizeVariantsImpl : GetAttachmentsOfflineMaxSizeVariants {
    private val sharedFlow = flowOf(AttachmentsOfflineMaxSize.variants)

    override fun invoke() = sharedFlow
}
