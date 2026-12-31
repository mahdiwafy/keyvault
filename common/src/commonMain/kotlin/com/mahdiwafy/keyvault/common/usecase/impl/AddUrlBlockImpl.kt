package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.DGlobalUrlBlock
import com.mahdiwafy.keyvault.common.service.urlblock.UrlBlockRepository
import com.mahdiwafy.keyvault.common.usecase.AddUrlBlock

class AddUrlBlockImpl(
    private val urlBlockRepository: UrlBlockRepository,
) : AddUrlBlock {
    override fun invoke(model: DGlobalUrlBlock) = urlBlockRepository
        .put(model)
}
