package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

/**
 * A keyserver answered a fingerprint lookup with a key that has
 * another fingerprint.
 */
class GpgKeyserverFingerprintMismatchException : IllegalStateException(
    "Keyserver returned a public key with an unexpected fingerprint.",
), Readable {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.gpg_keyserver_error_unexpected_fingerprint)
}
