package com.mahdiwafy.keyvault.common.service.hibp.breaches.find

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.UsernamePwnage

interface AccountPwnageDataSourceRemote : AccountPwnageDataSource {
    fun check(
        accountId: AccountId,
        username: String,
    ): IO<UsernamePwnage>
}
