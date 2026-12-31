package com.mahdiwafy.keyvault.feature.auth.nativeaccount

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Key
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationResult
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.awaitConfirmation
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.provider.keyvault.transport.RelayEndpoint
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_connection_relay_token_error_invalid
import com.mahdiwafy.keyvault.res.app_link_connection_relay_token_label
import com.mahdiwafy.keyvault.res.app_link_connection_title
import com.mahdiwafy.keyvault.res.native_relay_token_prompt
import com.mahdiwafy.keyvault.res.native_relay_token_rejected
import com.mahdiwafy.keyvault.ui.icons.icon

/** Ask for a token only when a pairing relay requests one. */
internal suspend fun RememberStateFlowScope.requestNativeRelayToken(
    factory: ConfirmationRouteFactory,
    relayUrl: String,
    retry: Boolean = false,
): String? {
    val field = ConfirmationRoute.Args.Item.StringItem(
        key = "relay_token",
        title = translate(Res.string.app_link_connection_relay_token_label),
        type = ConfirmationRoute.Args.Item.StringItem.Type.Password,
        canBeEmpty = false,
        ephemeral = true,
    )
    val explanation = if (retry) Res.string.native_relay_token_rejected else Res.string.native_relay_token_prompt
    val args = ConfirmationRoute.Args(
        title = translate(Res.string.app_link_connection_title),
        icon = icon(Icons.Outlined.Key),
        message = relayUrl + "\n\n" + translate(explanation),
        items = listOf(field),
        validate = { values ->
            val token = (values[field.key] as? String).orEmpty().trim()
            if (token.isEmpty() || RelayEndpoint.isValidToken(token)) {
                emptyMap()
            } else {
                mapOf(field.key to TextHolder.Res(Res.string.app_link_connection_relay_token_error_invalid))
            }
        },
    )
    val answer = awaitConfirmation(factory, args) as? ConfirmationResult.Confirm ?: return null
    return (answer.data[field.key] as? String)?.trim()
}
