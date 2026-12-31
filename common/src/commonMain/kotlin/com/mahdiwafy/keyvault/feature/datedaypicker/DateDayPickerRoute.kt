package com.mahdiwafy.keyvault.feature.datedaypicker

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.DialogRouteForResult
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import kotlinx.datetime.LocalDate

data class DateDayPickerRoute(
    val args: Args,
) : DialogRouteForResult<DateDayPickerResult> {
    data class Args(
        val initialDate: LocalDate? = null,
        val selectableDates: ClosedRange<LocalDate>? = null,
    )

    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<DateDayPickerResult>,
    ) {
        DateDayPickerScreen(
            args = args,
            transmitter = transmitter,
        )
    }
}

inline fun RememberStateFlowScope.createDateDayPickerDialogIntent(
    args: DateDayPickerRoute.Args,
    crossinline onSuccess: (LocalDate) -> Unit,
): NavigationIntent {
    val route = registerRouteResultReceiver(
        route = DateDayPickerRoute(args),
    ) { result ->
        if (
            result is DateDayPickerResult.Confirm &&
            args.selectableDates?.contains(result.localDate) != false
        ) {
            onSuccess(result.localDate)
        }
    }
    return NavigationIntent.NavigateToRoute(route)
}
