package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.usecase.GetAccounts

object AddAccountUtils {
    fun getPremiumAddAccountPredicateIo(
        getAccounts: GetAccounts,
    ) = getAccounts()
        .toIO()
        .map { accounts -> accounts.size > 1 }
}
