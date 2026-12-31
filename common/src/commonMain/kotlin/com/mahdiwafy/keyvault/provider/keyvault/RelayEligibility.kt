package com.mahdiwafy.keyvault.provider.keyvault

import com.mahdiwafy.keyvault.common.io.runCatchingNonFatal
import com.mahdiwafy.keyvault.common.model.Premium
import com.mahdiwafy.keyvault.feature.auth.common.util.isValidHost
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultRelayDefaults
import com.mahdiwafy.keyvault.provider.keyvault.transport.RelayEndpoint
import io.ktor.http.Url
import io.ktor.http.decodeURLPart

/** Pairing two devices needs a purchase on each, unless [relayUrl] is a self-hosted relay server. */
internal fun canPairThroughRelay(
    premium: Premium,
    relayUrl: String?,
): Boolean = premium == Premium.PURCHASED || isSelfHostedRelay(relayUrl)

internal fun isSelfHostedRelay(relayUrl: String?): Boolean {
    val host = relayUrl?.trim()?.let(::relayHostOrNull)
    return host != null && !host.equals(hostedRelayHost, ignoreCase = true)
}

internal fun relayHostOrNull(relayUrl: String): String? = runCatchingNonFatal {
    require(relayUrl.none(Char::isWhitespace))
    // Url supplies localhost when the authority is missing; that is not a custom relay.
    require(RelayEndpoint.hostOrNull(relayUrl) != null)
    val url = Url(relayUrl)
    require(url.protocol.name in RELAY_SCHEMES)
    // Foundation applies IDNA before percent-decoding. Decode once here and
    // reject delimiters or another escape before parsing the host again.
    val host = url.host.decodeURLPart()
    require(isValidHost(host))
    canonicalRelayHost(host)?.trimEnd('.')?.takeIf(String::isNotEmpty)
}.getOrNull()

private val hostedRelayHost = Url(KeyVaultRelayDefaults.RELAY_URL).host.trimEnd('.')
private val RELAY_SCHEMES = setOf("https", "wss", "http", "ws")

/** Resolve a decoded host to the name the platform HTTP client uses for comparison. */
internal expect fun canonicalRelayHost(host: String): String?
