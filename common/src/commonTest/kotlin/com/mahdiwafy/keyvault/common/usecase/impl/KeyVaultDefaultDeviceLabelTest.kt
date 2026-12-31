package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.provider.keyvault.keyvaultPlatformName
import kotlin.test.Test
import kotlin.test.assertEquals

class KeyVaultDefaultDeviceLabelTest {
    private val phone = Platform.Mobile.Android(isChromebook = false, isWatch = false, sdk = 34)

    private val watch = Platform.Mobile.Android(isChromebook = false, isWatch = true, sdk = 34)

    @Test
    fun `each platform names itself in its device record`() {
        assertEquals("android", phone.keyvaultPlatformName())
        assertEquals("wear", watch.keyvaultPlatformName())
        assertEquals("ios", Platform.Mobile.Ios.Native.keyvaultPlatformName())
        assertEquals("macos", Platform.Desktop.MacOS.Native(majorVersion = 26).keyvaultPlatformName())
        assertEquals("windows", Platform.Desktop.Windows.keyvaultPlatformName())
        assertEquals("linux", Platform.Desktop.Linux(isFlatpak = true).keyvaultPlatformName())
        assertEquals("desktop", Platform.Desktop.Other.keyvaultPlatformName())
    }
}
