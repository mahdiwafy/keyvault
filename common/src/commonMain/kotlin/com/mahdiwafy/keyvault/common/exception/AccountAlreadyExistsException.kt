package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

class AccountAlreadyExistsException : IllegalStateException("The account is already added"), Readable {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_account_already_exists)
}
