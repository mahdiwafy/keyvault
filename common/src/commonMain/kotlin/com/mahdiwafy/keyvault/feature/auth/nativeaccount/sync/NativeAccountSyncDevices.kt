package com.mahdiwafy.keyvault.feature.auth.nativeaccount.sync

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.keyvaultPlatformIcon
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemLayoutExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.ItemGroup
import com.mahdiwafy.keyvault.feature.home.vault.component.Section
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDeviceBadge
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultStatusDot
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.color
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.keyvaultDeviceStatusText
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_other_devices_section_title
import com.mahdiwafy.keyvault.res.native_device_details
import com.mahdiwafy.keyvault.res.native_sync_oldest
import com.mahdiwafy.keyvault.res.native_sync_oldest_just_now
import com.mahdiwafy.keyvault.ui.EndOrBelowLayout
import com.mahdiwafy.keyvault.ui.FlatItemTextContent
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.time.rememberLocalizedRelativeTime
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/**
 * The account's other [devices], all of them, where it has any. The list is not lazy: from the
 * keyboard, the focus would not get past rows without focus to the relay settings under them.
 */
@Composable
internal fun NativeAccountSyncDevices(devices: ImmutableList<NativeSyncDevice>) {
    if (devices.isEmpty()) {
        return
    }
    Section(
        text = stringResource(Res.string.app_link_other_devices_section_title),
    )
    ItemGroup {
        devices.forEach { device ->
            item(device.device.id) {
                NativeAccountSyncDevice(
                    device = device,
                )
            }
        }
    }
}

/** The [device], and at the end how much waits for it, or whether it is connected. */
@Composable
private fun NativeAccountSyncDevice(device: NativeSyncDevice) {
    val open = device.device.details?.onClick
    val label = stringResource(Res.string.native_device_details)
    FlatItemLayoutExpressive(
        rowModifier = Modifier.semantics(mergeDescendants = true) {
            if (open != null) onClick(label = label, action = null)
        },
        elevation = 1.dp,
        leading = {
            Icon(
                imageVector = keyvaultPlatformIcon(device.device.platform),
                contentDescription = null,
            )
        },
        content = {
            NativeSyncDeviceContent(device)
        },
        trailing = if (open != null) {
            { ChevronIcon() }
        } else {
            null
        },
        onClick = open,
        enabled = true,
    )
}

/** The popup uses smaller text and leaves the age of the oldest change to the full sync screen. */
@Composable
internal fun NativeSyncDeviceContent(
    device: NativeSyncDevice,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val changes = device.changes
    val health = device.device.health
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EndOrBelowLayout(
            modifier = Modifier.weight(1f),
            end = {
                if (changes != null) {
                    KeyVaultDeviceBadge(
                        modifier = Modifier.padding(vertical = 2.dp),
                        text = changes,
                    )
                }
            },
            keepWords = true,
        ) {
            FlatItemTextContent(
                compact = compact,
                title = {
                    Text(
                        text = device.device.label,
                        style = if (compact) MaterialTheme.typography.bodyMedium else LocalTextStyle.current,
                        maxLines = if (compact) 4 else Int.MAX_VALUE,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                text = {
                    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
                    keyvaultDeviceStatusText(device.device)?.let { Text(it, color = secondary) }
                    if (!compact && device.oldest != null) {
                        Text(
                            color = secondary,
                            text = rememberLocalizedRelativeTime(
                                instant = device.oldest,
                                format = Res.string.native_sync_oldest,
                                justNow = Res.string.native_sync_oldest_just_now,
                            ),
                        )
                    }
                },
            )
        }
        if (changes == null && health != null) {
            Spacer(Modifier.width(if (compact) 12.dp else 16.dp))
            KeyVaultStatusDot(color = health.color())
        }
    }
}
