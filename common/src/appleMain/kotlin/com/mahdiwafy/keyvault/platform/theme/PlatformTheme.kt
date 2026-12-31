package com.mahdiwafy.keyvault.platform.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.platform.Platform

@Composable
actual fun Platform.hasDarkThemeEnabled(): Boolean = isSystemInDarkTheme()
