@file:OptIn(ExperimentalComposeUiApi::class, InternalComposeUiApi::class)

package com.mahdiwafy.keyvault.feature.entryicon

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.use
import com.mahdiwafy.keyvault.common.model.icon.EntryImage
import com.mahdiwafy.keyvault.common.model.icon.encodeIcon
import com.mahdiwafy.keyvault.core.store.bitwarden.VaultEntryIcon
import com.mahdiwafy.keyvault.feature.home.vault.add.AddState
import com.mahdiwafy.keyvault.feature.home.vault.add.EntryOptionsButton
import com.mahdiwafy.keyvault.feature.home.vault.apple.RecordingNavigationController
import com.mahdiwafy.keyvault.feature.home.vault.component.VaultItemIcon2
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItemIcon
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.ui.Avatar
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.advanceTimeBy
import com.mahdiwafy.keyvault.ui.assertFocusedFullyInView
import com.mahdiwafy.keyvault.ui.clickMenuOption
import com.mahdiwafy.keyvault.ui.draw
import com.mahdiwafy.keyvault.ui.focused
import com.mahdiwafy.keyvault.ui.keyboardScene
import com.mahdiwafy.keyvault.ui.menuOption
import com.mahdiwafy.keyvault.ui.mergedNodes
import com.mahdiwafy.keyvault.ui.nodeWithText
import com.mahdiwafy.keyvault.ui.press
import com.mahdiwafy.keyvault.ui.withScene
import com.mahdiwafy.keyvault.ui.wizard.WizardPreview
import com.mahdiwafy.keyvault.ui.writeReportPng
import javax.swing.SwingUtilities
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class EntryIconPickerSceneTest {
    @Test
    fun customImageCropsToTheInsetFaviconCircle() {
        val pixels = IntArray(8 * 4) { Color.Red.toArgb() }
        val png = Base64.encode(requireNotNull(encodeIcon(pixels, 8, 4)))
        val icon = VaultItemIcon.CustomImage(png, VaultItemIcon.TextIcon("A"))
        SwingUtilities.invokeAndWait {
            keyboardScene(width = 36, height = 36) {
                Avatar(color = Color.Black) { VaultItemIcon2(icon) }
            }.use { scene ->
                scene.render(0L).use { image ->
                    val colors = image.toComposeImageBitmap().toPixelMap()
                    // A wide image fills the circle vertically while leaving the inset and corners clear.
                    assertEquals(Color.Red, colors[18, 5])
                    assertEquals(Color.Black, colors[18, 1])
                    assertEquals(Color.Black, colors[5, 5])
                }
            }
        }
    }


    @Test
    fun invalidCustomImageAppliesTheCallerModifierOnceToTheFallback() {
        val icon = VaultItemIcon.CustomImage("invalid!", VaultItemIcon.TextIcon("A"))
        withScene({
            Avatar(color = Color.Black) {
                VaultItemIcon2(icon, modifier = Modifier.testTag("entry-icon"))
            }
        }) {
            nodeWithText("A")
            val tagged = mergedNodes().filter { it.config.getOrNull(SemanticsProperties.TestTag) == "entry-icon" }
            assertEquals(1, tagged.size)
        }
    }

    @Test
    fun iconChoiceIsOnlyShownInTheToolbarMenu() {
        var opened = false
        val picker = AddState.IconPicker(
            VaultEntryIcon.Home, { opened = true }, { error("Unexpected selection") },
            null, emptyList(), {}, {},
        )
        val other = FlatItemAction(title = TextHolder.Value("Existing action"))
        withScene({ EntryOptionsButton(listOf(other), picker) }) {
            assertNull(menuOption("Choose icon"))
            press(Key.Tab)
            assertEquals("More actions", focused()[SemanticsProperties.ContentDescription].single())
            press(Key.Enter)
            advanceTimeBy(300)
            assertNotNull(menuOption("Existing action"))
            assertNotNull(menuOption("Home"))
            clickMenuOption("Choose icon")
            advanceTimeBy(300)
            assertTrue(opened)
            assertNull(menuOption("Choose icon"))
        }
    }

    @Test
    fun opensOnSelectedImageAndCanClearIt() {
        val png = Base64.encode(requireNotNull(encodeIcon(intArrayOf(-1), 1, 1)))
        val image = EntryImage(png)
        var result: VaultEntryIcon? = null
        withScene({
            EntryIconPickerDialog(
                EntryIconPickerState(
                    selected = VaultEntryIcon.Home,
                    onSelect = { result = it },
                    onDismiss = {},
                    image = image,
                    images = listOf(image),
                ),
            )
        }) {
            assertTrue(focused()[SemanticsProperties.Selected])
            assertEquals("Custom icon 1", focused()[SemanticsProperties.ContentDescription].single())
            press(Key.Tab, shift = true)
            press(Key.Enter)
            assertEquals(VaultEntryIcon.Key, result)
        }
    }

    @Test
    fun opensOnCurrentIconAndMovesWithArrowKeys() {
        var result: VaultEntryIcon? = null
        withScene({
            EntryIconPickerDialog(EntryIconPickerState(VaultEntryIcon.Home, { result = it }, {}))
        }) {
            assertTrue(focused()[SemanticsProperties.Selected])
            assertEquals("Home", focused()[SemanticsProperties.ContentDescription].single())
            press(Key.DirectionRight)
            assertNull(result)
            press(Key.Enter)
            assertEquals(VaultEntryIcon.HomeBanking, result)
        }
    }

    @Test
    fun tabLeavesGridAndCancelPreservesChoice() {
        var cancelled = false
        withScene({
            val state = EntryIconPickerState(VaultEntryIcon.Key, { error("Unexpected selection") }, { cancelled = true })
            EntryIconPickerDialog(state)
        }) {
            assertTrue(focused()[SemanticsProperties.Selected])
            press(Key.Tab)
            assertEquals("Account", focused()[SemanticsProperties.ContentDescription].single())
            press(Key.Tab)
            assertEquals("Cancel", focused()[SemanticsProperties.Text].single().text)
            press(Key.Enter)
            assertTrue(cancelled)
        }
    }

    @Test
    fun chooseImageFollowsCancelInDialogActions() {
        var requested = false
        withScene({
            EntryIconPickerDialog(
                EntryIconPickerState(
                    selected = VaultEntryIcon.Home,
                    onSelect = { error("Unexpected selection") },
                    onDismiss = { error("Unexpected cancellation") },
                    onChooseImage = { requested = true },
                ),
            )
        }) {
            press(Key.Tab)
            assertEquals("Cancel", focused()[SemanticsProperties.Text].single().text)
            press(Key.Tab)
            assertEquals("Choose image…", focused()[SemanticsProperties.Text].single().text)
            press(Key.Enter)
            assertTrue(requested)
        }
    }

    @Test
    fun escapeClosesWithoutSelectingTheFocusedIcon() {
        val controller = RecordingNavigationController(CoroutineScope(Dispatchers.Unconfined))
        withScene({
            CompositionLocalProvider(LocalNavigationController provides controller) {
                val state = EntryIconPickerState(VaultEntryIcon.MultiKeys, { error("Unexpected selection") }, {})
                EntryIconPickerDialog(state)
            }
        }) {
            nodeWithText("Choose icon")
            nodeWithText("ACCOUNTS & SECURITY")
            press(Key.DirectionRight)
            press(Key.Escape)
            assertEquals(NavigationIntent.Pop, controller.intents.single())
        }
    }

    @Test
    fun automaticStaysAvailableAcrossGridSizes() {
        SwingUtilities.invokeAndWait {
            for (compact in listOf(false, true)) {
                val current = if (compact) VaultEntryIcon.Run else VaultEntryIcon.MultiKeys
                var result: VaultEntryIcon? = null
                keyboardScene(
                    width = if (compact) 360 else 900,
                    height = if (compact) 450 else 700,
                    density = Density(1f, if (compact) 1.5f else 1f),
                    layoutDirection = if (compact) LayoutDirection.Rtl else LayoutDirection.Ltr,
                ) {
                    WizardPreview(dark = compact, expressive = !compact) {
                        EntryIconPickerDialog(EntryIconPickerState(current, { result = it }, {}))
                    }
                }.use { scene ->
                    scene.draw()
                    scene.advanceTimeBy(300)
                    assertTrue(scene.focused()[SemanticsProperties.Selected])
                    scene.assertFocusedFullyInView()
                    val layout = if (compact) "compact" else "desktop"
                    scene.render(500_000_000L).use { image ->
                        image.writeReportPng("build/reports/entry-icon/picker-$layout.png")
                    }
                    scene.press(Key.Tab, shift = true)
                    scene.press(Key.Enter)
                    assertEquals(VaultEntryIcon.Key, result)
                }
            }
        }
    }
}
