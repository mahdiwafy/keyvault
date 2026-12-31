package com.mahdiwafy.keyvault.feature.confirmation.organization

import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AccountType
import com.mahdiwafy.keyvault.ui.SimpleNote

data class AccountChangeWarning(
    val sourceAccountIds: Set<String>,
    val note: SimpleNote,
    val blocksConfirmation: Boolean = false,
    /** When set, only a copy within this provider's same account preserves the data. */
    val preservedWithin: AccountType? = null,
) {
    fun appliesTo(accountId: String?, type: AccountType? = null): Boolean =
        (preservedWithin != null && preservedWithin != type) ||
            (accountId != null && sourceAccountIds.any { it != accountId })
}
