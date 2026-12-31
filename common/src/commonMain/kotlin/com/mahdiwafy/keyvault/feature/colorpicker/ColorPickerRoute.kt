package com.mahdiwafy.keyvault.feature.colorpicker

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.ArgbColor
import com.mahdiwafy.keyvault.feature.navigation.DialogRouteForResult
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope

data class ColorPickerRoute(
    val args: Args,
) : DialogRouteForResult<ColorPickerResult> {
    data class Args(
        val color: ArgbColor? = null,
    )

    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<ColorPickerResult>,
    ) {
        ColorPickerScreen(
            args = args,
            transmitter = transmitter,
        )
    }
}

inline fun RememberStateFlowScope.createColorPickerDialogIntent(
    args: ColorPickerRoute.Args,
    noinline onSuccess: (ArgbColor) -> Unit,
): NavigationIntent {
    val route = registerRouteResultReceiver(
        route = ColorPickerRoute(
            args = args,
        ),
    ) { result ->
        if (result is ColorPickerResult.Confirm) {
            val arg = result.color
            onSuccess(arg)
        }
    }
    return NavigationIntent.NavigateToRoute(route)
}
