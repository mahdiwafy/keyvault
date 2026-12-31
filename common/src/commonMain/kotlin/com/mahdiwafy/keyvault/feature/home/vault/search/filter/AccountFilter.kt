package com.mahdiwafy.keyvault.feature.home.vault.search.filter

import arrow.optics.Getter
import com.mahdiwafy.keyvault.platform.parcelize.LeParcelize

@LeParcelize
data class AccountFilter(
    override val id: String,
) : Filter, PureFilter by PureFilter(id, Getter { it.accountId })
