package com.mahdiwafy.keyvault.provider.bitwarden.repository

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenOrganization

interface BitwardenOrganizationRepository : BaseRepository<BitwardenOrganization> {
    fun getByAccountId(id: AccountId): IO<List<BitwardenOrganization>>
}
