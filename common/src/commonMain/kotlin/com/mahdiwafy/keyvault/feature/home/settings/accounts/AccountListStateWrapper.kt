package com.mahdiwafy.keyvault.feature.home.settings.accounts

import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AddAccountOption

fun interface AccountListStateWrapper {
    fun unwrap(
        onAddAccount: (AddAccountOption) -> Unit,
    ): AccountListState
}
