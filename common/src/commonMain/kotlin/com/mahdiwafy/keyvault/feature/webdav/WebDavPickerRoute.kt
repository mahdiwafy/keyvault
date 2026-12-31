package com.mahdiwafy.keyvault.feature.webdav

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.remotepicker.RemotePickerMode

data class WebDavPickerRoute(
    val args: Args,
) : RouteForResult<WebDavPickerResult> {
    data class Args(
        val rootUrl: String,
        val username: String = "",
        val password: String = "",
        val mode: RemotePickerMode,
        val initialPath: String = "",
        val initialFileName: String = "",
    )

    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<WebDavPickerResult>,
    ) {
        WebDavPickerScreen(
            route = this,
            transmitter = transmitter,
        )
    }
}

data class WebDavPickerResult(
    val url: String,
)
