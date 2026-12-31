package com.mahdiwafy.keyvault.common.service.hibp.passwords

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.PasswordPwnage

interface PasswordPwnageDataSourceRemote : PasswordPwnageDataSource {
    fun check(
        password: String,
    ): IO<PasswordPwnage>
}
