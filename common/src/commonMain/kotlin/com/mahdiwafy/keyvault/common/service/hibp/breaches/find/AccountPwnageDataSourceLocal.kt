package com.mahdiwafy.keyvault.common.service.hibp.breaches.find

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.data.pwnage.AccountBreach

interface AccountPwnageDataSourceLocal : AccountPwnageDataSource {
    fun put(
        entity: AccountBreach,
    ): IO<Unit>

    fun getOne(
        username: String,
    ): IO<AccountBreach?>

    fun getMany(
        usernames: Collection<String>,
    ): IO<Map<String, AccountBreach?>>

    fun clear(): IO<Unit>
}
