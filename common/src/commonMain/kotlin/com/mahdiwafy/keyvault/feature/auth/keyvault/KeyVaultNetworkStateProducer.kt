package com.mahdiwafy.keyvault.feature.auth.keyvault

import com.mahdiwafy.keyvault.core.store.bitwarden.P2pNetwork
import com.mahdiwafy.keyvault.feature.auth.common.SwitchFieldModel
import com.mahdiwafy.keyvault.feature.auth.common.TextCell
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldHandle
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.auth.common.Validated
import com.mahdiwafy.keyvault.feature.auth.common.textFieldHandle
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

internal class KeyVaultNetworkField(
    val model: TextFieldModel,
    val validated: Validated<String>,
)

internal class KeyVaultNetworkAdvanced(
    val state: KeyVaultNetworkState,
    val relayUrl: Validated<String>,
    val iceUrl: Validated<String>,
    val accessToken: Validated<String>,
) {
    /** Returns the network settings, or `null` if any of the fields is invalid. */
    fun networkOrNull(): P2pNetwork? {
        val fields = listOf(relayUrl, iceUrl, accessToken)
        if (fields.any { it is Validated.Failure }) {
            return null
        }
        return P2pNetwork(
            relayUrl = relayUrl.model.ifEmpty { null },
            iceUrl = iceUrl.model.ifEmpty { null },
            accessToken = accessToken.model.ifEmpty { null },
            allowLan = state.allowLan.checked,
            relayStorage = state.relayStorage.checked,
        )
    }
}

/**
 * Returns the fields of the network settings, filled in with [initial]. The
 * access token is a secret, so it is never persisted.
 */
internal fun RememberStateFlowScope.keyvaultNetworkFlow(
    initial: P2pNetwork = P2pNetwork(),
): Flow<KeyVaultNetworkAdvanced> {
    val relayUrlHandle = textFieldHandle("relay_url", initial = initial.relayUrl.orEmpty())
    val relayUrlFlow = relayUrlHandle.fieldFlow { validatedServerUrl(it, KEYVAULT_RELAY_URL_SCHEMES) }
    val iceUrlFlow = textFieldHandle("ice_url", initial = initial.iceUrl.orEmpty())
        .fieldFlow { validatedServerUrl(it, KEYVAULT_ICE_URL_SCHEMES) }
    // A restored draft may name a different server. Never prefill its predecessor's token.
    val token = initial.accessToken.takeIf {
        relayUrlHandle.sink.value.text.trim() == initial.relayUrl.orEmpty().trim()
    }
    val accessTokenHandle = TextFieldHandle(
        sink = MutableStateFlow(TextCell(text = token.orEmpty())),
        id = "relay_token",
    )
    val accessTokenFlow = accessTokenHandle
        .fieldFlow { validatedRelayToken(it) }
    val allowLanSink = mutablePersistedFlow("allow_lan") { initial.allowLan }
    val relayStorageSink = mutablePersistedFlow("relay_storage") { initial.relayStorage }

    fun onAllowLanChange(allowLan: Boolean) {
        allowLanSink.value = allowLan
    }

    fun onRelayStorageChange(relayStorage: Boolean) {
        relayStorageSink.value = relayStorage
    }

    return combine(
        relayUrlFlow,
        iceUrlFlow,
        accessTokenFlow,
        allowLanSink,
        relayStorageSink,
    ) { relayUrl, iceUrl, accessToken, allowLan, relayStorage ->
        val state = KeyVaultNetworkState(
            relayUrl = relayUrl.model,
            iceUrl = iceUrl.model,
            accessToken = accessToken.model,
            allowLan = SwitchFieldModel(
                checked = allowLan,
                onChange = ::onAllowLanChange,
            ),
            relayStorage = SwitchFieldModel(
                checked = relayStorage,
                onChange = ::onRelayStorageChange,
            ),
        )
        KeyVaultNetworkAdvanced(
            state = state,
            relayUrl = relayUrl.validated,
            iceUrl = iceUrl.validated,
            accessToken = accessToken.validated,
        )
    }
}

internal fun TextFieldHandle.fieldFlow(
    validate: suspend (String) -> Validated<String>,
): Flow<KeyVaultNetworkField> = sink
    .map { cell ->
        val validated = validate(cell.text)
        KeyVaultNetworkField(
            model = TextFieldModel.of(
                cell = cell,
                handle = this,
                validated = validated,
            ),
            validated = validated,
        )
    }
