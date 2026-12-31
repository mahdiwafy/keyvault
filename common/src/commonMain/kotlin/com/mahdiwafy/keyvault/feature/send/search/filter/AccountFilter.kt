package com.mahdiwafy.keyvault.feature.send.search.filter

import arrow.optics.Getter
import com.mahdiwafy.keyvault.platform.parcelize.LeParcelize

@LeParcelize
data class AccountFilter(
    override val id: String,
) : SendFilter, PureSendFilter by PureSendFilter(id, Getter { it.accountId })
