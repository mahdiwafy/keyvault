package com.mahdiwafy.keyvault.common.exception.credential

import com.mahdiwafy.keyvault.common.exception.Readable
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.error_credential_calling_app_not_privileged

class CallingAppNotPrivilegedException(
    e: Throwable? = null,
) : IllegalStateException("The calling app is not on the privileged list and can not request authentication on behalf of the other apps.", e),
    Readable {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_credential_calling_app_not_privileged)
}
