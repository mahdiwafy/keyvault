package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import kotlinx.coroutines.flow.flowOf

class GetCanWriteStub : GetCanWrite {
    override fun invoke() = flowOf(false)
}
