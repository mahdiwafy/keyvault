package com.mahdiwafy.keyvault.common.service.hibp.passwords

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.PasswordPwnage

interface PasswordPwnageRepository {
    fun checkOne(
        password: String,
        cache: Boolean,
    ): IO<PasswordPwnage>

    fun checkMany(
        passwords: Set<String>,
        cache: Boolean,
    ): IO<Map<String, PasswordPwnage?>>
}
