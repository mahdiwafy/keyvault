package com.mahdiwafy.keyvault.feature.apppicker

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter

actual object AppPickerRoute : RouteForResult<AppPickerResult> {
    @Composable
    actual override fun Content(
        transmitter: RouteResultTransmitter<AppPickerResult>,
    ) {
        AppPickerScreen(
            transmitter = transmitter,
        )
    }
}
