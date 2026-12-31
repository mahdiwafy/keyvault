package com.mahdiwafy.keyvault.feature.applink

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.keyvaultPlatformIcon
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemSimpleExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.ItemGroup
import com.mahdiwafy.keyvault.feature.home.vault.component.Section
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultRelayItem
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_this_device
import com.mahdiwafy.keyvault.res.rename
import com.mahdiwafy.keyvault.ui.theme.monoFontFamily
import org.jetbrains.compose.resources.stringResource

/**
 * This device: its name and the relay it reaches the other devices through. Both belong
 * to the device, not to a pairing, so they are set here, linked or not.
 *
 * @param fingerprint the fingerprint of this device, once it is linked.
 */
@Composable
internal fun AppLinkThisDeviceSection(
    thisDevice: AppLinkState.ThisDevice,
    fingerprint: String?,
) {
    Section(
        text = stringResource(Res.string.app_link_this_device),
    )
    ItemGroup {
        item { AppLinkThisDeviceNameItem(thisDevice, fingerprint) }
        item {
            KeyVaultRelayItem(
                name = thisDevice.relayText,
                status = thisDevice.lanText,
                onClick = thisDevice.onConnection,
            )
        }
    }
}

/** The name of this device; renames it. */
@Composable
private fun AppLinkThisDeviceNameItem(
    thisDevice: AppLinkState.ThisDevice,
    fingerprint: String?,
) {
    FlatItemSimpleExpressive(
        elevation = 1.dp,
        leading = {
            Icon(
                imageVector = keyvaultPlatformIcon(thisDevice.platform),
                contentDescription = null,
            )
        },
        title = {
            Text(text = thisDevice.label)
        },
        text = if (fingerprint != null) {
            {
                Text(
                    text = fingerprint,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = monoFontFamily,
                )
            }
        } else {
            null
        },
        trailing = {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = stringResource(Res.string.rename),
            )
        },
        onClick = thisDevice.onRename,
    )
}
