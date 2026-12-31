package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.NoAnalytics
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

/** The S3 server accepts conditional writes but does not enforce them. */
class S3ConditionalWritesUnsupportedException :
    IllegalStateException("S3 server ignores conditional writes."),
    Readable,
    NoAnalytics {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_s3_conditional_writes_unsupported)
}
