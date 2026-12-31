package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.KEEPASS_FILE_UPLOAD_TOO_LARGE_MESSAGE
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

class KeePassAttachmentTooLargeException : IllegalArgumentException(
    KEEPASS_FILE_UPLOAD_TOO_LARGE_MESSAGE,
), Readable {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.exportaccount_kdbx_attachment_too_large)
}
