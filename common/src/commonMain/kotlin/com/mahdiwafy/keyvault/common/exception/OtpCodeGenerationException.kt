package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.NoAnalytics
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*

class OtpCodeGenerationException(
    e: Throwable? = null,
) : RuntimeException("Failed to generate OTP code", e),
    Readable,
    NoAnalytics {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.error_failed_generate_otp_code)
}
