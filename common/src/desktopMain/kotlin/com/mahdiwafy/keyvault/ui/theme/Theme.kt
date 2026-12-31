@file:JvmName("PlatformTheme")

package com.mahdiwafy.keyvault.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.ui.LocalComposeWindow
import io.github.kdroidfilter.platformtools.darkmodedetector.windows.setWindowsAdaptiveTitleBar

@Composable
actual fun appDynamicDarkColorScheme(): ColorScheme = brandDarkColorScheme()

@Composable
actual fun appDynamicLightColorScheme(): ColorScheme = brandLightColorScheme()

@Composable
actual fun SystemUiThemeEffect() {
    val dark = MaterialTheme.colorScheme.isDark
    LocalComposeWindow.current.setWindowsAdaptiveTitleBar(dark)
}
