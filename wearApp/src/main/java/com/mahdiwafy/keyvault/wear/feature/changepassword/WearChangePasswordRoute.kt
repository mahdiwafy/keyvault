package com.mahdiwafy.keyvault.wear.feature.changepassword

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import com.mahdiwafy.keyvault.feature.navigation.Route

@Stable
object WearChangePasswordRoute : Route {
    @Composable
    override fun Content() {
        WearChangePasswordScreen()
    }
}
