package com.mahdiwafy.keyvault.common.exception.credential

import com.mahdiwafy.keyvault.common.exception.Readable
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.error_credential_not_stored

/** The selected item was unavailable or could not store the credential. */
class CredentialNotStoredException : IllegalStateException("The item did not store the credential."),
    Readable {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_credential_not_stored)
}
