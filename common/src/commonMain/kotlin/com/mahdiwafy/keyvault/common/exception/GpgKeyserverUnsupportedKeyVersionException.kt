package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

/**
 * The keyserver cannot store or return V6 keys, so a lookup of a V6
 * fingerprint cannot tell whether the key is published.
 */
class GpgKeyserverUnsupportedKeyVersionException : UnsupportedOperationException(
    "The keyserver does not support V6 GPG keys.",
), Readable {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.gpg_keyserver_error_v6_unsupported)
}
