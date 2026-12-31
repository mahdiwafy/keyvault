package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.isActive
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetCanAddAccount
import com.mahdiwafy.keyvault.common.usecase.GetPurchased
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class GetCanAddAccountImpl(
    private val getPurchased: GetPurchased,
    private val getAccounts: GetAccounts,
) : GetCanAddAccount {
    override fun invoke() = combine(
        getPurchased()
            .map { it.isActive }
            .distinctUntilChanged(),
        getAccounts()
            .map { it.isNotEmpty() }
            .distinctUntilChanged(),
    ) { isPremium, hasAccount ->
        isPremium || !hasAccount
    }
}
