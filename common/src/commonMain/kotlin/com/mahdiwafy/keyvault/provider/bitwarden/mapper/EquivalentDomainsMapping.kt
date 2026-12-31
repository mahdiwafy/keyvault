package com.mahdiwafy.keyvault.provider.bitwarden.mapper

import com.mahdiwafy.keyvault.common.model.DEquivalentDomains
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenEquivalentDomain

fun BitwardenEquivalentDomain.toDomain(): DEquivalentDomains {
    val global = type is BitwardenEquivalentDomain.Type.Global
    return DEquivalentDomains(
        id = entryId,
        accountId = accountId,
        global = global,
        excluded = excluded,
        domains = domains,
    )
}
