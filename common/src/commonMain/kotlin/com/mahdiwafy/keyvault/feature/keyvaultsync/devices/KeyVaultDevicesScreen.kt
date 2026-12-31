package com.mahdiwafy.keyvault.feature.keyvaultsync.devices

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownSimpleExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemSimpleExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.ItemGroup
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_alert_removed_this_by_former_text
import com.mahdiwafy.keyvault.res.app_link_connection_title
import com.mahdiwafy.keyvault.res.app_link_removed_relink_text
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.FlatSimpleNote
import com.mahdiwafy.keyvault.ui.SimpleNote
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import org.jetbrains.compose.resources.stringResource

/** Warns that this device was removed from the group, if it was. */
@Composable
internal fun KeyVaultDevicesRemovedNote(
    state: KeyVaultDevicesState,
) {
    if (!state.removed) {
        return
    }
    val text = if (state.removedByRemoved) {
        Res.string.app_link_alert_removed_this_by_former_text
    } else {
        Res.string.app_link_removed_relink_text
    }
    FlatSimpleNote(
        type = SimpleNote.Type.ERROR,
        text = stringResource(text),
    )
    Spacer(Modifier.height(8.dp))
}

/**
 * The [devices] of the group, and what adds one: [onAddDevice] if there is one, else a
 * popup that asks which of the two devices shows the code, see [addDeviceActions]. A null
 * [addDeviceTitle] hides the row. With a title and no actions the row stays disabled.
 * A [leading] item, such as the person the devices are of,
 * goes first; it, the devices and the add item read as one group.
 */
@Composable
internal fun KeyVaultDevicesList(
    devices: List<KeyVaultDevicesState.Device>,
    addDeviceTitle: String? = null,
    addDeviceActions: List<ContextItem> = emptyList(),
    onAddDevice: (() -> Unit)? = null,
    busy: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    ItemGroup {
        if (leading != null) {
            item("leading", leading)
        }
        if (addDeviceTitle != null) {
            item("add") {
                KeyVaultDevicesAddItem(
                    title = addDeviceTitle,
                    actions = addDeviceActions,
                    onClick = onAddDevice,
                )
            }
        }
        devices.forEach { device ->
            item(device.id) {
                KeyVaultDeviceItem(
                    device = device,
                    reserveMenuSpace = busy,
                )
            }
        }
    }
}

/** Adds a device: a click runs [onClick] if there is one, else opens the popup of [actions]. */
@Composable
private fun KeyVaultDevicesAddItem(
    title: String,
    actions: List<ContextItem>,
    onClick: (() -> Unit)?,
) {
    FlatDropdownSimpleExpressive(
        elevation = 1.dp,
        leading = {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
            )
        },
        title = {
            Text(
                text = title,
            )
        },
        dropdown = actions,
        onClick = onClick,
    )
}

@Composable
internal fun KeyVaultDevicesLeaveItem(
    title: String,
    text: String,
    onClick: (() -> Unit)?,
) {
    // The row dims its own content color while there is no action.
    val colors = MaterialTheme.colorScheme.takeIf { onClick != null }
    FlatItemSimpleExpressive(
        leading = {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Logout,
                contentDescription = null,
                tint = colors?.error ?: LocalContentColor.current,
            )
        },
        title = {
            Text(
                text = title,
                color = colors?.error ?: LocalContentColor.current,
            )
        },
        text = {
            Text(
                text = text,
                color = colors?.onSurfaceVariant ?: LocalContentColor.current,
            )
        },
        onClick = onClick,
    )
}

/** The relay settings row shared by Linked devices and native vault sync. */
@Composable
internal fun KeyVaultRelayItem(
    name: String,
    onClick: (() -> Unit)?,
    status: String? = null,
    error: String? = null,
    health: KeyVaultDevicesState.Health? = null,
    iconDescription: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    FlatItemSimpleExpressive(
        elevation = 1.dp,
        leading = {
            Icon(
                imageVector = when (health) {
                    KeyVaultDevicesState.Health.ERROR -> Icons.Outlined.CloudOff
                    KeyVaultDevicesState.Health.WARNING -> Icons.Outlined.CloudSync
                    else -> Icons.Outlined.Cloud
                },
                contentDescription = iconDescription,
                tint = when (health) {
                    null -> LocalContentColor.current
                    KeyVaultDevicesState.Health.ERROR -> colors.error
                    else -> colors.onSurfaceVariant
                },
            )
        },
        title = { Text(stringResource(Res.string.app_link_connection_title)) },
        text = {
            Column {
                Text(name, color = colors.onSurfaceVariant)
                if (status != null) Text(status, color = colors.onSurfaceVariant)
                if (error != null) Text(error, color = colors.error)
            }
        },
        trailing = { ChevronIcon() },
        onClick = onClick,
    )
}
