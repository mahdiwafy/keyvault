package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.NoAnalytics
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

/**
 * Another change of the master password or its key derivation finished
 * first, so this one started from an outdated fingerprint. Nothing
 * was changed.
 */
class MasterPasswordChangedException :
    RuntimeException("The master password changed in the meantime"),
    Readable,
    NoAnalytics {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_master_password_changed_meanwhile)
}
