package com.mahdiwafy.keyvault.apple.auth

import com.mahdiwafy.keyvault.apple.model.TextFieldSnapshot
import com.mahdiwafy.keyvault.apple.model.toFieldSnapshot
import com.mahdiwafy.keyvault.feature.auth.keyvault.KeyVaultNetworkState
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultRelayDefaults

/**
 * How this device reaches the other devices, as [KeyVaultNetworkState]. The
 * owning session takes the text of a field with `setNetworkField(id, text)`.
 */
data class KeyVaultNetworkSnapshot(
    val relayUrl: TextFieldSnapshot,
    val iceUrl: TextFieldSnapshot,
    val accessToken: TextFieldSnapshot,
    val allowLan: Boolean,
    val relayStorage: Boolean,
) {
    companion object {
        val empty = KeyVaultNetworkSnapshot(
            relayUrl = TextFieldSnapshot.empty(FIELD_RELAY_URL),
            iceUrl = TextFieldSnapshot.empty(FIELD_ICE_URL),
            accessToken = TextFieldSnapshot.empty(FIELD_ACCESS_TOKEN),
            allowLan = true,
            relayStorage = true,
        )
    }
}

private const val FIELD_RELAY_URL = "keyvault.network.relayUrl"
private const val FIELD_ICE_URL = "keyvault.network.iceUrl"
private const val FIELD_ACCESS_TOKEN = "keyvault.network.accessToken"

/** Also registers the live callbacks of the text fields into [fieldHandlers], by their ids. */
internal fun KeyVaultNetworkState.toSnapshot(
    fieldHandlers: MutableMap<String, (String) -> Unit>,
) = KeyVaultNetworkSnapshot(
    // An empty field means the default server.
    relayUrl = relayUrl.toFieldSnapshot(
        fieldHandlers,
        id = FIELD_RELAY_URL,
        placeholder = KeyVaultRelayDefaults.RELAY_URL,
    ),
    iceUrl = iceUrl.toFieldSnapshot(
        fieldHandlers,
        id = FIELD_ICE_URL,
        placeholder = KeyVaultRelayDefaults.ICE_URL,
    ),
    accessToken = accessToken.toFieldSnapshot(fieldHandlers, id = FIELD_ACCESS_TOKEN),
    allowLan = allowLan.checked,
    relayStorage = relayStorage.checked,
)

internal fun KeyVaultNetworkState.setAllowLan(value: Boolean) {
    allowLan.onChange?.invoke(value)
}

internal fun KeyVaultNetworkState.setRelayStorage(value: Boolean) {
    relayStorage.onChange?.invoke(value)
}
