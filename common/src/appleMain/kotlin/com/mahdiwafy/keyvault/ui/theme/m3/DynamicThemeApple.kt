package com.mahdiwafy.keyvault.ui.theme.m3

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import com.mahdiwafy.keyvault.ui.theme.plainDarkColorScheme
import com.mahdiwafy.keyvault.ui.theme.plainLightColorScheme

@Stable
actual fun dynamicColorScheme(
    keyColor: Color,
    isDark: Boolean,
    contrastLevel: Double,
): ColorScheme = if (isDark) {
    plainDarkColorScheme()
} else {
    plainLightColorScheme()
}
