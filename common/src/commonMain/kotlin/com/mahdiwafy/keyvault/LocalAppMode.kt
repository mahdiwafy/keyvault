package com.mahdiwafy.keyvault

import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppMode = staticCompositionLocalOf<AppMode> {
    AppMode.Main
}
