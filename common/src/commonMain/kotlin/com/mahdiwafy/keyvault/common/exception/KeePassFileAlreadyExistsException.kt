package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

class KeePassFileAlreadyExistsException(
    e: Throwable? = null,
) : IllegalStateException("Failed to create a file. Replacing existing file is not allowed", e), Readable {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_failed_file_already_exists)
}
