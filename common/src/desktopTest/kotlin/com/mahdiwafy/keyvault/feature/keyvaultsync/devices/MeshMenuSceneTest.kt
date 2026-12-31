@file:OptIn(ExperimentalComposeUiApi::class, InternalComposeUiApi::class)

package com.mahdiwafy.keyvault.feature.keyvaultsync.devices

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.LayoutDirection
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.sync.syncDevice
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.advanceTimeBy
import com.mahdiwafy.keyvault.ui.clickMenuOption
import com.mahdiwafy.keyvault.ui.draw
import com.mahdiwafy.keyvault.ui.menuOption
import com.mahdiwafy.keyvault.ui.mouseClick
import com.mahdiwafy.keyvault.ui.nodeWithText
import com.mahdiwafy.keyvault.ui.withScene
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class MeshMenuSceneTest {
    @Test
    fun aReadOnlyDeviceStillAnnouncesItsStatusAsEnabled() {
        val device = syncDevice("Laptop", statusText = "Syncing").device
        withScene({ KeyVaultDeviceItem(device) }) {
            val row = nodeWithText("Laptop")
            assertFalse(SemanticsProperties.Disabled in row.config)
            assertFalse(SemanticsActions.OnClick in row.config)
        }
    }

    @Test
    fun rtlMenusFollowTheNodesDrawnOnTheCanvas() {
        val peers = listOf("Alpha", "Bravo", "Charlie").map { syncDevice(it).device }
        // Up to two peers share a line. With three peers, the second is at the lower right.
        listOf(1 to Offset(562f, 56f), 2 to Offset(598f, 56f), 3 to Offset(578f, 153f)).forEach { (count, point) ->
            withScene(
                content = { KeyVaultDevicesMesh("Here", "android", emptyList(), peers.take(count)) },
                layoutDirection = LayoutDirection.Rtl,
            ) {
                mouseClick(point)
                advanceTimeBy(300)
                assertNotNull(menuOption(if (count == 1) "Alpha" else "Bravo"))
                assertNotNull(menuOption("12ab 34cd"))
            }
        }
    }

    @Test
    fun openMenuFollowsTheDeviceWhenPeersReorder() {
        var chosen: String? = null
        fun device(name: String) = KeyVaultDevicesState.Device(
            id = name,
            label = name,
            platform = "macos",
            fingerprint = null,
            isThisDevice = false,
            addedText = null,
            health = KeyVaultDevicesState.Health.OK,
            statusText = null,
            lastSeen = null,
            onRemove = null,
            dropdown = persistentListOf(
                FlatItemAction(title = TextHolder.Value("Select $name"), onClick = { chosen = name }),
                FlatItemAction(title = TextHolder.Value("Review $name"), onClick = {}),
            ),
        )
        val bravo = device("Bravo")
        val charlie = device("Charlie")
        var peers by mutableStateOf(listOf(bravo, charlie))
        withScene({ KeyVaultDevicesMesh("Here", "android", emptyList(), peers) }) {
            // The mesh is decorative. Only its popup exposes semantics.
            mouseClick(Offset(302f, 56f))
            advanceTimeBy(300)
            assertNotNull(menuOption("Select Bravo"))
            peers = listOf(device("Alpha"), bravo, charlie)
            draw()
            assertNull(menuOption("Select Alpha"))
            clickMenuOption("Select Bravo")
            assertEquals("Bravo", chosen)
        }
    }
}
