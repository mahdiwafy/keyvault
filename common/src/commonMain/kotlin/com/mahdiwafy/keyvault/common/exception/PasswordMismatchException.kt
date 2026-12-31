package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.NoAnalytics
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

class PasswordMismatchException(
) : RuntimeException("Invalid password"),
    Readable,
    NoAnalytics {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_incorrect_password)
}
