package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.usecase.GetCanAddAccount
import kotlinx.coroutines.flow.flowOf

class GetCanAddAccountImpl : GetCanAddAccount {
    override fun invoke() = flowOf(true)
}
