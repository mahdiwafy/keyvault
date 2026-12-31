package com.mahdiwafy.keyvault.desktop.tray

import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.ui.icons.KeyVaultLogo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class TrayIconsTest {
    @Test
    fun `KDE draws the glyph at the Breeze status icon size`() {
        val linux = Platform.Desktop.Linux.native
        assertEquals(0.85f, trayGlyphScale(linux, desktop = "KDE"))
        assertEquals(0.85f, trayGlyphScale(linux, desktop = "kde:wayland"))
    }

    @Test
    fun `other desktops keep the glyph size`() {
        val linux = Platform.Desktop.Linux.native
        assertEquals(1f, trayGlyphScale(linux, desktop = "GNOME"))
        assertEquals(1f, trayGlyphScale(linux, desktop = "ubuntu:GNOME"))
        assertEquals(1f, trayGlyphScale(linux, desktop = null))
        assertEquals(1f, trayGlyphScale(Platform.Desktop.Windows, desktop = "KDE"))
    }

    @Test
    fun `scaling wraps the paths in one centered group`() {
        val glyph = Icons.Outlined.KeyVaultLogo
        assertSame(glyph, glyph.scaled(1f))

        val scaled = glyph.scaled(0.85f)
        assertEquals(glyph.viewportWidth, scaled.viewportWidth)
        assertEquals(glyph.viewportHeight, scaled.viewportHeight)
        val group = scaled.root.single() as VectorGroup
        assertEquals(0.85f, group.scaleX)
        assertEquals(0.85f, group.scaleY)
        assertEquals(glyph.viewportWidth / 2f, group.pivotX)
        assertEquals(glyph.viewportHeight / 2f, group.pivotY)
        assertEquals(
            glyph.root.map { (it as VectorPath).pathData },
            group.map { (it as VectorPath).pathData },
        )
    }
}
