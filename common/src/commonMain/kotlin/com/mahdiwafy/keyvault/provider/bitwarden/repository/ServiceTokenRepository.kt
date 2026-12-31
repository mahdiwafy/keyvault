package com.mahdiwafy.keyvault.provider.bitwarden.repository

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.core.store.bitwarden.ServiceToken

interface ServiceTokenRepository : BaseRepository<ServiceToken> {
    fun getById(id: AccountId): IO<ServiceToken?>
}
