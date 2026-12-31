package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

/**
 * A search by a 32-bit short key ID. Short key IDs are not unique, and
 * keyservers no longer serve them.
 */
class GpgKeyserverShortKeyIdException : IllegalArgumentException(
    "Short GPG key IDs are not supported.",
), Readable {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.gpg_keyserver_error_short_key_id_title)

    override val text: TextHolder
        get() = TextHolder.Res(Res.string.gpg_keyserver_error_short_key_id_text)
}
