package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.isActive
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.GetPurchased
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class GetCanWriteImpl(
    private val getPurchased: GetPurchased,
) : GetCanWrite {
    override fun invoke() = getPurchased()
        .map { it.isActive }
        .distinctUntilChanged()
}
