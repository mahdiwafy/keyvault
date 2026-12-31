package com.mahdiwafy.keyvault.feature.apppicker

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter

expect object AppPickerRoute : RouteForResult<AppPickerResult> {
    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<AppPickerResult>,
    )
}
