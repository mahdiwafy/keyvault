@file:OptIn(ExperimentalComposeUiApi::class)

package com.mahdiwafy.keyvault.feature.auth.nativeaccount.devices

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.sync.syncDevice
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDeviceItem
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesState
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.account_private_vault
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.advanceTimeBy
import com.mahdiwafy.keyvault.ui.assertWhole
import com.mahdiwafy.keyvault.ui.clickMenuOption
import com.mahdiwafy.keyvault.ui.clickText
import com.mahdiwafy.keyvault.ui.draw
import com.mahdiwafy.keyvault.ui.nodeWithDescription
import com.mahdiwafy.keyvault.ui.nodeWithText
import com.mahdiwafy.keyvault.ui.nodeWithTextOrNull
import com.mahdiwafy.keyvault.ui.textNode
import com.mahdiwafy.keyvault.ui.withScene
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NativeAccountDevicesSceneTest {
    @Test
    fun deviceAndMenuHaveSeparateActions() {
        var opens = 0
        var removals = 0
        val device = syncDevice("Tablet").device.copy(
            details = FlatItemAction(title = TextHolder.Value("Details"), onClick = { opens++ }),
            dropdown = persistentListOf(
                FlatItemAction(title = TextHolder.Value("Remove"), onClick = { removals++ }),
            ),
        )
        withScene({ KeyVaultDeviceItem(device) }) {
            assertEquals("Device details", nodeWithText("Tablet").config[SemanticsActions.OnClick].label)
            clickText("Tablet")
            assertEquals(1, opens)
            assertEquals(0, removals)
            assertTrue(nodeWithDescription("Options").config[SemanticsActions.OnClick].action!!.invoke())
            advanceTimeBy(300)
            clickMenuOption("Remove")
            assertEquals(1, removals)
            assertEquals(1, opens)
        }
    }

    @Test
    fun `the add card and row stay in place and disabled while busy`() {
        val phone = syncDevice("Phone").device
        for (peers in listOf(persistentListOf(), persistentListOf(phone))) {
            var clicks = 0
            var busy by mutableStateOf(true)
            val state = devicesState(peers) { clicks++ }
            withScene({
                NativeAccountDevicesContent(Loadable.Ok(state.copy(busy = busy)))
            }) {
                val label = "Add this account to another device"
                if (peers.isEmpty()) nodeWithText("Add this vault to another device to keep both devices in sync.")
                val button = nodeWithText(label)
                assertTrue(SemanticsProperties.Disabled in button.config)
                val top = button.boundsInRoot.top
                busy = false
                draw()
                assertEquals(top, nodeWithText(label).boundsInRoot.top)
                clickText(label)
                assertEquals(1, clicks)
            }
        }
    }

    @Test
    fun `device names keep their distinguishing suffixes at double text size`() {
        val name = "Studio laptop number 11"
        val state = devicesState(persistentListOf(syncDevice(name).device)) {}
        withScene({
            CompositionLocalProvider(LocalDensity provides Density(1f, 2f)) {
                Box(Modifier.width(360.dp)) {
                    NativeAccountDevicesContent(Loadable.Ok(state))
                }
            }
        }) {
            assertWhole(textNode(name))
            nodeWithText("THIS DEVICE")
            assertNull(nodeWithTextOrNull("This device"))
        }
    }

    private fun devicesState(
        peers: ImmutableList<KeyVaultDevicesState.Device>,
        onAddDevice: () -> Unit,
    ) = NativeAccountDevicesState(
        thisDevice = syncDevice("Laptop").device.copy(isThisDevice = true),
        peers = peers,
        removed = persistentListOf(),
        header = KeyVaultDevicesState.Header(
            health = KeyVaultDevicesState.Health.NEUTRAL,
            relayText = null,
            upToDate = 0,
            total = peers.size,
            upToDateText = "None connected",
            storageText = null,
        ),
        notes = persistentListOf(),
        onAddDevice = onAddDevice,
        onRemoveThis = null,
        busy = false,
        vaultLabel = Res.string.account_private_vault,
    )
}
