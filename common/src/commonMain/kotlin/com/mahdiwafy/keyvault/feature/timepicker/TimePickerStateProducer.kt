package com.mahdiwafy.keyvault.feature.timepicker

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.navigation.state.navigatePopSelf
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun produceTimePickerState(
    args: TimePickerRoute.Args,
    transmitter: RouteResultTransmitter<TimePickerResult>,
): Loadable<TimePickerState> = produceScreenState(
    key = "time_picker",
    initial = Loadable.Loading,
    args = arrayOf(),
) {
    val initialTime = args.initialTime
        ?: Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).time

    val timeSink = mutablePersistedFlow("time") {
        initialTime
    }

    val content = TimePickerState.Content(
        initialTime = initialTime,
        onSelect = timeSink::value::set,
    )
    timeSink
        .map { time ->
            val state = TimePickerState(
                content = content,
                onDeny = {
                    transmitter(TimePickerResult.Deny)
                    navigatePopSelf()
                },
                onConfirm = {
                    val result = TimePickerResult.Confirm(
                        localTime = time,
                    )
                    transmitter(result)
                    navigatePopSelf()
                },
            )
            Loadable.Ok(state)
        }
}
