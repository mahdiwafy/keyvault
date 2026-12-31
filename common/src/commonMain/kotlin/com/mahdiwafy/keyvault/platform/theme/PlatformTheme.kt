package com.mahdiwafy.keyvault.platform.theme

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.platform.Platform

@Composable
expect fun Platform.hasDarkThemeEnabled(): Boolean
