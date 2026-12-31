package com.mahdiwafy.keyvault.common.service.hibp.breaches.find

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.UsernamePwnage

interface AccountPwnageRepository {
    fun checkOne(
        accountId: AccountId,
        username: String,
        cache: Boolean,
    ): IO<UsernamePwnage>

    fun checkMany(
        accountId: AccountId,
        usernames: Set<String>,
        cache: Boolean,
    ): IO<Map<String, UsernamePwnage?>>
}
