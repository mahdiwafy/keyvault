package com.mahdiwafy.keyvault.feature.datasafety

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

internal object DataSafetyRoute : Route {
    @Composable
    override fun Content() {
        DataSafetyScreen()
    }
}
