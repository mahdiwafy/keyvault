package com.mahdiwafy.keyvault.feature.webdav

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.remotepicker.RemotePickerContent
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.webdav_picker_header_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun WebDavPickerScreen(
    route: WebDavPickerRoute,
    transmitter: RouteResultTransmitter<WebDavPickerResult>,
) {
    val state = produceWebDavPickerState(
        route = route,
        transmitter = transmitter,
    )
    RemotePickerContent(
        state = state,
        mode = route.args.mode,
        title = stringResource(Res.string.webdav_picker_header_title),
    )
}
