package com.mahdiwafy.keyvault.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// KeyVault brand palette. Tone-for-tone Material 3 scheme generated with the
// Material Color Utilities "vibrant" scheme from the KeyVault logo blue
// (#0042E5). Every token is explicit so the app never falls back to the
// baseline Material purple, and no wallpaper/system accent leaks into the
// brand default. Regenerate with scripts/keyvault/theme-scheme.mjs.

fun brandLightColorScheme(): ColorScheme = lightColorScheme(
    primary = Color(0xFF0048F6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF001355),
    inversePrimary = Color(0xFFB8C3FF),
    secondary = Color(0xFF5F5A7D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE5DEFF),
    onSecondaryContainer = Color(0xFF1B1736),
    tertiary = Color(0xFF6A5586),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEDDCFF),
    onTertiaryContainer = Color(0xFF24113E),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFBF8FF),
    onBackground = Color(0xFF191B25),
    surface = Color(0xFFFBF8FF),
    onSurface = Color(0xFF191B25),
    surfaceVariant = Color(0xFFE1E1F3),
    onSurfaceVariant = Color(0xFF444654),
    surfaceTint = Color(0xFF0048F6),
    inverseSurface = Color(0xFF2E303A),
    inverseOnSurface = Color(0xFFF0EFFE),
    outline = Color(0xFF747685),
    outlineVariant = Color(0xFFC4C5D6),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFBF8FF),
    surfaceContainer = Color(0xFFEDEDFB),
    surfaceContainerHigh = Color(0xFFE7E7F5),
    surfaceContainerHighest = Color(0xFFE2E1EF),
    surfaceContainerLow = Color(0xFFF3F2FF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFD9D9E7),
)

fun brandDarkColorScheme(): ColorScheme = darkColorScheme(
    primary = Color(0xFFB8C3FF),
    onPrimary = Color(0xFF002387),
    primaryContainer = Color(0xFF0035BD),
    onPrimaryContainer = Color(0xFFDDE1FF),
    inversePrimary = Color(0xFF0048F6),
    secondary = Color(0xFFC8C2EA),
    onSecondary = Color(0xFF302C4C),
    secondaryContainer = Color(0xFF474364),
    onSecondaryContainer = Color(0xFFE5DEFF),
    tertiary = Color(0xFFD5BCF4),
    onTertiary = Color(0xFF3A2754),
    tertiaryContainer = Color(0xFF513D6C),
    onTertiaryContainer = Color(0xFFEDDCFF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF11131C),
    onBackground = Color(0xFFE2E1EF),
    surface = Color(0xFF11131C),
    onSurface = Color(0xFFE2E1EF),
    surfaceVariant = Color(0xFF444654),
    onSurfaceVariant = Color(0xFFC4C5D6),
    surfaceTint = Color(0xFFB8C3FF),
    inverseSurface = Color(0xFFE2E1EF),
    inverseOnSurface = Color(0xFF2E303A),
    outline = Color(0xFF8E909F),
    outlineVariant = Color(0xFF444654),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF373943),
    surfaceContainer = Color(0xFF1D1F29),
    surfaceContainerHigh = Color(0xFF282934),
    surfaceContainerHighest = Color(0xFF33343F),
    surfaceContainerLow = Color(0xFF191B25),
    surfaceContainerLowest = Color(0xFF0C0E17),
    surfaceDim = Color(0xFF11131C),
)
