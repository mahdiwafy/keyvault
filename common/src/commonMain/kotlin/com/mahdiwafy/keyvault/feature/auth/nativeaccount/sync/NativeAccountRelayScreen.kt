package com.mahdiwafy.keyvault.feature.auth.nativeaccount.sync

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.auth.keyvault.KeyVaultNetworkServerFields
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.NativeAccountRelayStorage
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultRelayScreen
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.addnative_copy_relay
import com.mahdiwafy.keyvault.res.addnative_relay_storage_text
import com.mahdiwafy.keyvault.res.app_link_connection_relay_url_hint
import com.mahdiwafy.keyvault.res.native_sync_relay_hint
import com.mahdiwafy.keyvault.res.native_sync_relay_storage_text
import com.mahdiwafy.keyvault.ui.theme.Dimens
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NativeAccountRelayScreen(
    state: Loadable<NativeAccountRelayState>,
    creating: Boolean = false,
) {
    KeyVaultRelayScreen(loadableState = state, onSave = state.getOrNull()?.onSave) { relay ->
        KeyVaultNetworkServerFields(relay.network)
        Spacer(Modifier.height(8.dp))
        Text(
            modifier = Modifier.padding(horizontal = Dimens.textHorizontalPadding),
            text = stringResource(
                if (creating) Res.string.app_link_connection_relay_url_hint else Res.string.native_sync_relay_hint,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(
            modifier = Modifier.padding(horizontal = Dimens.buttonHorizontalPadding),
            onClick = { relay.onCopyRelay?.invoke() },
            enabled = relay.onCopyRelay != null,
        ) {
            Text(stringResource(Res.string.addnative_copy_relay))
        }
        Spacer(Modifier.height(8.dp))
        NativeAccountRelayStorage(
            relayStorage = relay.network.relayStorage,
            description = if (creating) {
                Res.string.addnative_relay_storage_text
            } else {
                Res.string.native_sync_relay_storage_text
            },
        )
    }
}
