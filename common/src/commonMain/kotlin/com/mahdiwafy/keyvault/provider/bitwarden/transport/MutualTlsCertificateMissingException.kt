package com.mahdiwafy.keyvault.provider.bitwarden.transport

import com.mahdiwafy.keyvault.common.exception.Readable
import com.mahdiwafy.keyvault.common.model.NoAnalytics
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.client_certificate_system_missing_note
import kotlinx.io.IOException

/**
 * The account's certificate is gone from the certificate store of the
 * system, or the app may no longer use it. The user has to choose it again.
 *
 * It is an [IOException], so an HTTP engine reports it as a failed request.
 */
class MutualTlsCertificateMissingException :
    IOException("The client certificate is not available on this device. Choose it again."),
    Readable,
    NoAnalytics {
    override val title: TextHolder
        get() = TextHolder.Res(Res.string.client_certificate_system_missing_note)
}
