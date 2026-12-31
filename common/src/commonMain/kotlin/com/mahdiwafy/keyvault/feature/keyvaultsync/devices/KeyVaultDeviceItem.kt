package com.mahdiwafy.keyvault.feature.keyvaultsync.devices

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.keyvaultPlatformIcon
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownSimpleExpressive
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_device_last_seen
import com.mahdiwafy.keyvault.res.app_link_device_last_seen_at
import com.mahdiwafy.keyvault.res.app_link_this_device
import com.mahdiwafy.keyvault.res.native_device_details
import com.mahdiwafy.keyvault.res.options
import com.mahdiwafy.keyvault.ui.DropdownMenuItemFlat
import com.mahdiwafy.keyvault.ui.OptionsButton
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.theme.monoFontFamily
import com.mahdiwafy.keyvault.ui.theme.ok
import com.mahdiwafy.keyvault.ui.theme.warning
import com.mahdiwafy.keyvault.ui.time.rememberLocalizedRelativeTime
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun KeyVaultStatusDot(
    color: Color,
) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .background(color, CircleShape),
    )
}

@Composable
internal fun KeyVaultDevicesState.Health.color(): Color = when (this) {
    KeyVaultDevicesState.Health.ERROR -> MaterialTheme.colorScheme.error
    KeyVaultDevicesState.Health.OK -> MaterialTheme.colorScheme.ok
    KeyVaultDevicesState.Health.NEUTRAL -> MaterialTheme.colorScheme.outline
    KeyVaultDevicesState.Health.WARNING -> MaterialTheme.colorScheme.warning
}

@Composable
internal fun KeyVaultDeviceItem(
    device: KeyVaultDevicesState.Device,
    showThisDeviceBadge: Boolean = device.isThisDevice,
    reserveMenuSpace: Boolean = false,
) {
    val health = device.health
    val hasMenu = device.dropdown.isNotEmpty()
    val open = device.details?.onClick
    val label = stringResource(Res.string.native_device_details)
    val menuSlot = hasMenu || reserveMenuSpace || open != null
    FlatDropdownSimpleExpressive(
        elevation = 1.dp,
        leading = {
            Icon(
                imageVector = keyvaultPlatformIcon(device.platform),
                contentDescription = null,
            )
        },
        title = {
            KeyVaultDeviceTitle(device.label, showThisDeviceBadge)
        },
        text = {
            KeyVaultDeviceText(
                device = device,
            )
        },
        trailing = if (health != null || menuSlot) {
            {
                if (health != null) {
                    KeyVaultStatusDot(color = health.color())
                    if (menuSlot) Spacer(Modifier.width(8.dp))
                }
                if (menuSlot) KeyVaultDeviceMenu(device)
            }
        } else {
            null
        },
        rowModifier = if (open != null) {
            Modifier.semantics { onClick(label = label, action = null) }
        } else {
            Modifier
        },
        onClick = open,
        dropdown = if (open == null) device.dropdown else emptyList(),
        // The status is still relevant when there are no actions.
        enabled = true,
    )
}

/** A row that opens details needs its own menu button. Other rows open the menu themselves. */
@Composable
private fun KeyVaultDeviceMenu(device: KeyVaultDevicesState.Device) {
    val hasMenu = device.dropdown.isNotEmpty()
    val opensDetails = device.details?.onClick != null
    when {
        hasMenu && opensDetails -> {
            OptionsButton(contentDescription = stringResource(Res.string.options)) {
                device.dropdown.forEach { DropdownMenuItemFlat(action = it) }
            }
        }

        hasMenu -> Icon(Icons.Filled.MoreVert, contentDescription = null)

        opensDetails -> ChevronIcon()

        else -> Spacer(Modifier.width(24.dp))
    }
}

@Composable
private fun KeyVaultDeviceTitle(
    label: String,
    showThisDeviceBadge: Boolean,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            modifier = Modifier
                .weight(1f, fill = false),
            text = label,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
        if (showThisDeviceBadge) {
            KeyVaultDeviceBadge(
                text = stringResource(Res.string.app_link_this_device),
            )
        }
    }
}

/** A small chip after a title, such as "This device". */
@Composable
internal fun KeyVaultDeviceBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.secondaryContainer,
                MaterialTheme.shapes.small,
            )
            .padding(
                horizontal = 6.dp,
                vertical = 2.dp,
            ),
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        maxLines = 1,
    )
}

@Composable
private fun KeyVaultDeviceText(
    device: KeyVaultDevicesState.Device,
) {
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    Column {
        val fingerprint = device.fingerprint
        if (fingerprint != null) {
            Text(
                text = fingerprint,
                color = secondary,
                fontFamily = monoFontFamily,
            )
        }
        val statusText = keyvaultDeviceStatusText(device)
        if (statusText != null) {
            Text(
                text = statusText,
                color = secondary,
            )
        }
        val addedText = device.addedText
        if (addedText != null) {
            Text(
                text = addedText,
                color = secondary,
            )
        }
    }
}

/** Returns how this device reaches the [device], or `null` for this device. */
@Composable
internal fun keyvaultDeviceStatusText(
    device: KeyVaultDevicesState.Device,
): String? {
    val lastSeen = device.lastSeen ?: return device.statusText
    val time = rememberLocalizedRelativeTime(lastSeen.at)
    val transportText = lastSeen.transportText
    val seen = if (transportText != null) {
        stringResource(Res.string.app_link_device_last_seen, time, transportText)
    } else {
        stringResource(Res.string.app_link_device_last_seen_at, time)
    }
    return listOfNotNull(device.statusText, seen).joinToString("\n")
}
