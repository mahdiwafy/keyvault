package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

open class OutOfMemoryKdfException(
    m: String?,
    e: Throwable?,
) : Exception(m, e), Readable {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_failed_generate_kdf_hash_oom)
}
