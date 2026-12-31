package com.mahdiwafy.keyvault.feature.home.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
object SettingListRoute : Route {
    @Composable
    override fun Content() {
        SettingListScreen()
    }
}
