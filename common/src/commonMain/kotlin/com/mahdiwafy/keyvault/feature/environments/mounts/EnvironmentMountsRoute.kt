package com.mahdiwafy.keyvault.feature.environments.mounts

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route

/**
 * Lists the local `.env` files of this device.
 */
object EnvironmentMountsRoute : Route {
    @Composable
    override fun Content() {
        EnvironmentMountsScreen()
    }
}
