package com.mahdiwafy.keyvault.feature.applink

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesAloneHero
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesMesh
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesState
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesStatus
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.app_link_hero_text
import com.mahdiwafy.keyvault.res.app_link_hero_title
import com.mahdiwafy.keyvault.res.native_devices_alone_title
import org.jetbrains.compose.resources.stringResource

/** This device, waiting for another one, and what linking devices does. */
@Composable
internal fun AppLinkUnlinkedHero() {
    KeyVaultDevicesAloneHero(
        title = stringResource(Res.string.app_link_hero_title),
        text = stringResource(Res.string.app_link_hero_text),
    )
}

/** A relay failure takes precedence over the device count, which remains visible below it. */
@Composable
internal fun AppLinkLinkedHero(
    thisDevice: AppLinkState.ThisDevice,
    header: KeyVaultDevicesState.Header,
    peers: List<KeyVaultDevicesState.Device>,
) {
    val count = header.upToDateText ?: stringResource(Res.string.native_devices_alone_title)
    val relay = header.relayText
    val failed = header.health == KeyVaultDevicesState.Health.ERROR && relay != null
    KeyVaultDevicesStatus(
        title = if (failed) relay else count,
        text = if (failed) count else relay,
        detail = header.storageText,
        health = header.health,
    ) {
        KeyVaultDevicesMesh(
            thisLabel = thisDevice.label,
            thisPlatform = thisDevice.platform,
            thisDropdown = thisDevice.dropdown,
            peers = peers,
        )
    }
}
