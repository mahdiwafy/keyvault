package com.mahdiwafy.keyvault.feature.auth.keyvault

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.feature.home.vault.component.SwitchItem
import com.mahdiwafy.keyvault.feature.permissions.LocalNetworkPermissionNote
import com.mahdiwafy.keyvault.feature.permissions.rememberLocalNetworkPermission
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultRelayDefaults
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_connection_allow_lan_text
import com.mahdiwafy.keyvault.res.app_link_connection_allow_lan_title
import com.mahdiwafy.keyvault.res.app_link_connection_ice_url_label
import com.mahdiwafy.keyvault.res.app_link_connection_relay_storage_text
import com.mahdiwafy.keyvault.res.app_link_connection_relay_storage_title
import com.mahdiwafy.keyvault.res.app_link_connection_relay_token_label
import com.mahdiwafy.keyvault.res.app_link_connection_relay_url_hint
import com.mahdiwafy.keyvault.res.app_link_connection_relay_url_label
import com.mahdiwafy.keyvault.ui.ConcealedFlatTextField
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmpty
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.UrlFlatTextField
import com.mahdiwafy.keyvault.ui.icons.IconBox
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import org.jetbrains.compose.resources.stringResource

/**
 * The network settings of this device: the servers, a hint, and the local network and
 * relay storage switches.
 */
@Composable
internal fun KeyVaultNetworkFields(
    network: KeyVaultNetworkState,
) {
    KeyVaultNetworkServerFields(
        advanced = network,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        modifier = Modifier
            .padding(horizontal = Dimens.textHorizontalPadding),
        text = stringResource(Res.string.app_link_connection_relay_url_hint),
        style = MaterialTheme.typography.bodySmall,
        color = LocalContentColor.current
            .combineAlpha(MediumEmphasisAlpha),
    )
    Spacer(Modifier.height(16.dp))
    KeyVaultNetworkAllowLan(
        allowLan = network.allowLan.checked,
        onChange = network.allowLan.onChange,
    )
    KeyVaultNetworkSwitch(
        title = stringResource(Res.string.app_link_connection_relay_storage_title),
        text = stringResource(Res.string.app_link_connection_relay_storage_text),
        checked = network.relayStorage.checked,
        onChange = network.relayStorage.onChange,
    )
}

@Composable
internal fun KeyVaultNetworkServerFields(
    advanced: KeyVaultNetworkState,
) {
    UrlFlatTextField(
        modifier = Modifier
            .padding(horizontal = Dimens.fieldHorizontalPadding),
        label = stringResource(Res.string.app_link_connection_relay_url_label),
        placeholder = KeyVaultRelayDefaults.RELAY_URL,
        value = advanced.relayUrl,
        shapeState = ShapeState.START,
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Next,
        ),
        leading = {
            IconBox(
                main = Icons.Outlined.Dns,
            )
        },
    )
    Spacer(Modifier.height(3.dp))
    UrlFlatTextField(
        modifier = Modifier
            .padding(horizontal = Dimens.fieldHorizontalPadding),
        label = stringResource(Res.string.app_link_connection_ice_url_label),
        placeholder = KeyVaultRelayDefaults.endpoint(
            relayUrl = advanced.relayUrl.text.takeIf { advanced.relayUrl.error == null },
            iceUrl = null,
        ).iceServersUrl,
        value = advanced.iceUrl,
        shapeState = ShapeState.CENTER,
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Next,
        ),
        leading = {
            IconBox(
                main = Icons.Outlined.Router,
            )
        },
    )
    Spacer(Modifier.height(3.dp))
    ConcealedFlatTextField(
        modifier = Modifier
            .padding(horizontal = Dimens.fieldHorizontalPadding),
        label = stringResource(Res.string.app_link_connection_relay_token_label),
        value = advanced.accessToken,
        shapeState = ShapeState.END,
        singleLine = true,
        maxLines = 1,
        keyboardOptions = KeyboardOptions(
            autoCorrectEnabled = false,
            imeAction = ImeAction.Done,
        ),
        leading = {
            IconBox(
                main = Icons.Outlined.Key,
            )
        },
    )
}

@Composable
private fun KeyVaultNetworkAllowLan(
    allowLan: Boolean,
    onChange: ((Boolean) -> Unit)?,
) {
    KeyVaultNetworkSwitch(
        title = stringResource(Res.string.app_link_connection_allow_lan_title),
        text = stringResource(Res.string.app_link_connection_allow_lan_text),
        checked = allowLan,
        onChange = onChange,
    )
    val localNetworkPermission = rememberLocalNetworkPermission()
        ?.takeIf { allowLan }
    ExpandedIfNotEmpty(
        valueOrNull = localNetworkPermission,
    ) { permission ->
        LocalNetworkPermissionNote(
            permission = permission,
        )
    }
}

@Composable
private fun KeyVaultNetworkSwitch(
    title: String,
    text: String,
    checked: Boolean,
    onChange: ((Boolean) -> Unit)?,
) {
    SwitchItem(
        title = {
            Text(
                text = title,
            )
        },
        text = {
            Text(
                text = text,
            )
        },
        checked = checked,
        onCheckedChange = onChange,
    )
}
