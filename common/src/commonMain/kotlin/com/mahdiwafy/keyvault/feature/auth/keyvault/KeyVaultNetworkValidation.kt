package com.mahdiwafy.keyvault.feature.auth.keyvault

import com.mahdiwafy.keyvault.feature.auth.common.Validated
import com.mahdiwafy.keyvault.feature.auth.common.util.ValidationUrl
import com.mahdiwafy.keyvault.feature.auth.common.util.format
import com.mahdiwafy.keyvault.feature.auth.common.util.isServerUrl
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.provider.keyvault.transport.RelayEndpoint
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_connection_relay_token_error_invalid

internal val KEYVAULT_RELAY_URL_SCHEMES = setOf("wss", "https")

// The request for the ICE servers carries the
// access token, so it must be encrypted.
internal val KEYVAULT_ICE_URL_SCHEMES = setOf("https")

/**
 * Checks a URL of a relay service. An empty URL is valid: the
 * default one is used.
 */
internal fun validateKeyVaultServerUrl(
    url: String,
    schemes: Set<String>,
): ValidationUrl = when {
    url.isEmpty() -> ValidationUrl.OK
    isServerUrl(url, schemes) -> ValidationUrl.OK
    else -> ValidationUrl.ERROR_INVALID
}

internal suspend fun TranslatorScope.validatedServerUrl(
    rawUrl: String,
    schemes: Set<String>,
): Validated<String> {
    val url = rawUrl.trim()
    val error = validateKeyVaultServerUrl(url, schemes)
        .format(this)
    return if (error != null) {
        Validated.Failure(
            model = url,
            error = error,
        )
    } else {
        Validated.Success(
            model = url,
        )
    }
}

internal suspend fun TranslatorScope.validatedRelayToken(
    rawToken: String,
): Validated<String> {
    val token = rawToken.trim()
    // An empty token is valid: none is sent.
    return if (token.isEmpty() || RelayEndpoint.isValidToken(token)) {
        Validated.Success(
            model = token,
        )
    } else {
        Validated.Failure(
            model = token,
            error = translate(Res.string.app_link_connection_relay_token_error_invalid),
        )
    }
}
