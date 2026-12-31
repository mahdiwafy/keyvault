package com.mahdiwafy.keyvault.feature.s3

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.remotepicker.RemotePickerContent
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.s3_picker_header_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun S3PickerScreen(
    route: S3PickerRoute,
    transmitter: RouteResultTransmitter<S3PickerResult>,
) {
    val state = produceS3PickerState(
        route = route,
        transmitter = transmitter,
    )
    RemotePickerContent(
        state = state,
        mode = route.args.mode,
        title = stringResource(Res.string.s3_picker_header_title),
    )
}
