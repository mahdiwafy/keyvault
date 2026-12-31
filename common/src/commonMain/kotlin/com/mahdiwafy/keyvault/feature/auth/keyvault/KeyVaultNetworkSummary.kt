package com.mahdiwafy.keyvault.feature.auth.keyvault

import com.mahdiwafy.keyvault.core.store.bitwarden.P2pNetwork
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_connection_default_relay
import io.ktor.http.Url

/** The relay of the [network]: "KeyVault relay", or the host of a custom one. */
suspend fun TranslatorScope.translateKeyVaultRelayName(
    network: P2pNetwork,
): String {
    val relayUrl = network.relayUrl
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?: return translate(Res.string.app_link_connection_default_relay)
    return runCatching { Url(relayUrl).host }
        .getOrNull()
        ?.takeIf { it.isNotEmpty() }
        ?: relayUrl
}
