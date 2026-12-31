package com.mahdiwafy.keyvault.wear.feature.datasafety

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
object WearDataSafetyRoute : Route {
    @Composable
    override fun Content() {
        WearDataSafetyScreen()
    }
}
