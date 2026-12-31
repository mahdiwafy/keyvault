package com.mahdiwafy.keyvault.feature.auth

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import com.mahdiwafy.keyvault.common.model.icon.AccountIcons
import com.mahdiwafy.keyvault.common.model.icon.testIcon
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.icon.IconAudience
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.icon.NativeIconScreen
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.icon.NativeIconState
import com.mahdiwafy.keyvault.feature.auth.nativeaccount.icon.editIcon
import com.mahdiwafy.keyvault.ui.advanceTimeBy
import com.mahdiwafy.keyvault.ui.clickText
import com.mahdiwafy.keyvault.ui.frameTimeNanos
import com.mahdiwafy.keyvault.ui.nodeWithDescription
import com.mahdiwafy.keyvault.ui.nodeWithText
import com.mahdiwafy.keyvault.ui.nodeWithTextOrNull
import com.mahdiwafy.keyvault.ui.withScene
import kotlinx.coroutines.flow.emptyFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NativeIconSceneTest {
    private val image = testIcon(-1)

    @Test
    fun removingANewSelectionRevertsToAnUnchangedDraft() {
        val original = AccountIcons()
        for (audience in IconAudience.entries) {
            val edit = assertNotNull(original.editIcon(audience, image))
            assertNull(edit.original.editIcon(audience, null))
        }
        val missing = AccountIcons(sharedRevision = "before", sharedMissing = true)
        val removal = assertNotNull(missing.editIcon(IconAudience.Shared, null))
        assertTrue(removal.isCurrent(missing.copy(personal = image)))
        assertFalse(removal.isCurrent(missing.copy(sharedRevision = "after")))
        val personal = assertNotNull(original.editIcon(IconAudience.Personal, image))
        assertTrue(personal.isCurrent(missing))
        assertFalse(personal.isCurrent(original.copy(personal = image)))
    }

    @Test
    fun previewShowsBothEdgesOfAWideImage() {
        val wide = testIcon(Color.Red.toArgb(), Color.Blue.toArgb(), Color.Blue.toArgb(), Color.Green.toArgb())
        val state = editor(icons = AccountIcons(shared = wide))
        withScene({ NativeIconScreen(state) }) {
            advanceTimeBy(500)
            val bounds = nodeWithDescription("Shared vault icon").boundsInWindow
            render(frameTimeNanos).use { frame ->
                val pixels = frame.toComposeImageBitmap().toPixelMap()
                val y = bounds.center.y.toInt()
                assertEquals(Color.Red, pixels[bounds.left.toInt() + 3, y])
                assertEquals(Color.Green, pixels[bounds.right.toInt() - 4, y])
            }
        }
    }

    @Test
    fun guestCanSeeThatTheImageIsPending() {
        val state = editor(icons = AccountIcons(sharedMissing = true))
        withScene({ NativeIconScreen(state) }) {
            nodeWithText("The shared icon hasn’t synced to this device yet.")
            assertNull(nodeWithTextOrNull("Remove"))
        }
    }

    @Test
    fun privateVaultOffersOnlyPersonalImage() {
        var picked: IconAudience? = null
        val state = editor(choose = { picked = it })
        withScene({ NativeIconScreen(state) }) {
            nodeWithText("Using the default icon")
            nodeWithText("My icon")
            assertNull(nodeWithTextOrNull("Shared vault icon"))
            assertNull(nodeWithTextOrNull("Remove"))
            clickText("Choose image…")
            assertEquals(IconAudience.Personal, picked)
        }
    }

    @Test
    fun guestCanSeeButCannotRemoveTheOwnersImage() {
        val state = editor(icons = AccountIcons(shared = image))
        withScene({ NativeIconScreen(state) }) {
            nodeWithText("Using the shared vault icon")
            nodeWithText("Shared vault icon")
            assertNull(nodeWithTextOrNull("Remove"))
        }
    }

    @Test
    fun ownerCanRemoveTheSharedImage() {
        var removed: IconAudience? = null
        val state = editor(icons = AccountIcons(shared = image), owner = true, remove = { removed = it })
        withScene({ NativeIconScreen(state) }) {
            clickText("Remove")
            assertEquals(IconAudience.Shared, removed)
        }
    }

    @Test
    fun ownerCanClearAnIconBeforeTheImageArrives() {
        var removed: IconAudience? = null
        val state = editor(icons = AccountIcons(sharedMissing = true), owner = true, remove = { removed = it })
        withScene({ NativeIconScreen(state) }) {
            nodeWithText("The shared icon hasn’t synced to this device yet.")
            clickText("Remove")
            assertEquals(IconAudience.Shared, removed)
        }
    }

    private fun editor(
        icons: AccountIcons = AccountIcons(),
        owner: Boolean = false,
        choose: (IconAudience) -> Unit = {},
        remove: (IconAudience) -> Unit = {},
    ) = NativeIconState(
        icons = icons,
        owner = owner,
        pending = null,
        busy = false,
        picker = emptyFlow(),
        choose = choose,
        remove = remove,
        save = null,
        cancel = {},
    )
}
