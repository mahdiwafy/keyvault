package com.mahdiwafy.keyvault.feature.gpgagent.tools

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

internal object GpgToolsPickerRoute : Route {
    @Composable
    override fun Content() {
        GpgToolsPickerScreen()
    }
}
